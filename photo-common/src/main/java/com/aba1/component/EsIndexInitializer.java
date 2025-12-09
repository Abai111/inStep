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
                        .settings(s -> s
                                .numberOfShards("1")
                                .numberOfReplicas("0")
                        )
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
        return "{}";
    }

    private String getWantedIndexMapping() {
        return "{}";
    }

    private String getUserIndexMapping() {
        return "{}";
    }
}
