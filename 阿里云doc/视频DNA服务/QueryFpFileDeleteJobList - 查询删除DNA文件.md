查询删除DNA文件作业。

## 接口说明

本接口通过 DNA 文件删除作业 ID 查询作业详情，如果为空则返回最近 20 个作业列表。

## [](#qps-限制)QPS 限制

本接口的单用户 QPS 限制为 100 次/秒。超过限制，API 调用会被限流，这可能会影响您的业务，请合理调用。更多信息，请参见 [QPS 限制](https://help.aliyun.com/zh/mps/developer-reference/qps-limits)。

## 调试

[您可以在OpenAPI Explorer中直接运行该接口，免去您计算签名的困扰。运行成功后，OpenAPI Explorer可以自动生成SDK代码示例。](https://api.aliyun.com/api/Mts/2014-06-18/QueryFpFileDeleteJobList)

[![](https://img.alicdn.com/tfs/TB16JcyXHr1gK0jSZR0XXbP8XXa-24-26.png)调试](https://api.aliyun.com/api/Mts/2014-06-18/QueryFpFileDeleteJobList)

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
| mts:QueryFpFileDeleteJobList | get | \\*全部资源 `*` | 无   | 无   |

## 请求参数

| 名称  | 类型  | 必填  | 描述  | 示例值 |
| --- | --- | --- | --- | --- |
| JobIds | string | 否   | DNA 删除作业 ID，可以从[提交删除 DNA 文件作业](https://help.aliyun.com/zh/mps/api-submitdeletedna)的返回参数中获取。以半角逗号（,）分隔，如果为空则返回最近 20 个作业列表。 | d98459323c024947a104f6a50cbf\\*\\*\\*\\*,c2dc694696f1441591c5012a73c1\\*\\*\\*\\* |

## 返回参数

| 名称  | 类型  | 描述  | 示例值 |
| --- | --- | --- | --- |
|     | object | 返回参数。 |     |
| RequestId | string | 请求 ID。 | D127C68E-F1A1-4CE5-A874-8FF724881A12 |
| FpFileDeleteJobList | array<object> | 删除的 DNA 作业列表。更多信息请参见[数据类型 FpFileDeleteJob](https://help.aliyun.com/zh/mps/developer-reference/datatypes)。 |     |
| FpFileDeleteJob | object | 返回参数。 |     |
| CreationTime | string | 创建时间。 | 2020-06-30T00:33:18Z |
| Status | string | 作业状态。可取值： - **Queuing**：排队中。 - **Analysing**：分析中。 - **Success**：成功。 - **Fail**：失败。 | Success |
| FinishTime | string | 完成时间。 | 2020-06-30T00:34:02Z |
| UserData | string | 用户自定义数据。 | example data |
| Code | string | 分析失败时错误码。如果执行成功则不返回。 | ServiceUnavailable |
| Message | string | 分析失败时错误信息。如果执行成功则不返回。 | The request has failed due to a temporary failure of the server. |
| PipelineId | string | 管道 ID。 | fb712a6890464059b1b2ea7c8647\\*\\*\\*\\* |
| FpDBId | string | DNA 库 ID。 | 88c6ca184c0e47098a5b665e2a12\\*\\*\\*\\* |
| Id  | string | 作业 ID。 | 25bacf2824614bcf9273dc0744db\\*\\*\\*\\* |
| FileIds | string | 文件 ID。 | 41e6536e4f2250e2e9bf26cdea19\\*\\*\\*\\* |
| NonExistIds | array | 返回参数。 |     |
| String | string | 不存在的作业 ID 列表。 | c2dc694696f1441591c5012a73c1\\*\\*\\*\\* |

## 示例

正常返回示例

`JSON`格式

```
{
  "RequestId": "D127C68E-F1A1-4CE5-A874-8FF724881A12",
  "FpFileDeleteJobList": {
    "FpFileDeleteJob": [
      {
        "CreationTime": "2020-06-30T00:33:18Z",
        "Status": "Success",
        "FinishTime": "2020-06-30T00:34:02Z",
        "UserData": "example data",
        "Code": "ServiceUnavailable",
        "Message": "The request has failed due to a temporary failure of the server.",
        "PipelineId": "fb712a6890464059b1b2ea7c8647****",
        "FpDBId": "88c6ca184c0e47098a5b665e2a12****",
        "Id": "25bacf2824614bcf9273dc0744db****",
        "FileIds": "41e6536e4f2250e2e9bf26cdea19****"
      }
    ]
  },
  "NonExistIds": {
    "String": [
      "c2dc694696f1441591c5012a73c1****"
    ]
  }
}
```

## 错误码

| HTTP status code | 错误码 | 错误信息 |
| --- | --- | --- |
| 500 | InternalError | The operation has failed due to some unknown error, exception or failure. |

访问[错误中心]( https://api.aliyun.com/document/Mts/2014-06-18/errorCode)查看更多错误码。