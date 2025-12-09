package com.aba1.component;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import com.aba1.entity.document.PostDocument;
import com.aba1.entity.document.UserDocument;
import com.aba1.entity.document.WantedDocument;
import com.aba1.entity.po.*;
import com.aba1.entity.query.PostImageQuery;
import com.aba1.entity.query.PostInfoQuery;
import com.aba1.entity.query.WantedImageQuery;
import com.aba1.entity.query.WantedInfoQuery;
import com.aba1.mappers.PostImageMapper;
import com.aba1.mappers.PostInfoMapper;
import com.aba1.mappers.WantedImageMapper;
import com.aba1.mappers.WantedInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.ssl.SSLContextBuilder;
import org.elasticsearch.client.RestClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import javax.net.ssl.SSLContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component("esSearchComponent")
@Slf4j
public class EsSearchComponent {

    @Value("${spring.elasticsearch.uris:https://127.0.0.1:9200}")
    private String esUri;

    @Value("${spring.elasticsearch.username:elastic}")
    private String username;

    @Value("${spring.elasticsearch.password:elastic}")
    private String password;

    private ElasticsearchClient esClient;
    private RestClient restClient;

    @Resource
    private PostInfoMapper<PostInfo, PostInfoQuery> postInfoMapper;

    @Resource
    private PostImageMapper<PostImage, PostImageQuery> postImageMapper;

    @Resource
    private WantedInfoMapper<WantedInfo, WantedInfoQuery> wantedInfoMapper;

    @Resource
    private WantedImageMapper<WantedImage, WantedImageQuery> wantedImageMapper;

    @PostConstruct
    public void init() {
        try {
            BasicCredentialsProvider credsProv = new BasicCredentialsProvider();
            credsProv.setCredentials(
                    AuthScope.ANY,
                    new UsernamePasswordCredentials(username, password)
            );

            SSLContext sslContext = SSLContextBuilder.create()
                    .loadTrustMaterial((chain, authType) -> true)
                    .build();

            restClient = RestClient.builder(HttpHost.create(esUri))
                    .setHttpClientConfigCallback(hc -> hc
                            .setDefaultCredentialsProvider(credsProv)
                            .setSSLContext(sslContext)
                            .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                            .setKeepAliveStrategy((response, context) -> 30000)
                    )
                    .setRequestConfigCallback(rc -> rc
                            .setConnectTimeout(5000)
                            .setSocketTimeout(60000)
                    )
                    .build();

            RestClientTransport transport = new RestClientTransport(
                    restClient,
                    new JacksonJsonpMapper()
            );

            esClient = new ElasticsearchClient(transport);
            log.info("Elasticsearch 客户端初始化成功, URI: {}, 用户名: {}", esUri, username);

            // 测试连接
            try {
                boolean ping = esClient.ping().value();
                log.info("Elasticsearch 连接测试: {}", ping ? "成功" : "失败");
            } catch (Exception pingEx) {
                log.error("Elasticsearch 连接测试失败: {}", pingEx.getMessage());
            }
        } catch (Exception e) {
            log.error("Elasticsearch 客户端初始化失败: {}", e.getMessage(), e);
        }
    }

    @PreDestroy
    public void destroy() {
        try {
            if (restClient != null) {
                restClient.close();
            }
        } catch (Exception e) {
            log.error("关闭 Elasticsearch 客户端失败: {}", e.getMessage());
        }
    }

    public ElasticsearchClient getEsClient() {
        return esClient;
    }

