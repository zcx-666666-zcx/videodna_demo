获取自定义库实体不同view图片列表。

## 接口说明

本接口目前支持的地域为华北 2（北京）、华东 2（上海）、华东 1（杭州），其他地域暂不支持。

## QPS 限制

本接口的单用户 QPS 限制为 50 次/秒。超过限制，API 调用会被限流，这可能会影响您的业务，请合理调用。更多信息，请参见 [QPS 限制](https://help.aliyun.com/zh/mps/developer-reference/qps-limits)。

## 调试

[您可以在OpenAPI Explorer中直接运行该接口，免去您计算签名的困扰。运行成功后，OpenAPI Explorer可以自动生成SDK代码示例。](https://api.aliyun.com/api/Mts/2014-06-18/ListCustomViews)

 [![](https://img.alicdn.com/tfs/TB16JcyXHr1gK0jSZR0XXbP8XXa-24-26.png) 调试](https://api.aliyun.com/api/Mts/2014-06-18/ListCustomViews)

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
| mts:ListCustomViews | get | \\*全部资源 `*` | 无   | 无   |

## 请求参数

| **名称** | **类型** | **必填** | **描述** | **示例值** |
| --- | --- | --- | --- | --- |
| Algorithm | string | 是   | 自定义类型，取值： - landmark：自定义地标。 - object：自定义物体。 | landmark |
| CustomGroupId | string | 是   | 自定义库 ID。 | 1   |
| CustomEntityId | string | 是   | 自定义库实体 entityID。 | 1   |
| PageNumber | integer | 是   | 页码。 | 1   |
| PageSize | integer | 是   | 每页数量。单页最大数量不超过 50。 | 10  |

## **返回参数**

| **名称** | **类型** | **描述** | **示例值** |
| --- | --- | --- | --- |
|     | object | 返回参数。 |     |
| RequestId | string | 请求 ID，具有唯一性。 | 580e8ce3-3b80-44c5-9f3f-36ac3cc5bdd5 |
| PageNumber | integer | 页码。 | 1   |
| PageSize | integer | 每页数量。 | 10  |
| TotalCount | integer | 总数量。 | 1   |
| CustomViews | object |     |     |
| CustomView | array<object> | 自定义库图片。 |     |
|     | object | 图片详细信息。 |     |
| CustomViewId | string | 自定义库 view 图片 ID。 | 1   |
| ImageUrl | string | 图片 URL。 | http://127.66.\\*\\*.\\*\\*/photo.jpeg |

## 示例

正常返回示例

`JSON`格式

```
{
  "RequestId": "580e8ce3-3b80-44c5-9f3f-36ac3cc5bdd5",
  "PageNumber": 1,
  "PageSize": 10,
  "TotalCount": 1,
  "CustomViews": {
    "CustomView": [
      {
        "CustomViewId": "1",
        "ImageUrl": "http://127.66.**.**/photo.jpeg"
      }
    ]
  }
}
```

## 错误码

| **HTTP status code** | **错误码** | **错误信息** | **描述** |
| --- | --- | --- | --- |
| 500 | InternalError | errorMsg:%s | 内部错误，偶发请重试。 |

访问[错误中心](https://api.aliyun.com/document/Mts/2014-06-18/errorCode)查看更多错误码。

## **变更历史**

更多信息，参考[变更详情](https://api.aliyun.com/document/Mts/2014-06-18/ListCustomViews#workbench-doc-change-demo)。