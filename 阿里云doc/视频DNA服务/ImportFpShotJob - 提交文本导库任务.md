提交文本导库任务。

## 接口说明

-   本接口将文本批量导入文本 DNA 库，通过提取文本特征进行保存。
-   文本 DNA 相关功能目前仅支持华东 2（上海）地域使用。

## [](#qps-限制)QPS 限制

本接口的单用户 QPS 限制为 100 次/秒。超过限制，API 调用会被限流，这可能会影响您的业务，请合理调用。更多信息，请参见 [QPS 限制](https://help.aliyun.com/zh/mps/developer-reference/qps-limits)。

## 调试

[您可以在OpenAPI Explorer中直接运行该接口，免去您计算签名的困扰。运行成功后，OpenAPI Explorer可以自动生成SDK代码示例。](https://api.aliyun.com/api/Mts/2014-06-18/ImportFpShotJob)

[![](https://img.alicdn.com/tfs/TB16JcyXHr1gK0jSZR0XXbP8XXa-24-26.png)调试](https://api.aliyun.com/api/Mts/2014-06-18/ImportFpShotJob)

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
| mts:ImportFpShotJob |     | \\*全部资源 `*` | 无   | 无   |

## 请求参数

| 名称  | 类型  | 必填  | 描述  | 示例值 |
| --- | --- | --- | --- | --- |
| Input | string | 是   | 导库⽂件的 OSS 地址，JSON 对象。例如：`{"Bucket":"example-bucket","Location":"oss-cn-shanghai","Object":"example.txt"}`。 **说明** OSS 的地域需要与当前 MPS 所在地域保持一致。 | {"Bucket":"example-bucket","Location":"oss-cn-shanghai","Object":"example.txt"} |
| PipelineId | string | 否   | 管道 ID，可以通过 **MPS 控制台** > **全局设置** > **管道**获取。⽤于区分业务，绑定消息通知。若不传，则使⽤默认管道，不绑定消息通知。 | ae687c02fe944327ba9631e50da2\\*\\*\\*\\* |
| FpImportConfig | string | 是   | 导库配置，JSON 对象。 例如：`{"SaveType":"onlysave"}`。其中`SaveType`表示存储类型，取值包括： - **save**：去重入库。 - **onlysave**：仅入库。 | {"SaveType":"onlysave"} |
| UserData | string | 否   | 用户自定义数据，支持中英文、数字、特殊符号。最大长度 128 字节。 | {"Chapter":"平凡的\\*\\*\\*\\*/平凡的\\*\\*\\*\\*第⼆部/第⼆部第47章.txt"} |
| FpDBId | string | 是   | DNA 库 ID，⽤于批量导⼊⽂本特征，⼀个库只能并⾏处理⼀个导库任务。可以从[提交新建 DNA 库](https://help.aliyun.com/zh/mps/api-createfpshotdb)的返回参数中获取。 | 88c6ca184c0e47098a5b665e2a12\\*\\*\\*\\* |

其中，输入文件内容为所有待导入的文件信息，一行一条信息结构体，JSON 结构，包含如下参数：

| 名称  | 类型  | 是否必选 | 描述  |
| --- | --- | --- | --- |
| PrimaryKey | String | 是   | 唯⼀的⽂本主键，唯⼀性由⽤户保证。 |
| Bucket | String | 是   | ⽂本⽂件所在 OSS Bucket，遵守 OSS Bucket 定义，详情请参见[术语表 Bucket](https://help.aliyun.com/zh/mps/developer-reference/terms)。 |
| Location | String | 是   | ⽂本⽂件 OSS Bucket 所在数据中⼼（OSSLocation），遵守 OSS Location 定义。详情请参见[术语表 Location](https://help.aliyun.com/zh/mps/developer-reference/terms)。目前仅支持 oss-cn-shanghai。 |
| Object | String | 是   | ⽂本⽂件（OSSObject），遵循 RFC 2396（UTF-8 编码，并进行 URLEncode。更多信息，请参见 [URLEncode 说明](https://help.aliyun.com/zh/mps/developer-reference/url-encoding)），遵守 OSSObject 定义，更多信息请参见[术语表 Object](https://help.aliyun.com/zh/mps/developer-reference/terms)。 |
| UserData | String | 否   | ⽤户⾃定义数据，JSON 格式，可以设置底库书名+章节名，如：{"Chapter":"平凡的\\*\\*\\*\\*/平凡的\\*\\*\\*\\*第⼆部/第⼆部第 47 章.txt"}；最⼤⻓度 128 个字节。 |

## 返回参数

| 名称  | 类型  | 描述  | 示例值 |
| --- | --- | --- | --- |
|     | object | 返回参数。 |     |
| RequestId | string | 请求 ID。 | 25818875-5F78-4A13-BEF6-D7393642CA58 |
| JobId | string | 批量导库作业 ID。建议您保存此 ID 便于后续调用其他接口时使用。 | c074b118ace44395a02063a5ab94\\*\\*\\*\\* |

## 示例

正常返回示例

`JSON`格式

```
{
  "RequestId": "25818875-5F78-4A13-BEF6-D7393642CA58",
  "JobId": "c074b118ace44395a02063a5ab94****"
}
```

## 错误码

访问[错误中心]( https://api.aliyun.com/document/Mts/2014-06-18/errorCode)查看更多错误码。