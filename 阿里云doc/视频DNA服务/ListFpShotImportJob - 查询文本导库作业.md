查询文本导库作业。

## 接口说明

文本 DNA 相关接口目前仅支持华东 2（上海）地域使用。

## [](#qps-限制)QPS 限制

本接口的单用户 QPS 限制为 100 次/秒。超过限制，API 调用会被限流，这可能会影响您的业务，请合理调用。更多信息，请参见 [QPS 限制](https://help.aliyun.com/zh/mps/developer-reference/qps-limits)。

## 调试

[您可以在OpenAPI Explorer中直接运行该接口，免去您计算签名的困扰。运行成功后，OpenAPI Explorer可以自动生成SDK代码示例。](https://api.aliyun.com/api/Mts/2014-06-18/ListFpShotImportJob)

[![](https://img.alicdn.com/tfs/TB16JcyXHr1gK0jSZR0XXbP8XXa-24-26.png)调试](https://api.aliyun.com/api/Mts/2014-06-18/ListFpShotImportJob)

## 授权信息

下表是API对应的授权信息，可以在RAM权限策略语句的`Action`元素中使用，用来给RAM用户或RAM角色授予调用此API的权限。具体说明如下：

-   操作：是指具体的权限点。
-   访问级别：是指每个操作的访问级别，取值为写入（Write）、读取（Read）或列出（List）。
-   资源类型：是指操作中支持授权的资源类型。具体说明如下：
    -   对于必选的资源类型，用前面加 \* 表示。
    -   对于不支持资源级授权的操作，用`全部资源`表示。
-   条件关键字：是指云产品自身定义的条件关键字。
-   关联操作：是指成功执行操作所需要的其他权限。操作者必须同时具备关联操作的权限，操作才能成功。

| 操作  | 访问级别 | 资源类型 | 条件关键字 | 关联操作 |
| --- | --- | --- | --- | --- |
| mts:ListFpShotImportJob | get | \\*全部资源 `*` | 无   | 无   |

## 请求参数

| 名称  | 类型  | 必填  | 描述  | 示例值 |
| --- | --- | --- | --- | --- |
| JobIds | string | 是   | 作业 ID 列表，可以从[提交文本导库作业](https://help.aliyun.com/zh/mps/api-submits-a-task-for-managing-the-library-configuration-of-this)的返回参数中获取。一次最多查询 10 个，用半角逗号（,）分隔。 | 88c6ca184c0e47098a5b665e2a12\\*\\*\\*\\*,c074b118ace44395a02063a5ab94\\*\\*\\*\\* |

## 返回参数

| 名称  | 类型  | 描述  | 示例值 |
| --- | --- | --- | --- |
|     | object | 返回参数。 |     |
| RequestId | string | 请求 ID。 | 25818875-5F78-4A13-BEF6-D7393642CA58 |
| NonExistIds | array | 不存在的作业 ID 列表，无数据时该结构不返回。 |     |
| String | string | 不存在的作业 ID。 | 88c6ca184c0e47098a5b665e2a12\\*\\*\\*\\* |
| FpShotImportJobList | array<object> | 文本 DNA 导库作业。 |     |
| FpShotImportJob | object | 文本 DNA 导库作业详细信息。 |     |
| Id  | string | 导库 ID。 | 25bacf2824614bcf9273dc0744db\\*\\*\\*\\* |
| FpDBId | string | DNA 库 ID。 | 2288c6ca184c0e47098a5b665e2a12\\*\\*\\*\\* |
| PipelineId | string | 作业管道 ID。 | ebb51ee30f0b49aba959823fa991\\*\\*\\*\\* |
| FpImportConfig | string | 导库配置。 | ""  |
| Status | string | 导库作业状态。可取值： - Processing：处理中。 - Fail：失败。 - Success：成功。 | Success |
| Code | string | 导库作业错误码。 | 0   |
| Message | string | 导库作业错误信息。 | Success |
| CreateTime | string | 创建时间。 | 2020-06-30T00:33:18Z |
| FinishTime | string | 结束时间。 | 2020-06-30T00:34:02Z |
| UserData | string | 用户自定义数据。 | 001 |
| Input | string | 输入文件。 | {\\\\"Bucket\\\\":\\\\"mts-example\\*\\*\\*\\*\\\\",\\\\"Location\\\\":\\\\"oss-cn-shanghai\\\\",\\\\"Object\\\\":\\\\"test-0828/video/test.mp4\\\\"} |
| ProcessMessage | string | 导库任务处理信息。 | http://testbucket.oss-cn-shanghai.aliyuncs.com/932ajjw\\*\\*\\*32ssoj\\_importResult.txt |

## 示例

正常返回示例

`JSON`格式

```
{
  "RequestId": "25818875-5F78-4A13-BEF6-D7393642CA58",
  "NonExistIds": [
    "88c6ca184c0e47098a5b665e2a12****"
  ],
  "FpShotImportJobList": [
    {
      "Id": "25bacf2824614bcf9273dc0744db****",
      "FpDBId": "2288c6ca184c0e47098a5b665e2a12****",
      "PipelineId": "ebb51ee30f0b49aba959823fa991****",
      "FpImportConfig": "",
      "Status": "Success",
      "Code": 0,
      "Message": "Success",
      "CreateTime": "2020-06-30T00:33:18Z",
      "FinishTime": "2020-06-30T00:34:02Z",
      "UserData": "001",
      "Input": "{\\\"Bucket\\\":\\\"mts-example****\\\",\\\"Location\\\":\\\"oss-cn-shanghai\\\",\\\"Object\\\":\\\"test-0828/video/test.mp4\\\"}",
      "ProcessMessage": "http://testbucket.oss-cn-shanghai.aliyuncs.com/932ajjw***32ssoj_importResult.txt"
    }
  ]
}
```

## 错误码

访问[错误中心]( https://api.aliyun.com/document/Mts/2014-06-18/errorCode)查看更多错误码。