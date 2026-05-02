提交新建DNA库作业。

## 接口说明

-   本接口可以新建视频、音频、图片和文本 DNA 库。
    
-   文本 DNA 相关接口目前仅支持华东 2（上海）地域使用。
    
-   单个用户默认可以创建指纹库个数为 5 个，如需提高，请提交工单申请。无用指纹库可以调用 SubmitFpDBDeleteJob 接口删除。
    

## QPS 限制

本接口的单用户 QPS 限制为 100 次/秒。超过限制，API 调用会被限流，这可能会影响您的业务，请合理调用。更多信息，请参见 [QPS 限制](https://help.aliyun.com/zh/mps/developer-reference/qps-limits)。

## 调试

[您可以在OpenAPI Explorer中直接运行该接口，免去您计算签名的困扰。运行成功后，OpenAPI Explorer可以自动生成SDK代码示例。](https://api.aliyun.com/api/Mts/2014-06-18/CreateFpShotDB)

 [![](https://img.alicdn.com/tfs/TB16JcyXHr1gK0jSZR0XXbP8XXa-24-26.png) 调试](https://api.aliyun.com/api/Mts/2014-06-18/CreateFpShotDB)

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
| mts:CreateFpShotDB | create | \\*全部资源 `*` | 无   | 无   |

## 请求参数

| **名称** | **类型** | **必填** | **描述** | **示例值** |
| --- | --- | --- | --- | --- |
| Name | string | 是   | DNA 库名称。 | example name |
| ModelId | integer | 否   | DNA 库模型 ID。 - 文本 DNA Modelld 为 **11** - 视频 DNA ModelId 为 **12** - 音频 DNA ModelId 为 **13** - 图片 DNA ModelId 为 **14**。 | 12  |
| Config | string | 否   | 指纹库配置。默认为空，做定制化配置。字符串类型，JSON 格式。 | null |
| Description | string | 否   | DNA 库描述。 | 这是一个文本DNA库 |

## **返回参数**

| **名称** | **类型** | **描述** | **示例值** |
| --- | --- | --- | --- |
|     | object | 返回参数。 |     |
| RequestId | string | 请求 ID。 | 25818875-5F78-4A13-BEF6-D7393642CA58 |
| FpShotDB | object | DNA 库详细信息。 |     |
| Description | string | DNA 库描述。 | 这是一个文本DNA库 |
| State | string | DNA 库的状态。新建成功后默认为 **offline** 状态，待后台处理完成后会自动转换成 **active** 状态。 | offline |
| Name | string | DNA 库名称。 | example-name-\\*\\*\\*\\* |
| FpDBId | string | DNA 库 ID。建议您保存此 ID 便于后续调用其他相关接口时使用。 | 88c6ca184c0e47098a5b665e2a12\\*\\*\\*\\* |
| ModelId | integer | DNA 库模型 ID。 | 11  |
| Config | string | DNA 库配置。 | null |

## 示例

正常返回示例

`JSON`格式

```
{
  "RequestId": "25818875-5F78-4A13-BEF6-D7393642CA58",
  "FpShotDB": {
    "Description": "这是一个文本DNA库",
    "State": "offline",
    "Name": "example-name-****",
    "FpDBId": "88c6ca184c0e47098a5b665e2a12****",
    "ModelId": 11,
    "Config": "null"
  }
}
```

## 错误码

访问[错误中心](https://api.aliyun.com/document/Mts/2014-06-18/errorCode)查看更多错误码。

## **变更历史**

更多信息，参考[变更详情](https://api.aliyun.com/document/Mts/2014-06-18/CreateFpShotDB#workbench-doc-change-demo)。