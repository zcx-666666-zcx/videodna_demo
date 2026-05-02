# API文档：云盘视频DNA与标签服务（给前端）

> 服务名：`demo_videodna`  
> Base URL：`http://localhost:8080`  
> 目标：上传后异步拿到标签与重复度（0-100），并支持相似度排序。  
> 说明：DNA底层使用阿里云 MPS 视频DNA（`SubmitFpShotJob` + `QueryFpShotJobList`）链路。

---

## 1) 上传完成回调（创建资产并触发AI任务）

- **URL**: `POST /api/cloud/videos/upload/callback`
- **Content-Type**: `application/json`
- **请求体**

```json
{
  "tenantId": "tenant-a",
  "spaceId": "space-1",
  "fileName": "video1.mp4",
  "fileUrl": "mediaId:407edf6140ae71f19d73752281ec0102",
  "size": 10485760,
  "durationSeconds": 128
}
```

`fileUrl` 支持：
- `mediaId:<VOD媒体ID>`（推荐）
- `http(s)://...`
- MPS `Input` JSON 字符串（高级用法）

- **响应**

```json
{
  "assetId": "asset-xxxx",
  "taskIds": ["dna-xxxx", "tag-xxxx"]
}
```

---

## 2) 查询AI状态

- **URL**: `GET /api/cloud/videos/{assetId}/ai-status`
- **响应**

```json
{
  "assetId": "asset-xxxx",
  "dnaStatus": "PROCESSING",
  "tagStatus": "PROCESSING"
}
```

状态枚举：`PENDING | PROCESSING | SUCCEEDED | FAILED`

---

## 3) 主动刷新AI状态（建议前端轮询调用）

- **URL**: `POST /api/cloud/videos/{assetId}/ai-status/refresh`
- **用途**
  - 主动查询阿里云任务状态
  - 回写 DNA 结果到本地数据库
  - 刷新后可再调 `ai-status` / `similar`

- **响应**

```json
{
  "assetId": "asset-xxxx",
  "dnaStatus": "SUCCEEDED",
  "tagStatus": "SUCCEEDED"
}
```

---

## 4) 查询相似/重复结果（核心）

- **URL**: `GET /api/cloud/videos/{assetId}/similar`
- **响应**

```json
[
  {
    "matchedAssetId": "primary-key-or-asset-id",
    "score": 98,
    "startTime": 2,
    "endTime": 14
  }
]
```

说明：
- `score` 已是 `0-100` 百分比分值，前端可直接展示 `98%`
- 分值换算：`round(Similarity * 100)`

---

## 5) 查询标签结果

- **URL**: `GET /api/cloud/videos/{assetId}/tags?source=all`
- **Query 参数**
  - `source`：`all | ai | user`，默认 `all`
- **响应**

```json
[
  {
    "id": 101,
    "tagName": "工业车间",
    "type": "scene",
    "confidence": 0.96,
    "source": "aliyun-smarttag"
  }
]
```

---

## 5.1) 用户手工新增标签

- **URL**: `POST /api/cloud/videos/{assetId}/tags/manual`
- **Content-Type**: `application/json`
- **请求体**

```json
{
  "tagType": "custom",
  "tagName": "客户重点素材",
  "confidence": 1.0
}
```

- **响应**

```json
{
  "id": 205,
  "tagName": "客户重点素材",
  "type": "custom",
  "confidence": 1.0,
  "source": "user"
}
```

---

## 5.2) 用户手工删除标签

- **URL**: `DELETE /api/cloud/videos/{assetId}/tags/{tagId}`
- **说明**
  - 仅允许删除 `source=user` 的手工标签
  - `source=ai` 的自动标签不可通过该接口删除

---

## 6) 云盘列表（支持按相似度排序）

- **URL**: `GET /api/cloud/videos/list?sort=similarity`
- **响应（节选）**

```json
[
  {
    "assetId": "asset-xxxx",
    "fileName": "video1.mp4",
    "duplicateScore": 98,
    "tags": [
      {
        "id": 101,
        "tagName": "工业车间",
        "type": "scene",
        "confidence": 0.96,
        "source": "aliyun-smarttag"
      }
    ]
  }
]
```

前端展示建议：
- 主列表显示 `duplicateScore%`
- 支持“按相似度排序”
- 建议阈值色彩：
  - `>=90` 高风险重复
  - `70~89` 疑似重复
  - `<70` 低重复

