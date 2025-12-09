package com.aba1.component;

import com.aba1.entity.document.PostDocument;
import com.aba1.entity.document.UserDocument;
import com.aba1.entity.document.WantedDocument;
import com.aba1.entity.po.PostInfo;
import com.aba1.entity.po.UserInfo;
import com.aba1.entity.po.WantedInfo;
import com.aba1.entity.query.PostInfoQuery;
import com.aba1.entity.query.UserInfoQuery;
import com.aba1.entity.query.WantedInfoQuery;
import com.aba1.mappers.PostInfoMapper;
import com.aba1.mappers.UserInfoMapper;
import com.aba1.mappers.WantedInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component("esDataSyncComponent")
@Slf4j
public class EsDataSyncComponent {

    @Resource
    private PostInfoMapper postInfoMapper;

    @Resource
    private WantedInfoMapper wantedInfoMapper;

    @Resource
    private UserInfoMapper userInfoMapper;

    @Resource
    private EsSearchComponent esSearchComponent;

    public void syncAllPosts() {
        try {
            log.info("开始同步帖子数据到 Elasticsearch...");
            PostInfoQuery query = new PostInfoQuery();
            query.setOrderBy("post_id asc");
            
            Integer count = postInfoMapper.selectCount(query);
            log.info("共有 {} 条帖子需要同步", count);
            
            int pageSize = 100;
            int totalPages = (count + pageSize - 1) / pageSize;
            
            for (int page = 0; page < totalPages; page++) {
                query.setPageNo(page);
                query.setPageSize(pageSize);
                List<PostInfo> posts = postInfoMapper.selectList(query);
                
                for (PostInfo post : posts) {
                    PostDocument doc = new PostDocument();
                    BeanUtils.copyProperties(post, doc);
                    esSearchComponent.indexPost(doc);
                }
                
                log.info("已同步 {}/{} 页帖子", page + 1, totalPages);
            }
            
            log.info("帖子数据同步完成！");
        } catch (Exception e) {
            log.error("同步帖子数据失败: {}", e.getMessage(), e);
        }
    }

    public void syncAllWanted() {
        try {
            log.info("开始同步招募数据到 Elasticsearch...");
            WantedInfoQuery query = new WantedInfoQuery();
            query.setOrderBy("wanted_id asc");
            
            Integer count = wantedInfoMapper.selectCount(query);
            log.info("共有 {} 条招募需要同步", count);
            
            int pageSize = 100;
            int totalPages = (count + pageSize - 1) / pageSize;
            
            for (int page = 0; page < totalPages; page++) {
                query.setPageNo(page);
                query.setPageSize(pageSize);
                List<WantedInfo> wantedList = wantedInfoMapper.selectList(query);
                
                for (WantedInfo wanted : wantedList) {
                    WantedDocument doc = new WantedDocument();
                    BeanUtils.copyProperties(wanted, doc);
                    esSearchComponent.indexWanted(doc);
                }
                
                log.info("已同步 {}/{} 页招募", page + 1, totalPages);
            }
            
            log.info("招募数据同步完成！");
        } catch (Exception e) {
            log.error("同步招募数据失败: {}", e.getMessage(), e);
        }
    }

    public void syncAllUsers() {
        try {
            log.info("开始同步用户数据到 Elasticsearch...");
            UserInfoQuery query = new UserInfoQuery();
            query.setOrderBy("user_id asc");
            
            Integer count = userInfoMapper.selectCount(query);
            log.info("共有 {} 个用户需要同步", count);
            
            int pageSize = 100;
            int totalPages = (count + pageSize - 1) / pageSize;
            
            for (int page = 0; page < totalPages; page++) {
                query.setPageNo(page);
                query.setPageSize(pageSize);
                List<UserInfo> users = userInfoMapper.selectList(query);
                
                for (UserInfo user : users) {
                    UserDocument doc = new UserDocument();
                    BeanUtils.copyProperties(user, doc);
                    esSearchComponent.indexUser(doc);
                }
                
                log.info("已同步 {}/{} 页用户", page + 1, totalPages);
            }
            
            log.info("用户数据同步完成！");
        } catch (Exception e) {
            log.error("同步用户数据失败: {}", e.getMessage(), e);
        }
    }

    public void syncAllData() {
        log.info("========== 开始全量数据同步 ==========");
        syncAllPosts();
        syncAllWanted();
        syncAllUsers();
        log.info("========== 全量数据同步完成 ==========");
    }
}
