注销⼀张⾃定义⼈脸，或者注销某个⾃定义⼈物下的所有⼈脸。

## 接口说明

本接口可以注销一张自定义人脸，或者注销某个自定义人物库下的所有人脸或人物库。

## [](#qps-限制)QPS 限制

本接口的单用户 QPS 限制为 100 次/秒。超过限制，API 调用会被限流，这可能会影响您的业务，请合理调用。更多信息，请参见 [QPS 限制](https://help.aliyun.com/zh/mps/developer-reference/qps-limits)。

## 调试

[您可以在OpenAPI Explorer中直接运行该接口，免去您计算签名的困扰。运行成功后，OpenAPI Explorer可以自动生成SDK代码示例。](https://api.aliyun.com/api/Mts/2014-06-18/UnregisterCustomFace)

[![](https://img.alicdn.com/tfs/TB16JcyXHr1gK0jSZR0XXbP8XXa-24-26.png)调试](https://api.aliyun.com/api/Mts/2014-06-18/UnregisterCustomFace)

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
| mts:UnregisterCustomFace |     | \\*全部资源 `*` | 无   | 无   |

## 请求参数

| 名称  | 类型  | 必填  | 描述  | 示例值 |
| --- | --- | --- | --- | --- |
| CategoryId | string | 是   | ⼈物库 ID。⽤于唯⼀标识⼀个⾃定义⼈物库，由调⽤者⽣成，调⽤者⾃⼰保证唯⼀性。 **注意** 不能与系统⼈物库 ID 相同 ，如相同则默认使用系统人物库。最⻓⽀持 120 字符，不限中英文，不区分⼤⼩写。可以通过列出人物库所有人物和人脸信息接口查询。 | CategoryId001-\\*\\*\\*\\* |
| PersonId | string | 是   | ⼈物 ID。用于唯一标识一个自定义人物。由调用者自己保证唯一性。 最⻓⽀持 120 字符，不限中英文，不区分⼤⼩写。可以通过[列出人物库所有人物和人脸信息](https://help.aliyun.com/zh/mps/api-lists-all-objects-and-their-faces-in-the-inventory)接口查询。如果填“ALL”，表示注销该 CategoryId 下所有⼈脸，同时删除该人物库。 | PersonId001-\\*\\*\\*\\* |
| FaceId | string | 是   | 人脸 ID。用于唯一标识一张人脸，由调用者自己保证唯一性。 最⻓⽀持 120 字符，不限中英文，不区分⼤⼩写。可以通过[列出人物库所有人物和人脸信息](https://help.aliyun.com/zh/mps/api-lists-all-objects-and-their-faces-in-the-inventory)接口查询。如果填“ALL”，表示注销该 PersonId 下所有⼈脸。 | 15\\*\\*\\*\\* |

## 返回参数

| 名称  | 类型  | 描述  | 示例值 |
| --- | --- | --- | --- |
|     | object | 返回参数。 |     |
| RequestId | string | 请求 ID | 1A3347BF-7BCE-40A6-B33E-43C2B8A9A278 |

## 示例

正常返回示例

`JSON`格式

```
{
  "RequestId": "1A3347BF-7BCE-40A6-B33E-43C2B8A9A278"
}
```

## 错误码

| HTTP status code | 错误码 | 错误信息 | 描述  |
| --- | --- | --- | --- |
| 400 | InvalidParameter | errorMsg:%s | \\- |
| 500 | InternalError | errorMsg:%s | 内部错误，偶发请重试。 |

访问[错误中心]( https://api.aliyun.com/document/Mts/2014-06-18/errorCode)查看更多错误码。

### [](#sdk-示例)SDK 示例

-   [Java SDK](https://help.aliyun.com/zh/mps/developer-reference/sdk-for-java)
-   [Python SDK](https://help.aliyun.com/zh/mps/developer-reference/sdk-for-python)
-   [Php SDK](https://help.aliyun.com/zh/mps/developer-reference/sdk-for-php)