---

## 7) 常见错误（前端可识别）

- `404 asset not found`
  - 路径中的 `{assetId}` 未替换成真实值
- `401 invalid callback token`
  - 仅回调接口需要，前端一般不直接调用
- `PROCESSING` 长时间不变
  - 需继续调用 `/ai-status/refresh`，并确认三方任务完成

---

## 8) 与阿里云官方口径对应关系

- 任务提交：`SubmitFpShotJob`
- 任务查询：`QueryFpShotJobList`
- 分值来源：`FpShotResult.FpShots[].Similarity`（0~1）-> 本服务转成 `0~100`

---

## 9) 已验证联调样例（2026-04-27）

阿里云 `QueryFpShotJobList` 返回（节选）：

- `State = Success`
- `Code = 0`
- `FpShotResult.FpShots[0].Similarity = "1.0000"`
- `FpShotResult.FpShots[0].PrimaryKey = "demo-primary-key"`

服务侧刷新后接口返回（节选）：

```json
{"assetId":"asset-0495fb0c-c8a0-4c4c-801c-85972bd532b2","dnaStatus":"SUCCEEDED","tagStatus":"PROCESSING"}
```

相似结果接口返回（节选）：

```json
[{"matchedAssetId":"demo-primary-key","score":100,"startTime":0,"endTime":7}]
```

说明：
- 该样例已证明“重复率百分比（0-100）”链路可用；
- 当前样例为同源视频命中，因此 `score=100`；
- `tagStatus=PROCESSING` 不影响 DNA 重复率结果读取。

---

## 10) OSS 直连火山视频理解（单存储方案）

> 目标：客户端只上传阿里云 OSS，不再双传火山；后端将 OSS 签名 URL 作为输入提交火山理解任务。

### 10.1 提交理解任务

- **URL**: `POST /api/cloud/videos/volc/understanding/submit`
- **Content-Type**: `application/json`
- **请求体**

```json
{
  "tenantId": "tenant-a",
  "spaceId": "space-1",
  "fileName": "video1.mp4",
  "ossSignedUrl": "https://oss-cn-xxx.aliyuncs.com/demo/video1.mp4?...signature...",
  "prompt": "请输出视频摘要和标签，JSON格式返回",
  "callbackArgs": "tenant-a|space-1|video1.mp4"
}
```

- **响应**

```json
{
  "assetId": "asset-xxxx",
  "taskId": "understanding-xxxx",
  "runId": "lb:75d9a9d137a***",
  "status": "PROCESSING",
  "provider": "VOLCENGINE"
}
```

### 10.2 查询理解任务状态

- **URL**: `GET /api/cloud/videos/{assetId}/volc/understanding/{taskId}`

- **响应（处理中）**

```json
{
  "assetId": "asset-xxxx",
  "taskId": "understanding-xxxx",
  "runId": "lb:75d9a9d137a***",
  "status": "PROCESSING",
  "content": "",
  "code": "",
  "message": ""
}
```

- **响应（成功）**

```json
{
  "assetId": "asset-xxxx",
  "taskId": "understanding-xxxx",
  "runId": "lb:75d9a9d137a***",
  "status": "SUCCEEDED",
  "content": "视频讲述了……",
  "code": "",
  "message": ""
}
```

### 10.3 火山执行完成回调

- **URL**: `POST /api/cloud/videos/volc/understanding/callback`
- **Header**: `X-Callback-Token: <VIDEO_AI_CALLBACK_TOKEN>`

回调收到后会按 `RunId` 回写任务状态与内容，资产状态更新为：
- 成功：`READY`
- 失败：`FAILED`

### 10.4 配置项（application.yaml）

```yaml
video-ai:
  volc:
    enabled: false
    access-key: ${VOLC_ACCESS_KEY:}
    secret-key: ${VOLC_SECRET_KEY:}
    host: ${VOLC_HOST:https://vod.volcengineapi.com}
    version: ${VOLC_VERSION:2025-01-01}
    task-type: Vision
    prompt: 请总结视频内容，并输出主题、场景、人物、动作、情绪和建议标签。
    doubao-vision-endpoint: ${VOLC_DOUBAO_VISION_ENDPOINT:}
    doubao-text-endpoint: ${VOLC_DOUBAO_TEXT_ENDPOINT:}
    asr-app-id: ${VOLC_ASR_APP_ID:}
```
