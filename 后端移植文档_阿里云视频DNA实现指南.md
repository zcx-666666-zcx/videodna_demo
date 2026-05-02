# 后端移植文档：阿里云视频DNA实现指南（给后端负责人）

> 适用对象：需要把 `demo_videodna` 迁移到真实业务系统的后端同事。  
> 核心目标：上传后自动检测重复率（0-100），返回重复片段与命中信息。  
> 严格对齐官方：MPS `CreateFpShotDB` / `SubmitFpShotJob` / `QueryFpShotJobList`。

---

## 1. 当前实现概览（代码层）

关键文件：
- `demo_videodna/src/main/java/com/shangbian/demo_videodna/provider/AliyunVideoAiProvider.java`
- `demo_videodna/src/main/java/com/shangbian/demo_videodna/service/VideoAiDemoService.java`
- `demo_videodna/src/main/java/com/shangbian/demo_videodna/controller/VideoAiController.java`

当前流程：
1. 上传触发 `upload/callback`
2. 创建 DNA/TAG 任务记录（`video_ai_task`）
3. DNA 提交至阿里云（MPS `SubmitFpShotJob`）
4. 调 `ai-status/refresh` 时轮询 `QueryFpShotJobList`
5. 解析 `Similarity` 写入 `video_duplicate_result`
6. 更新 `cloud_video_asset.duplicate_score`（0-100）

---

## 2. 配置项（生产建议只用环境变量）

基础：
- `ALIYUN_ENABLED=true`
- `ALIYUN_ACCESS_KEY_ID`
- `ALIYUN_ACCESS_KEY_SECRET`
- `ALIYUN_REGION_ID`（示例：`cn-beijing`）

DNA（MPS）：
- `ALIYUN_DNA_DOMAIN=mts.cn-beijing.aliyuncs.com`
- `ALIYUN_DNA_VERSION=2014-06-18`
- `ALIYUN_DNA_ACTION=SubmitFpShotJob`
- `ALIYUN_DNA_CONFIG`：**FpShotConfig JSON 字符串**（必填）

`ALIYUN_DNA_CONFIG` 示例（官方字段）：

```json
{"PrimaryKey":"asset-xxx","SaveType":"save","FpDBId":"9900f67726ff4d8da9dfaa27dae3ee00"}
```

注意：
- `FpDBId` 必须先通过 `CreateFpShotDB` 创建并激活（`active`）
- `PrimaryKey` 建议使用业务可追踪 ID（assetId / mediaId）

---

## 3. 输入数据规范（最容易踩坑）

上传接口中的 `fileUrl` 在 DNA 场景建议：
- `mediaId:<VOD媒体ID>`（推荐）
- 或 HTTP URL
- 或 MPS `Input` JSON 字符串

禁止：
- 使用 OSS `ETag` 代替 `MediaId`

---

## 4. 数据库映射规则

表：
- `cloud_video_asset`
- `video_ai_task`
- `video_duplicate_result`
- `video_ai_tag`

核心写入逻辑：
- 任务提交成功 -> `video_ai_task.status=PROCESSING`
- 轮询返回成功 -> DNA 结果写 `video_duplicate_result`
- 分值：`duplicateScore = round(similarity * 100)`
- 资产等级：
  - `>=90`: `HIGH`
  - `70~89`: `MEDIUM`
  - `<70`: `LOW`

### 4.1 表结构设计（建议字段口径）

`cloud_video_asset`（资产主表）
- `asset_id`：业务主键（唯一）
- `tenant_id`、`space_id`：租户隔离维度
- `file_name`、`file_url`、`duration_seconds`、`size_bytes`
- `duplicate_score`：重复率分值（0~100）
- `duplicate_level`：`HIGH/MEDIUM/LOW/NONE`
- `status`：`PROCESSING/READY/PARTIAL_FAILED/FAILED`
- `created_at`、`updated_at`

