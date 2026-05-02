查询DNA库。

## 接口说明

-   本接口根据 DNA 库 ID 返回 DNA 库的状态、信息等。
    
-   文本 DNA 相关功能目前仅支持华东 2（上海）地域使用。
    
-   本接口一次最多查询 10 个 DNA 库。
    

## QPS 限制

本接口的单用户 QPS 限制为 100 次/秒。超过限制，API 调用会被限流，这可能会影响您的业务，请合理调用。更多信息，请参见 [QPS 限制](https://help.aliyun.com/zh/mps/developer-reference/qps-limits)。

## 调试

[您可以在OpenAPI Explorer中直接运行该接口，免去您计算签名的困扰。运行成功后，OpenAPI Explorer可以自动生成SDK代码示例。](https://api.aliyun.com/api/Mts/2014-06-18/ListFpShotDB)

 [![](https://img.alicdn.com/tfs/TB16JcyXHr1gK0jSZR0XXbP8XXa-24-26.png) 调试](https://api.aliyun.com/api/Mts/2014-06-18/ListFpShotDB)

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
| mts:ListFpShotDB | get | \\*全部资源 `*` | 无   | 无   |

## 请求参数

| **名称** | **类型** | **必填** | **描述** | **示例值** |
| --- | --- | --- | --- | --- |
| FpDBIds | string | 否   | DNA 库 ID 列表，可以从[提交新建 DNA 库](https://help.aliyun.com/zh/mps/api-createfpshotdb)的返回参数中获取。⼀次最多查 10 个，ID 之间⽤半角逗号（,）分隔。 | 2288c6ca184c0e47098a5b665e2a12\\*\\*\\*\\*,ae687c02fe944327ba9631e50da2\\*\\*\\*\\* |

## **返回参数**

| **名称** | **类型** | **描述** | **示例值** |
| --- | --- | --- | --- |
|     | object | 返回参数。 |     |
| FpShotDBList | object |     |     |
| FpShotDB | array<object> | DNA 库列表。 |     |
|     | object | DNA 库详细信息。 |     |
| Status | string | DNA 库的状态。默认值：**offline**（离线）。**active** 表示 DNA 库可用。可取值： - **offline**：离线。 - **active**：在线。 - **paused**：暂停。 - **deleted**：删除。 | active |
| Description | string | DNA 库描述。 | 这是一个文本DNA库 |
| Name | string | DNA 库名称。 | test-\\*\\*\\*\\* |
| ModelId | integer | DNA 库模型 ID。⽂本 DNA ModelId 为 **11**，视频 DNA ModelId 为 **12**，音频 DNA ModelId 为 **13**，图片 DNA ModelId 为 **14**。 | 11  |
| FpDBId | string | DNA 库 ID。 | 88c6ca184c0e47098a5b665e2a12\\*\\*\\*\\* |
| RequestId | string | 请求 ID。 | 25818875-5F78-4A13-BEF6-D7393642CA58 |
| NonExistIds | object |     |     |
| String | array | 不存在的 DNA 库 ID 列表。 |     |
|     | string | 不存在的 DNA 库 ID，无数据时该参数不返回。 | ae687c02fe944327ba9631e50da2\\*\\*\\*\\* |

## 示例

正常返回示例

`JSON`格式

```
{
  "FpShotDBList": {
    "FpShotDB": [
      {
        "Status": "active",
        "Description": "这是一个文本DNA库",
        "Name": "test-****",
        "ModelId": 11,
        "FpDBId": "88c6ca184c0e47098a5b665e2a12****"
      }
    ]
  },
  "RequestId": "25818875-5F78-4A13-BEF6-D7393642CA58",
  "NonExistIds": {
    "String": [
      "ae687c02fe944327ba9631e50da2****"
    ]
  }
}
```

## 错误码

访问[错误中心](https://api.aliyun.com/document/Mts/2014-06-18/errorCode)查看更多错误码。

## **变更历史**

更多信息，参考[变更详情](https://api.aliyun.com/document/Mts/2014-06-18/ListFpShotDB#workbench-doc-change-demo)。