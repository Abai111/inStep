package com.aba1.component;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class EsIndexInitializer implements CommandLineRunner {

    @Resource
    private EsSearchComponent esSearchComponent;

    @Override
    public void run(String... args) throws Exception {
        log.info("开始检查 Elasticsearch 索引...");
        
        try {
            ElasticsearchClient client = esSearchComponent.getEsClient();
            if (client == null) {
                log.warn("Elasticsearch 客户端未初始化，跳过索引检查");
                return;
            }

            checkAndCreateIndex(client, "photo_post", getPostIndexMapping());
            checkAndCreateIndex(client, "photo_wanted", getWantedIndexMapping());
            checkAndCreateIndex(client, "photo_user", getUserIndexMapping());
            
            log.info("Elasticsearch 索引检查完成");
        } catch (Exception e) {
            log.error("Elasticsearch 索引初始化失败: {}", e.getMessage(), e);
        }
    }

    private void checkAndCreateIndex(ElasticsearchClient client, String indexName, String mapping) {
        try {
            boolean exists = client.indices().exists(ExistsRequest.of(e -> e.index(indexName))).value();
            
            if (!exists) {
                log.info("索引 {} 不存在，开始创建...", indexName);
                client.indices().create(c -> c
                        .index(indexName)
                        .withJson(new java.io.StringReader(mapping))
                );
                log.info("索引 {} 创建成功", indexName);
            } else {
                log.info("索引 {} 已存在", indexName);
            }
        } catch (Exception e) {
            log.error("检查/创建索引 {} 失败: {}", indexName, e.getMessage());
        }
    }

    private String getPostIndexMapping() {
        return "{\n" +
                "  \"settings\": {\n" +
                "    \"number_of_shards\": 1,\n" +
                "    \"number_of_replicas\": 0,\n" +
                "    \"analysis\": {\n" +
                "      \"analyzer\": {\n" +
                "        \"ik_max_word_analyzer\": {\n" +
                "          \"type\": \"ik_max_word\"\n" +
                "        },\n" +
                "        \"ik_smart_analyzer\": {\n" +
                "          \"type\": \"ik_smart\"\n" +
                "        }\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"mappings\": {\n" +
                "    \"properties\": {\n" +
                "      \"postId\": { \"type\": \"integer\" },\n" +
                "      \"userId\": { \"type\": \"integer\" },\n" +
                "      \"title\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"content\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"tags\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"categoryId\": { \"type\": \"integer\" },\n" +
                "      \"categoryName\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"nickName\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"avatar\": { \"type\": \"keyword\" },\n" +
                "      \"postTime\": { \"type\": \"date\" },\n" +
                "      \"likeCount\": { \"type\": \"integer\" },\n" +
                "      \"commentCount\": { \"type\": \"integer\" },\n" +
                "      \"imagePath\": { \"type\": \"nested\" }\n" +
                "    }\n" +
                "  }\n" +
                "}";
    }

    private String getWantedIndexMapping() {
        return "{\n" +
                "  \"settings\": {\n" +
                "    \"number_of_shards\": 1,\n" +
                "    \"number_of_replicas\": 0,\n" +
                "    \"analysis\": {\n" +
                "      \"analyzer\": {\n" +
                "        \"ik_max_word_analyzer\": {\n" +
                "          \"type\": \"ik_max_word\"\n" +
                "        },\n" +
                "        \"ik_smart_analyzer\": {\n" +
                "          \"type\": \"ik_smart\"\n" +
                "        }\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"mappings\": {\n" +
                "    \"properties\": {\n" +
                "      \"wantedId\": { \"type\": \"integer\" },\n" +
                "      \"userId\": { \"type\": \"integer\" },\n" +
                "      \"title\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"content\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"tags\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"categoryId\": { \"type\": \"integer\" },\n" +
                "      \"categoryName\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"nickName\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"avatar\": { \"type\": \"keyword\" },\n" +
                "      \"needType\": { \"type\": \"integer\" },\n" +
                "      \"wantedType\": { \"type\": \"integer\" },\n" +
                "      \"status\": { \"type\": \"integer\" },\n" +
                "      \"money\": { \"type\": \"double\" },\n" +
                "      \"createTime\": { \"type\": \"date\" },\n" +
                "      \"imagePath\": { \"type\": \"nested\" }\n" +
                "    }\n" +
                "  }\n" +
                "}";
    }

    private String getUserIndexMapping() {
        return "{\n" +
                "  \"settings\": {\n" +
                "    \"number_of_shards\": 1,\n" +
                "    \"number_of_replicas\": 0,\n" +
                "    \"analysis\": {\n" +
                "      \"analyzer\": {\n" +
                "        \"ik_max_word_analyzer\": {\n" +
                "          \"type\": \"ik_max_word\"\n" +
                "        },\n" +
                "        \"ik_smart_analyzer\": {\n" +
                "          \"type\": \"ik_smart\"\n" +
                "        }\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"mappings\": {\n" +
                "    \"properties\": {\n" +
                "      \"userId\": { \"type\": \"integer\" },\n" +
                "      \"nickName\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"personIntroduction\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_max_word\",\n" +
                "        \"search_analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"avatar\": { \"type\": \"keyword\" },\n" +
                "      \"phone\": { \"type\": \"keyword\" },\n" +
                "      \"sex\": { \"type\": \"integer\" },\n" +
                "      \"joinTime\": { \"type\": \"date\" },\n" +
                "      \"lastLoginTime\": { \"type\": \"date\" }\n" +
                "    }\n" +
                "  }\n" +
                "}";
    }
}