`video_ai_task`（异步任务表）
- `task_id`：业务任务ID（唯一）
- `asset_id`：所属资产
- `task_type`：`DNA/TAG`
- `provider`：`ALIYUN`
- `provider_job_id`：阿里云任务ID（`JobId`）
- `status`：`PENDING/PROCESSING/SUCCEEDED/FAILED`
- `callback_payload`：回调或查询原始结果（TEXT）
- `fail_reason`：失败原因
- `created_at`、`updated_at`

`video_duplicate_result`（重复命中结果表）
- `asset_id`：输入视频资产ID
- `matched_asset_id`：命中对象（建议优先写业务主键）
- `score`：0~100（由 Similarity 换算）
- `start_time_seconds`、`end_time_seconds`：命中时间片
- `provider`
- `created_at`

`video_ai_tag`（标签结果表）
- `asset_id`
- `tag_type`、`tag_name`
- `confidence`
- `source`
- `created_at`

### 4.2 索引建议（生产）

- `cloud_video_asset(asset_id)` 唯一索引
- `cloud_video_asset(tenant_id, space_id, created_at)`
- `cloud_video_asset(tenant_id, space_id, duplicate_score)`（相似度排序）
- `video_ai_task(task_id)` 唯一索引
- `video_ai_task(asset_id, task_type, status)`
- `video_duplicate_result(asset_id, score)`
- `video_ai_tag(asset_id, tag_type)`

---

## 5. 生产迁移改造建议（必须做）

1. **任务调度化**  
   不依赖前端手工调用 `refresh`，改为：
   - 定时任务轮询（推荐）
   - 或消费阿里云回调事件

2. **幂等与重试**  
   - 同一 `taskId/providerJobId` 处理要幂等
   - 失败任务需要指数退避重试

3. **权限隔离**  
   - 查询相似结果时按 `tenant_id/space_id/visibility` 过滤
   - 防止跨租户泄露命中信息

4. **观测性**  
   建议落日志字段：
   - `assetId`
   - `taskId`
   - `providerJobId`
   - aliyun `Code/Message/RequestId`

5. **安全**  
   - AK/SK 禁止写入代码库
   - 使用 RAM 子账号最小权限
   - 密钥轮换纳入周期任务

---

## 6. 前后端协作约定（建议固定）

- 前端只认 `duplicateScore`（0-100），不再额外做比例换算
- `similar` 接口返回为唯一重复详情来源
- 状态展示按 `ai-status`：
  - `PROCESSING` 显示“分析中”
  - `FAILED` 展示可重试入口

---

## 7. 联调验收清单（迁移完成标准）

- [ ] 能提交 DNA 任务并拿到 `providerJobId`
- [ ] `ai-status/refresh` 可把 `PROCESSING` 收敛到 `SUCCEEDED/FAILED`
- [ ] `similar` 能返回 `score`（0-100）和时间片段
- [ ] `list?sort=similarity` 排序符合预期
- [ ] 5个样本视频验证通过（重复样本高分，独立样本低分）

---

## 8. 官方文档对应（不可偏离）

- CreateFpShotDB  
  <https://api.aliyun.com/api/Mts/2014-06-18/CreateFpShotDB>
- ListFpShotDB  
  <https://api.aliyun.com/api/Mts/2014-06-18/ListFpShotDB>
- SubmitFpShotJob  
  <https://api.aliyun.com/api/Mts/2014-06-18/SubmitFpShotJob>
- QueryFpShotJobList  
  <https://api.aliyun.com/api/Mts/2014-06-18/QueryFpShotJobList>
- ListFpShotFiles  
  <https://api.aliyun.com/api/Mts/2014-06-18/ListFpShotFiles>

---

## 9. 最新验证结果记录（2026-04-27）

阿里云查询（`QueryFpShotJobList`）显示：
- `State=Success`
- `Code=0`
- `Similarity=1.0000`

服务侧结果：
- `ai-status/refresh` 返回 `dnaStatus=SUCCEEDED`
- `similar` 返回 `score=100` 与片段时间

结论：
- “上传后自动检测重复率并返回 0~100 分值”已联调通过；
- 当前实现可用于前端展示重复率百分比与相似片段信息。

