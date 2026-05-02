提交删除DNA库作业。

## 接口说明

本接口通过指定 DNA 库 ID 实现清空（删除 DNA 库中所有内容，不会删除 DNA 库）或删除（直接删除 DNA 库）操作，如果不指定操作类型，则默认清空 DNA 库。其中，modelId 在\[11, 14\]内的新版本指纹库仅支持删除操作，即 DelType=Delete。

## QPS 限制

本接口的单用户 QPS 限制为 100 次/秒。超过限制，API 调用会被限流，这可能会影响您的业务，请合理调用。更多信息，请参见 [QPS 限制](https://help.aliyun.com/zh/mps/developer-reference/qps-limits)。

## 调试

[您可以在OpenAPI Explorer中直接运行该接口，免去您计算签名的困扰。运行成功后，OpenAPI Explorer可以自动生成SDK代码示例。](https://api.aliyun.com/api/Mts/2014-06-18/SubmitFpDBDeleteJob)

 [![](https://img.alicdn.com/tfs/TB16JcyXHr1gK0jSZR0XXbP8XXa-24-26.png) 调试](https://api.aliyun.com/api/Mts/2014-06-18/SubmitFpDBDeleteJob)

## **授权信息**

下表是API对应的授权信息，可以在RAM权限策略语句的`Action`元素中使用，用来给RAM用户或RAM角色授予调用此API的权限。具体说明如下：

-   操作：是指具体的权限点。
    
-   访问级别：是指每个操作的访问级别，取值为写入（Write）、读取（Read）或列出（List）。
    
-   资源类型：是指操作中支持授权的资源类型。具体说明如下：
    
    -   对于必选的资源类型，用前面加 \* 表示。
        
    -   对于不支持资源级授权的操作，用`全部资源`表示。
        
-   条件关键字：是指云产品自身定义的条件关键字。
    
-   关联操作：是指成功执行操作所需要的其他权限。操作者必须同时具备关联操作的权限，操作才能成功。
    

| **操作** | **访问级别** | **资源类型** | **条件关键字** | **关联操作** |
| --- | --- | --- | --- | --- |
| mts:SubmitFpDBDeleteJob |     | \\*全部资源 `*` | 无   | 无   |

## 请求参数

| **名称** | **类型** | **必填** | **描述** | **示例值** |
| --- | --- | --- | --- | --- |
| PipelineId | string | 否   | 管道 ID，用于绑定消息通知。可以通过 **MPS 控制台** > **全局设置** > **管道**获取。 | fb712a6890464059b1b2ea7c8647\\*\\*\\*\\* |
| FpDBId | string | 是   | DNA 库 ID，可以从[提交新建 DNA 库](https://help.aliyun.com/zh/mps/api-createfpshotdb)的返回参数中获取。 | 88c6ca184c0e47098a5b665e2a12\\*\\*\\*\\* |
| UserData | string | 否   | 用户自定义数据，支持中英文、数字等，最大长度 128 个字节。 | example data |
| DelType | string | 否   | 操作类型，支持类型： - **Purge**：清空 DNA 库，即删除 DNA 库中所有内容，不会删除 DNA 库。 - **Delete**：删除 DNA 库，即删除此 DNA 库。其中，modelId 在\\[11, 14\\]内的新版本指纹库仅支持删除操作。 - 默认值：**Purge**。 | Purge |

## **返回参数**

| **名称** | **类型** | **描述** | **示例值** |
| --- | --- | --- | --- |
|     | object |     |     |
| RequestId | string | 请求 ID。 | 4247B23C-26DE-529F-8D9F-FD6811AE979B |
| JobId | string | 清空或删除 DNA 库作业 ID。建议您保存此 ID 便于后续使用其他接口时使用。 | d98459323c024947a104f6a50cbf\\*\\*\\*\\* |

## 示例

正常返回示例

`JSON`格式

```
{
  "RequestId": "4247B23C-26DE-529F-8D9F-FD6811AE979B",
  "JobId": "d98459323c024947a104f6a50cbf****"
}
```

## 错误码

| **HTTP status code** | **错误码** | **错误信息** | **描述** |
| --- | --- | --- | --- |
| 500 | InternalError | The operation has failed due to some unknown error, exception or failure. |     |

访问[错误中心](https://api.aliyun.com/document/Mts/2014-06-18/errorCode)查看更多错误码。

## **变更历史**

更多信息，参考[变更详情](https://api.aliyun.com/document/Mts/2014-06-18/SubmitFpDBDeleteJob#workbench-doc-change-demo)。