    public List<PostDocument> searchPosts(String keyword, Integer pageNo, Integer pageSize) {
        try {
            if (esClient == null) {
                log.error("Elasticsearch 客户端未初始化");
                return new ArrayList<>();
            }

            log.info("开始搜索帖子 - 关键词: {}, 页码: {}, 每页: {}", keyword, pageNo, pageSize);

            // 构建查询
            co.elastic.clients.elasticsearch._types.query_dsl.Query query =
                    co.elastic.clients.elasticsearch._types.query_dsl.Query.of(q -> q
                            .bool(b -> b
                                    .should(sh -> sh.match(m -> m.field("title").query(keyword).boost(3.0f)))
                                    .should(sh -> sh.match(m -> m.field("content").query(keyword).boost(2.0f)))
                                    .should(sh -> sh.match(m -> m.field("tags").query(keyword).boost(1.5f)))
                                    .minimumShouldMatch("1")
                            )
                    );

            log.info("查询 DSL: {}", query.toString());

            SearchResponse<PostDocument> response = esClient.search(s -> s
                            .index("photo_post")
                            .from((pageNo - 1) * pageSize)
                            .size(pageSize)
                            .query(query),
                    PostDocument.class
            );

            log.info("搜索完成 - 总命中数: {}, 返回数: {}",
                    response.hits().total().value(),
                    response.hits().hits().size());

            List<PostDocument> results = response.hits().hits().stream()
                    .map(Hit::source)
                    .collect(Collectors.toList());

            log.info("搜索结果: {} 条记录", results.size());
            return results;
        } catch (Exception e) {
            log.error("搜索帖子失败 - 关键词: {}, 错误详情: {}", keyword, e.getMessage(), e);
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<WantedDocument> searchWanted(String keyword, Integer pageNo, Integer pageSize) {
        try {
            if (esClient == null) {
                log.error("Elasticsearch 客户端未初始化");
                return new ArrayList<>();
            }

            log.info("开始搜索招募 - 关键词: {}, 页码: {}, 每页: {}", keyword, pageNo, pageSize);

            SearchResponse<WantedDocument> response = esClient.search(s -> s
                            .index("photo_wanted")
                            .from((pageNo - 1) * pageSize)
                            .size(pageSize)
                            .query(q -> q
                                    .bool(b -> b
                                            .should(sh -> sh.match(m -> m.field("title").query(keyword).boost(3.0f)))
                                            .should(sh -> sh.match(m -> m.field("content").query(keyword).boost(2.0f)))
                                            .should(sh -> sh.match(m -> m.field("tags").query(keyword).boost(1.5f)))
                                            .must(mu -> mu.term(t -> t.field("status").value(0)))
                                            .minimumShouldMatch("1")
                                    )
                            ),
                    WantedDocument.class
            );

            log.info("搜索招募完成 - 总命中数: {}, 返回数: {}",
                    response.hits().total() != null ? response.hits().total().value() : 0,
                    response.hits().hits().size());

            List<WantedDocument> results = response.hits().hits().stream()
                    .map(Hit::source)
                    .collect(Collectors.toList());

            log.info("招募搜索结果: {} 条记录", results.size());
            return results;
        } catch (Exception e) {
            log.error("搜索招募失败 - 关键词: {}, 错误详情: {}", keyword, e.getMessage(), e);
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<UserDocument> searchUsers(String keyword, Integer pageNo, Integer pageSize) {
        try {
            if (esClient == null) {
                log.error("Elasticsearch 客户端未初始化");
                return new ArrayList<>();
            }

            log.info("开始搜索用户 - 关键词: {}, 页码: {}, 每页: {}", keyword, pageNo, pageSize);

            SearchResponse<UserDocument> response = esClient.search(s -> s
                            .index("photo_user")
                            .from((pageNo - 1) * pageSize)
                            .size(pageSize)
                            .query(q -> q
                                    .bool(b -> b
                                            .should(sh -> sh.match(m -> m.field("nickName").query(keyword).boost(3.0f)))
                                            .should(sh -> sh.match(m -> m.field("personIntroduction").query(keyword).boost(1.0f)))
                                            .minimumShouldMatch("1")
                                    )
                            ),
                    UserDocument.class
            );

            log.info("搜索用户完成 - 总命中数: {}, 返回数: {}",
                    response.hits().total() != null ? response.hits().total().value() : 0,
                    response.hits().hits().size());

            List<UserDocument> results = response.hits().hits().stream()
                    .map(Hit::source)
                    .collect(Collectors.toList());

            log.info("用户搜索结果: {} 条记录", results.size());
            return results;
        } catch (Exception e) {
            log.error("搜索用户失败 - 关键词: {}, 错误详情: {}", keyword, e.getMessage(), e);
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public Map<String, Object> searchAll(String keyword, Integer pageNo, Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        result.put("posts", searchPosts(keyword, pageNo, pageSize));
        result.put("wanted", searchWanted(keyword, pageNo, pageSize));
        result.put("users", searchUsers(keyword, pageNo, pageSize));
        return result;
    }

    public void indexPost(PostDocument postDocument) {
        try {
            if (esClient == null) {
                log.error("Elasticsearch 客户端未初始化");
                return;
            }
            esClient.index(i -> i
                    .index("photo_post")
                    .id(String.valueOf(postDocument.getPostId()))
                    .document(postDocument)
            );
            log.info("索引帖子成功: {}", postDocument.getPostId());
        } catch (Exception e) {
            log.error("索引帖子失败: {}", e.getMessage(), e);
        }
    }

    public void indexWanted(WantedDocument wantedDocument) {
        try {
            if (esClient == null) {
                log.error("Elasticsearch 客户端未初始化");
                return;
            }
            esClient.index(i -> i
                    .index("photo_wanted")
                    .id(String.valueOf(wantedDocument.getWantedId()))
                    .document(wantedDocument)
            );
            log.info("索引招募成功: {}", wantedDocument.getWantedId());
        } catch (Exception e) {
            log.error("索引招募失败: {}", e.getMessage(), e);
        }
    }

    public void indexUser(UserDocument userDocument) {
        try {
            if (esClient == null) {
                log.error("Elasticsearch 客户端未初始化");
                return;
            }
            esClient.index(i -> i
                    .index("photo_user")
                    .id(String.valueOf(userDocument.getUserId()))
                    .document(userDocument)
            );
            log.info("索引用户成功: {}", userDocument.getUserId());
        } catch (Exception e) {
            log.error("索引用户失败: {}", e.getMessage(), e);
        }
    }

    public void deletePost(Integer postId) {
        try {
            if (esClient == null) {
                log.error("Elasticsearch 客户端未初始化");
                return;
            }
            esClient.delete(d -> d
                    .index("photo_post")
                    .id(String.valueOf(postId))
            );
            log.info("删除帖子索引成功: {}", postId);
        } catch (Exception e) {
            log.error("删除帖子索引失败: {}", e.getMessage(), e);
        }
    }

    public void deleteWanted(Integer wantedId) {
        try {
            if (esClient == null) {
                log.error("Elasticsearch 客户端未初始化");
                return;
            }
            esClient.delete(d -> d
                    .index("photo_wanted")
                    .id(String.valueOf(wantedId))
            );
            log.info("删除招募索引成功: {}", wantedId);
        } catch (Exception e) {
            log.error("删除招募索引失败: {}", e.getMessage(), e);
        }
    }

    public void syncPostToEs(PostInfo postInfo) {
        if (postInfo == null || postInfo.getPostId() == null) return;
        try {
            PostInfo fullPost = postInfoMapper.selectByPostId(postInfo.getPostId());
            if (fullPost == null) {
                log.warn("帖子不存在，无法同步: {}", postInfo.getPostId());
                return;
            }

            List<PostImage> postImages = postImageMapper.selectPostImageListByPostId(postInfo.getPostId());

            PostDocument doc = new PostDocument();
            BeanUtils.copyProperties(fullPost, doc);
            doc.setImagePath(postImages != null ? postImages : new ArrayList<PostImage>());
            indexPost(doc);
            log.info("同步帖子到 ES: {}, 昵称: {}, 分类: {}, 图片数: {}",
                    fullPost.getPostId(), fullPost.getNickName(), fullPost.getCategoryName(),
                    postImages != null ? postImages.size() : 0);
        } catch (Exception e) {
            log.error("同步帖子到 ES 失败: {}", e.getMessage(), e);
        }
    }

    public void syncWantedToEs(WantedInfo wantedInfo) {
        if (wantedInfo == null || wantedInfo.getWantedId() == null) return;
        try {
            WantedInfo fullWanted = wantedInfoMapper.selectByWantedId(wantedInfo.getWantedId());
            if (fullWanted == null) {
                log.warn("招募不存在，无法同步: {}", wantedInfo.getWantedId());
                return;
            }

            WantedImageQuery query = new WantedImageQuery();
            query.setWantedId(wantedInfo.getWantedId());
            List<WantedImage> wantedImages = wantedImageMapper.selectList(query);

            WantedDocument doc = new WantedDocument();
            BeanUtils.copyProperties(fullWanted, doc);
            doc.setImagePath(wantedImages != null ? wantedImages : new ArrayList<WantedImage>());
            indexWanted(doc);
            log.info("同步招募到 ES: {}, 昵称: {}, 分类: {}, 图片数: {}",
                    fullWanted.getWantedId(), fullWanted.getNickName(), fullWanted.getCategoryName(),
                    wantedImages != null ? wantedImages.size() : 0);
        } catch (Exception e) {
            log.error("同步招募到 ES 失败: {}", e.getMessage(), e);
        }
    }

    public void syncUserToEs(UserInfo userInfo) {
        if (userInfo == null) return;
        try {
            UserDocument doc = new UserDocument();
            BeanUtils.copyProperties(userInfo, doc);
            indexUser(doc);
            log.info("同步用户到 ES: {}", userInfo.getUserId());
        } catch (Exception e) {
            log.error("同步用户到 ES 失败: {}", e.getMessage(), e);
        }
    }

    public void deletePostFromEs(Integer postId) {
        if (postId == null) return;
        try {
            deletePost(postId);
            log.info("从 ES 删除帖子: {}", postId);
        } catch (Exception e) {
            log.error("从 ES 删除帖子失败: {}", e.getMessage(), e);
        }
    }

    public void deleteWantedFromEs(Integer wantedId) {
        if (wantedId == null) return;
        try {
            deleteWanted(wantedId);
            log.info("从 ES 删除招募: {}", wantedId);
        } catch (Exception e) {
            log.error("从 ES 删除招募失败: {}", e.getMessage(), e);
        }
    }
}
