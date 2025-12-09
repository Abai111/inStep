# Elasticsearch 索引重建步骤

## 问题原因
- 旧索引没有配置 IK 分词器
- 数字可以搜索是因为默认分词器对数字完整分词
- 中文搜索失败是因为没有中文分词器

## 解决步骤

### 1. 检查 IK 分词器是否安装

打开浏览器访问 Kibana: http://localhost:5601

在 Dev Tools 中执行：
```
GET /_cat/plugins?v
```

应该看到 `analysis-ik` 插件。如果没有，需要先安装 IK 分词器。

### 2. 删除旧索引

在 Kibana Dev Tools 中执行以下命令删除旧索引：

```
DELETE /photo_post
DELETE /photo_wanted
DELETE /photo_user
```

或者在命令行中执行：
```powershell
# 删除 photo_post 索引
$headers = @{Authorization = "Basic " + [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("elastic:elastic"))}
Invoke-WebRequest -Uri "https://localhost:9200/photo_post" -Method Delete -Headers $headers -SkipCertificateCheck

# 删除 photo_wanted 索引
Invoke-WebRequest -Uri "https://localhost:9200/photo_wanted" -Method Delete -Headers $headers -SkipCertificateCheck

# 删除 photo_user 索引
Invoke-WebRequest -Uri "https://localhost:9200/photo_user" -Method Delete -Headers $headers -SkipCertificateCheck
```

### 3. 重启应用

重启 Spring Boot 应用，索引会自动创建并应用新的 IK 分词器映射。

### 4. 验证索引映射

在 Kibana Dev Tools 中执行：

```
GET /photo_post/_mapping
```

应该看到 title、content、tags 等字段配置了：
```json
{
  "analyzer": "ik_max_word",
  "search_analyzer": "ik_smart"
}
```

### 5. 测试 IK 分词器

在 Kibana Dev Tools 中测试分词效果：

```
POST /photo_post/_analyze
{
  "analyzer": "ik_max_word",
  "text": "你好世界"
}
```

应该返回：
```json
{
  "tokens": [
    {"token": "你好"},
    {"token": "世界"}
  ]
}
```

### 6. 重新同步数据

索引重建后是空的，需要重新发布帖子或者编写批量同步脚本。

## 如果 IK 分词器未安装

下载对应版本的 IK 分词器（8.11.3）：
```
https://github.com/medcl/elasticsearch-analysis-ik/releases/download/v8.11.3/elasticsearch-analysis-ik-8.11.3.zip
```

解压到 Elasticsearch 的 plugins/ik 目录，然后重启 Elasticsearch。

## 验证搜索功能

重建索引后，发布一个标题为"你好世界"的帖子，然后：
- 搜索"你好" - 应该能找到
- 搜索"世界" - 应该能找到
- 搜索"你" - 应该能找到
- 搜索"好" - 应该能找到
