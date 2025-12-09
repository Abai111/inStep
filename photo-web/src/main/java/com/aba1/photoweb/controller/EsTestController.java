package com.aba1.photoweb.controller;

import com.aba1.entity.vo.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/esTest")
public class EsTestController extends ABaseController {

    @Resource
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Resource
    private RestHighLevelClient elasticsearchClient;

    @GetMapping("/ping")
    public ResponseVO testConnection() {
        try {
            boolean ping = elasticsearchClient.ping(RequestOptions.DEFAULT);
            Map<String, Object> result = new HashMap<>();
            result.put("connected", ping);
            result.put("message", ping ? "ES连接成功" : "ES连接失败");
            return getSuccessResponseVO(result);
        } catch (Exception e) {
            log.error("ES连接测试失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("connected", false);
            result.put("error", e.getMessage());
            return getSuccessResponseVO(result);
        }
    }

    @GetMapping("/checkIndex")
    public ResponseVO checkIndices() {
        try {
            Map<String, Boolean> indices = new HashMap<>();
            indices.put("photo_post", elasticsearchClient.indices()
                    .exists(new GetIndexRequest("photo_post"), RequestOptions.DEFAULT));
            indices.put("photo_wanted", elasticsearchClient.indices()
                    .exists(new GetIndexRequest("photo_wanted"), RequestOptions.DEFAULT));
            indices.put("photo_user", elasticsearchClient.indices()
                    .exists(new GetIndexRequest("photo_user"), RequestOptions.DEFAULT));
            return getSuccessResponseVO(indices);
        } catch (Exception e) {
            log.error("检查索引失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("error", e.getMessage());
            return getSuccessResponseVO(result);
        }
    }
}
