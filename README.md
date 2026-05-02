# demo_videodna

云盘视频素材去重 + 标签提取后端（MySQL 持久化版，异步任务流）。

## 1. 准备数据库

```bash
mysql -uroot -proot -e "CREATE DATABASE IF NOT EXISTS demo_videodna DEFAULT CHARACTER SET utf8mb4;"
```

默认连接配置（可用环境变量覆盖）：

- `DB_HOST=localhost`
- `DB_PORT=3306`
- `DB_NAME=demo_videodna`
- `DB_USERNAME=root`
- `DB_PASSWORD=root`

阿里云配置（真实接入时需要）：

- `ALIYUN_ENABLED=true`
- `ALIYUN_ACCESS_KEY_ID=xxx`
- `ALIYUN_ACCESS_KEY_SECRET=xxx`
- `ALIYUN_REGION_ID=cn-shanghai`
- `VIDEO_AI_CALLBACK_TOKEN=your-callback-token`
- `ALIYUN_DNA_DOMAIN=...`
- `ALIYUN_DNA_VERSION=...`
- `ALIYUN_DNA_ACTION=...`
- `ALIYUN_TAG_DOMAIN=...`
- `ALIYUN_TAG_VERSION=...`
- `ALIYUN_TAG_ACTION=...`

## 2. 启动项目

```bash
cd demo_videodna
./mvnw test
./mvnw spring-boot:run
```

启动时会自动执行 Flyway，创建 4 张业务表：

- `cloud_video_asset`
- `video_ai_task`
- `video_duplicate_result`
- `video_ai_tag`

默认启动地址：`http://localhost:8080`

## 3. 真实业务联调步骤

### Step 1: 上传完成回调（入库 + 创建 DNA/TAG 任务）

```bash
curl -X POST "http://localhost:8080/api/cloud/videos/upload/callback" \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId":"tenant-a",
    "spaceId":"space-1",
    "fileName":"factory-demo-01.mp4",
    "fileUrl":"https://example.com/video/factory-demo-01.mp4",
    "size":10485760,
    "durationSeconds":128
  }'
```

返回 `assetId` 和两个 `taskId`（DNA 与 TAG）。

### Step 2: 模拟第三方 DNA 回调（真实系统中由阿里云回调）

```bash
curl -X POST "http://localhost:8080/api/cloud/videos/{assetId}/ai-callback/dna" \
  -H "X-Callback-Token: your-callback-token" \
  -H "Content-Type: application/json" \
  -d '{
    "taskId":"{dnaTaskId}",
    "provider":"ALIYUN",
    "matches":[
      {"matchedAssetId":"asset-history-001","score":95,"startTime":5,"endTime":17},
      {"matchedAssetId":"asset-history-002","score":78,"startTime":30,"endTime":43}
    ]
  }'
```

### Step 3: 模拟第三方标签回调

```bash
curl -X POST "http://localhost:8080/api/cloud/videos/{assetId}/ai-callback/tags" \
  -H "X-Callback-Token: your-callback-token" \
  -H "Content-Type: application/json" \
  -d '{
    "taskId":"{tagTaskId}",
    "source":"ALIYUN",
    "tags":[
      {"tagType":"scene","tagName":"工业车间","confidence":0.96},
      {"tagType":"object","tagName":"机械臂","confidence":0.88},
      {"tagType":"person","tagName":"人物出镜","confidence":0.82}
    ]
  }'
```

### Step 4: 查询 AI 状态

```bash
curl "http://localhost:8080/api/cloud/videos/{assetId}/ai-status"
```

### Step 5: 查询相似/重复视频

```bash
curl "http://localhost:8080/api/cloud/videos/{assetId}/similar"
```

### Step 6: 查询标签

```bash
curl "http://localhost:8080/api/cloud/videos/{assetId}/tags"
```

### Step 7: 列表按相似度排序

```bash
curl "http://localhost:8080/api/cloud/videos/list?sort=similarity"
```

## 4. 当前实现说明

- 使用 MySQL 落库，非内存 mock。
- 上传接口只负责创建任务，符合异步处理模式。
- 上传后会尝试调用阿里云 RPC 下发 DNA/TAG 任务，并记录 `provider_job_id`。
- DNA 回调写入 `video_duplicate_result`，并同步更新资产重复度与等级。
- TAG 回调写入 `video_ai_tag`，状态流转为 `PENDING -> SUCCEEDED/FAILED`。
- 回调接口要求 `X-Callback-Token`，用于基础验签防伪造。
