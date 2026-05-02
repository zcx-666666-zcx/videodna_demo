查询智能标签作业的分析模板。

## 接口说明

本接口通过模板 ID 查询模板，如果不传入模板 ID 则默认查询当前 RAM 用户所有模板。

## [](#qps-限制)QPS 限制

本接口的单用户 QPS 限制为 100 次/秒。超过限制，API 调用会被限流，这可能会影响您的业务，请合理调用。更多信息，请参见 [QPS 限制](https://help.aliyun.com/zh/mps/developer-reference/qps-limits)。

## 调试

[您可以在OpenAPI Explorer中直接运行该接口，免去您计算签名的困扰。运行成功后，OpenAPI Explorer可以自动生成SDK代码示例。](https://api.aliyun.com/api/Mts/2014-06-18/QuerySmarttagTemplateList)

[![](https://img.alicdn.com/tfs/TB16JcyXHr1gK0jSZR0XXbP8XXa-24-26.png)调试](https://api.aliyun.com/api/Mts/2014-06-18/QuerySmarttagTemplateList)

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
| mts:QuerySmarttagTemplateList | get | \\*全部资源 `*` | 无   | 无   |

## 请求参数

| 名称  | 类型  | 必填  | 描述  | 示例值 |
| --- | --- | --- | --- | --- |
| TemplateId | string | 否   | 模板 ID，可以从[添加模板](https://help.aliyun.com/zh/mps/api-add-a-template)的返回参数中获取。若指定该参数，则只返回该模板的信息；否则返回当前 RAM⽤户所有模板的信息。 | 05de22f255284c7a8d2aab535dde\\*\\*\\*\\* |

## 返回参数

| 名称  | 类型  | 描述  | 示例值 |
| --- | --- | --- | --- |
|     | object | 返回参数。 |     |
| RequestId | string | 请求 ID。 | 5210DBB0-E327-4D45-ADBC-0B83C8796E26 |
| Templates | array<object> | 模板列表。 |     |
| Template | object | 模板详细信息。 |     |
| AnalyseTypes | string | 分析类型，可能返回一个或多个。可取值： - **ocr**：从图像⽂字中识别出标签 。 - **asr**：从⾳频语⾳中识别出标签 。 - **classification**：视频分类 。 - **shows**：视频识别节⽬ 。 - **face**：视频识别⼈脸 。 - **role**：视频识别⼈物⻆⾊ 。 - **object**：视频识别物体 。 - **tvstation**：视频识别台标。 - **action**：视频识别动作事件 。 - **emotion**：视频识别表情 。 - **landmark**：视频识别地标 。 - **scene**：视频识别场景。 - **movieIp**：视频识别影视 IP。 - **subtitle**：字幕提取功能。 | ocr,asr,classification,shows,face,role,object,tvstation,action,emotion,landmark,scene |
| Industry | string | ⾏业。默认值：**common**（通用行业）。可取值： - **microVideo**：小视频行业。 - **common**：通用行业。 | common |
| IsDefault | boolean | 是否为默认模板。可取值： - **true**：是 - **false**：否 | false |
| TemplateName | string | 模板名称。 | example-\\*\\*\\*\\* |
| TemplateId | string | 模板 ID。 | 05de22f255284c7a8d2aab535dde\\*\\*\\*\\* |
| FaceCategoryIds | string | 系统⼈脸库 ID，可能返回一个或多个。可取值： - celebrity：明星⼈物。 - politician：政治⼈物。 - sensitive：敏感⼈物。 | politician,sensitive,celebrity |
| FaceCustomParamsConfig | string | 人脸算法的参数，JSON String 形式，目前支持人脸检测阈值和人脸识别阈值。取值： - **faceDetThreshold**：人脸检测阈值，默认阈值 0.999，只对陌生人脸分析有效。 - **faceRegThreshold**：人脸识别阈值，默认阈值 0.9。 | { "faceDetThreshold":0.999, "faceRegThreshold":0.9 } |
| ObjectGroupIds | string | 参与识别的物体库 ID 列表。 | general,item,weapon,animal |
| LandmarkGroupIds | string | 参与识别的地域库 ID 列表。 | common |
| Scene | string | 场景，可取值： - **search**：搜索场景。 - **recommend**：推荐场景。 | search |
| LabelType | string | 标注类型，默认值 **auto**。目前支持类型： - **auto**：机器打标。 - **hmi**：人机协同。 | hmi |
| LabelVersion | string | 指定智能标签版本，默认为"1.0"。可取值： - 1.0：智能标签 1.0， - 2.0：智能标签 2.0（CPV 标签） - 2.0-custom：智能标签 2.0-custom（CPV 标签定制模型） | 1.0 |
| KnowledgeConfig | string | 智能标签 2.0 和 2.0-custom 模式下，设置返回标签结果中识别到知识图谱信息字段范围。更多知识图谱信息请参见[智能标签作业知识图谱字段说明](https://help.aliyun.com/zh/mps/developer-reference/knowledge-graph-fields-in-smart-tagging-jobs)。不填写或者 knowledgeConfig 为空或者 knowledgeConfig 非法（不为 JSON String）时，默认输出以下字段： - movie： - name：IP 名称 - alias：IP 别名 - chnl：类别 - genre：类型 - country：制片国家、地区 - language：语言 - releaseYear：发布年份 - music： - songName：歌曲名称 - artistName：歌手姓名 - artistArea：歌手所属地区，华语/日本/韩国/欧美/其他 - albumName：专辑名称 - person： - name：姓名 - gender：性别 - citizenship：国籍 - occupation：职业 - classification：类型 - nationality：民族 - birthPlace：出生地 - birthDate：出生日期 - landmark - name：名称 - nameEn：英文名 - description：描述 - address：地址 - item - brandName：品牌 - finegrainName：细粒度描述 | { "movie":"name,alias,chnl,genre", "music":"songName,artistName", "person":"name,gender" } |
| KeywordConfig | string | 关键词标签配置。type 代表词性类别选择，可多选，用半角逗号（,）分隔，当前有以下类别： - name：人名 - location：地名 - organization：机构名 - other：其他 **说明** 当不传 KeywordConfig 时或者 Keyword 字段非法（不为 JSON String）或者 KeywordsConfig 不包含 type 字段或者 type 字段非法时默认返回 type 全部类型关键词。 | { "type": "name,location,organization,other" } |

## 示例

正常返回示例

`JSON`格式

```
{
  "RequestId": "5210DBB0-E327-4D45-ADBC-0B83C8796E26",
  "Templates": {
    "Template": [
      {
        "AnalyseTypes": "ocr,asr,classification,shows,face,role,object,tvstation,action,emotion,landmark,scene",
        "Industry": "common",
        "IsDefault": false,
        "TemplateName": "example-****",
        "TemplateId": "05de22f255284c7a8d2aab535dde****",
        "FaceCategoryIds": "politician,sensitive,celebrity",
        "FaceCustomParamsConfig": {
          "faceDetThreshold": 0.999,
          "faceRegThreshold": 0.9
        },
        "ObjectGroupIds": "general,item,weapon,animal",
        "LandmarkGroupIds": "common",
        "Scene": "search",
        "LabelType": "hmi",
        "LabelVersion": 1,
        "KnowledgeConfig": {
          "movie": "name,alias,chnl,genre",
          "music": "songName,artistName",
          "person": "name,gender"
        },
        "KeywordConfig": {
          "type": "name,location,organization,other"
        }
      }
    ]
  }
}
```

## 错误码

访问[错误中心]( https://api.aliyun.com/document/Mts/2014-06-18/errorCode)查看更多错误码。

## 变更历史

| 变更时间 | 变更内容概要 | 操作  |
| --- | --- | --- |
| 2022-09-06 | OpenAPI 返回结构发生变更 | [查看变更详情](https://api.aliyun.com/document/Mts/2014-06-18/QuerySmarttagTemplateList?updateTime=2022-09-06#workbench-doc-change-demo) |

### [](#sdk-示例)SDK 示例

-   [Java SDK](https://help.aliyun.com/zh/mps/developer-reference/sdk-for-java)
-   [Python SDK](https://help.aliyun.com/zh/mps/developer-reference/sdk-for-python)
-   [Php SDK](https://help.aliyun.com/zh/mps/developer-reference/sdk-for-php)