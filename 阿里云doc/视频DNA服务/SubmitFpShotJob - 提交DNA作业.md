查询DNA底库中是否存在相同或者相近的DNA结果。

## 接口说明

-   本接口可以提交视频、音频、图片和文本 DNA 作业。
    
-   该接口为[异步接口](https://help.aliyun.com/zh/mps/developer-reference/explanation-of-the-asynchronous-task-processing-flow)，提交任务后返回任务 ID（此时任务尚未完成，任务将进入后台排队异步执行），最终结果将通过回调通知，也可通过[查询 DNA 作业结果](https://help.aliyun.com/zh/mps/developer-reference/api-mts-2014-06-18-queryfpshotjoblist)主动查询任务状态。
    
-   DNA 相关接口功能，目前开通的地域为华北 2（北京）、华东 2（上海）、华东 1（杭州）、亚太东南 1（新加坡）、沙特（利雅得）由合作伙伴运营，其他地域暂不支持。其中，文本 DNA 相关功能，目前仅支持华东 2（上海）地域使用。
    
-   输入文件格式限制如下：
    -   图片格式：jpeg、png、bmp。
        
    -   视频格式：mp4、avi、mkv、mpg、ts、mov、flv、mxf。
        
    -   视频编码：MPEG2、MPEG4、H264、HEVC、WMV。
        
-   文本 DNA 使用场景：底库仅支持入库 TextType=Text 的长文本字符串，搜索指定 TextType=ASR 的输入是 ASR 识别结果，包含 start、end、text 的 JSON 字符串数组。
    

## QPS 限制

本接口的单用户 QPS 限制为 100 次/秒。超过限制，API 调用会被限流，这可能会影响您的业务，请合理调用。更多信息，请参见 [QPS 限制](https://help.aliyun.com/zh/mps/developer-reference/qps-limits)。

## 调试

[您可以在OpenAPI Explorer中直接运行该接口，免去您计算签名的困扰。运行成功后，OpenAPI Explorer可以自动生成SDK代码示例。](https://api.aliyun.com/api/Mts/2014-06-18/SubmitFpShotJob)

 [![](https://img.alicdn.com/tfs/TB16JcyXHr1gK0jSZR0XXbP8XXa-24-26.png) 调试](https://api.aliyun.com/api/Mts/2014-06-18/SubmitFpShotJob)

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
| mts:SubmitFpShotJob |     | \\*全部资源 `*` | 无   | 无   |

## 请求参数

| **名称** | **类型** | **必填** | **描述** | **示例值** |
| --- | --- | --- | --- | --- |
| Input | string | 是   | 作业输入文件地址，支持 OSS 地址、HTTP 地址、视频点播（VoD）媒资等形式。 - OSS 地址：OSS 三元组，JSONString。例如：{"Bucket":"test-bucket","Location":"oss-cn-shanghai","Object":"test.mp4"} - HTTP 地址：公网可下载的地址。例如：http://example-test-\\*\\*\\*\\*.mp4。 - 视频点播（VOD）媒资地址：媒资 Id，JSONString。例如：{"MediaId":"99238\\*\\*\\*321"} **说明** OSS 的地域和媒资存储地域需要与当前 MPS 所在地域保持一致。 | {"Bucket":"example-bucket-\\*\\*\\*\\*","Location":"oss-cn-shanghai","Object":"example-\\*\\*\\*\\*.flv"} |
| PipelineId | string | 否   | 管道 ID，用于绑定消息通知。可通过**媒体处理控制台**\\>**全局设置**\\>**管道**获取。 | 88c6ca184c0e47098a5b665e2a12\\*\\*\\*\\* |
| FpShotConfig | string | 是   | 视频 DNA 配置，JSON 对象。更多信息，请参见 [FpShotConfig 详情](https://help.aliyun.com/zh/mps/developer-reference/dnaparameter-details)。 | { "PrimaryKey": "12345\\*\\*\\*\\*", "SaveType": "save", "FpDBId": "417f2ada5999daf\\*\\*\\*\\*" } |
| UserData | string | 否   | 用户自定义数据，最大长度 128 个字节，不能以特殊字符开头。 | testid-\\*\\*\\*\\* |

## **返回参数**

| **名称** | **类型** | **描述** | **示例值** |
| --- | --- | --- | --- |
|     | object | 返回参数。 |     |
| RequestId | string | 请求 ID。 | 25818875-5F78-4A13-BEF6-D7393642CA58 |
| JobId | string | 视频 DNA 作业 ID。建议您保存此 ID 便于后续调用其他相关接口时使用。 | 2a0697e35a7342859f733a9190c4\\*\\*\\*\\* |

**异步通知消息参数**

| 名称  | 类型  | 描述  |
| --- | --- | --- |
| Type | String | 消息类型。 |
| FpShotJobNotify | AliyunFpShotJobNotify | 视频 DNA 作业，参见[数据类型 AliyunFpShotJobNotify](https://help.aliyun.com/zh/mps/developer-reference/data-types)。 |
| UserData | String | 用户自定义数据。 |

## 示例

正常返回示例

`JSON`格式

```
{
  "RequestId": "25818875-5F78-4A13-BEF6-D7393642CA58",
  "JobId": "2a0697e35a7342859f733a9190c4****"
}
```

## 错误码

访问[错误中心](https://api.aliyun.com/document/Mts/2014-06-18/errorCode)查看更多错误码。

## **变更历史**

更多信息，参考[变更详情](https://api.aliyun.com/document/Mts/2014-06-18/SubmitFpShotJob#workbench-doc-change-demo)。