# ElasticSearch 搜索功能配置说明

## 功能概述

已实现基于 ElasticSearch 的全文搜索功能，支持搜索帖子、招募信息和用户，使用 IK 分词器进行中文分词。

## 已完成的工作

### 1. 后端实现

#### ES 文档实体类
- `PostDocument.java` - 帖子文档
- `WantedDocument.java` - 招募信息文档  
- `UserDocument.java` - 用户文档

#### 搜索组件
- `EsSearchComponent.java` - 封装了所有 ES 搜索逻辑
  - `search()` - 综合搜索（帖子+招募+用户）
  - `searchPosts()` - 搜索帖子
  - `searchWanteds()` - 搜索招募信息
  - `searchUsers()` - 搜索用户
  - `getHotKeywords()` - 获取热搜词

#### Controller 接口
- `SearchController.java` - 提供搜索相关的 REST API
  - `/web/search/searchAll` - 综合搜索
  - `/web/search/searchPosts` - 搜索帖子
  - `/web/search/searchWanteds` - 搜索招募
  - `/web/search/searchUsers` - 搜索用户
  - `/web/search/getHotKeywords` - 获取热搜词
  - `/web/search/getSearchHistory` - 获取搜索历史
  - `/web/search/saveSearchHistory` - 保存搜索历史

### 2. 前端实现

#### API 层
- `search.js` - 封装搜索相关的 API 调用

#### 组件
- `SearchDropdown.vue` - 搜索下拉组件
  - 支持抽屉式动画效果（从上往下展开，从下往上收起）
  - 显示搜索历史
  - 显示热搜推荐（前三名高亮显示）
  - 支持搜索建议（关键词高亮）

#### 页面集成
- `Home.vue` - 已集成搜索功能
  - 点击搜索框显示下拉面板
  - 支持回车搜索
  - 点击外部自动关闭下拉面板

## 需要配置的内容

### 1. ElasticSearch 配置

在 `application.yml` 或 `application.properties` 中添加 ES 配置：

```yaml
spring:
  elasticsearch:
    uris: http://localhost:9200
    username: elastic  # 如果启用了安全认证
    password: your_password  # 如果启用了安全认证
```

### 2. 添加 ElasticSearch 依赖

在 `photo-common/pom.xml` 中添加：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-elasticsearch</artifactId>
</dependency>
```

### 3. 创建 ES 索引

使用 Kibana 或 REST API 创建索引，并配置 IK 分词器：

#### 创建帖子索引
```json
PUT /post_index
{
  "settings": {
    "analysis": {
      "analyzer": {
        "ik_max_word": {
          "type": "custom",
          "tokenizer": "ik_max_word"
        },
        "ik_smart": {
          "type": "custom",
          "tokenizer": "ik_smart"
        }
      }
    }
  },
  "mappings": {
    "properties": {
      "postId": {"type": "integer"},
      "userId": {"type": "integer"},
      "title": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart"
      },
      "content": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart"
      },
      "tags": {"type": "keyword"},
      "categoryId": {"type": "integer"},
      "categoryName": {"type": "keyword"},
      "postTime": {"type": "date"},
      "likeCount": {"type": "integer"},
      "commentCount": {"type": "integer"},
      "collectCount": {"type": "integer"},
      "heat": {"type": "double"},
      "avatar": {"type": "keyword"},
      "nickName": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart"
      }
    }
  }
}
```

#### 创建招募索引
```json
PUT /wanted_index
{
  "settings": {
    "analysis": {
      "analyzer": {
        "ik_max_word": {
          "type": "custom",
          "tokenizer": "ik_max_word"
        },
        "ik_smart": {
          "type": "custom",
          "tokenizer": "ik_smart"
        }
      }
    }
  },
  "mappings": {
    "properties": {
      "wantedId": {"type": "integer"},
      "userId": {"type": "integer"},
      "title": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart"
      },
      "content": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart"
      },
      "tags": {"type": "keyword"},
      "categoryId": {"type": "integer"},
      "categoryName": {"type": "keyword"},
      "needType": {"type": "integer"},
      "wantedType": {"type": "integer"},
      "status": {"type": "integer"},
      "money": {"type": "double"},
      "createTime": {"type": "date"},
      "avatar": {"type": "keyword"},
      "nickName": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart"
      }
    }
  }
}
```

#### 创建用户索引
```json
PUT /user_index
{
  "settings": {
    "analysis": {
      "analyzer": {
        "ik_max_word": {
          "type": "custom",
          "tokenizer": "ik_max_word"
        },
        "ik_smart": {
          "type": "custom",
          "tokenizer": "ik_smart"
        }
      }
    }
  },
  "mappings": {
    "properties": {
      "userId": {"type": "integer"},
      "nickName": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart"
      },
      "avatar": {"type": "keyword"},
      "sex": {"type": "integer"},
      "personIntroduction": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart"
      },
      "identify": {"type": "integer"}
    }
  }
}
```

### 4. 数据同步

需要创建数据同步逻辑，将 MySQL 中的数据同步到 ES：

1. **初始化同步**：将现有数据批量导入 ES
2. **增量同步**：在数据增删改时同步更新 ES

建议实现方式：
- 在 Service 层的增删改方法中添加 ES 同步逻辑
- 或使用 Canal 等工具监听 MySQL binlog 自动同步

### 5. 创建搜索结果页面（可选）

当前实现会跳转到 `/search?keyword=xxx`，需要创建对应的搜索结果展示页面。

## 功能特点

1. **智能分词**：使用 IK 分词器，支持中文智能分词
2. **多字段搜索**：同时搜索标题、内容、用户昵称等多个字段
3. **权重优化**：标题字段权重更高（boost=2.0）
4. **抽屉式动画**：搜索下拉框采用流畅的展开/收起动画
5. **搜索历史**：记录用户搜索历史（需实现存储逻辑）
6. **热搜推荐**：展示热门搜索词，前三名特殊标记
7. **实时搜索建议**：输入时显示搜索建议（可扩展）

## 待完善功能

1. 搜索历史的持久化存储（Redis 或数据库）
2. 热搜词的统计和更新逻辑
3. 搜索建议的实现
4. 搜索结果页面的创建
5. 数据同步机制的实现
6. 搜索结果的高亮显示

## 注意事项

1. 确保 ElasticSearch 和 Kibana 已正确安装并启动
2. 确保 IK 分词器插件已安装
3. 索引创建后需要同步现有数据
4. 建议在生产环境使用 ES 集群以保证高可用
5. 定期维护索引，清理无效数据
