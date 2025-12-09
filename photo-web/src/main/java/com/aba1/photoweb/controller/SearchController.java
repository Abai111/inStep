package com.aba1.photoweb.controller;

import com.aba1.component.EsSearchComponent;
import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.entity.vo.SearchResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 搜索Controller
 */
@RestController
@RequestMapping("/web/search")
@Slf4j
public class SearchController extends ABaseController {

    @Resource
    private EsSearchComponent esSearchComponent;

    /**
     * 综合搜索
     */
    @GetMapping("/searchAll")
    public ResponseVO searchAll(@RequestParam String keyword,
                                @RequestParam(defaultValue = "1") Integer pageNo,
                                @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return getSuccessResponseVO(new SearchResultVO());
            }
            
            SearchResultVO result = esSearchComponent.search(keyword.trim(), pageNo, pageSize);
            return getSuccessResponseVO(result);
        } catch (Exception e) {
            log.error("搜索失败", e);
            return getServerErrorResponseVO(null);
        }
    }

    /**
     * 搜索帖子
     */
    @GetMapping("/searchPosts")
    public ResponseVO searchPosts(@RequestParam String keyword,
                                  @RequestParam(defaultValue = "1") Integer pageNo,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return getSuccessResponseVO(new ArrayList<>());
            }
            
            List<?> posts = esSearchComponent.searchPosts(keyword.trim(), pageNo, pageSize);
            return getSuccessResponseVO(posts);
        } catch (Exception e) {
            log.error("搜索帖子失败", e);
            return getServerErrorResponseVO(null);
        }
    }

    /**
     * 搜索招募信息
     */
    @GetMapping("/searchWanteds")
    public ResponseVO searchWanteds(@RequestParam String keyword,
                                    @RequestParam(defaultValue = "1") Integer pageNo,
                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return getSuccessResponseVO(new ArrayList<>());
            }
            
            List<?> wanteds = esSearchComponent.searchWanteds(keyword.trim(), pageNo, pageSize);
            return getSuccessResponseVO(wanteds);
        } catch (Exception e) {
            log.error("搜索招募信息失败", e);
            return getServerErrorResponseVO(null);
        }
    }

    /**
     * 搜索用户
     */
    @GetMapping("/searchUsers")
    public ResponseVO searchUsers(@RequestParam String keyword,
                                  @RequestParam(defaultValue = "1") Integer pageNo,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return getSuccessResponseVO(new ArrayList<>());
            }
            
            List<?> users = esSearchComponent.searchUsers(keyword.trim(), pageNo, pageSize);
            return getSuccessResponseVO(users);
        } catch (Exception e) {
            log.error("搜索用户失败", e);
            return getServerErrorResponseVO(null);
        }
    }

    /**
     * 获取热搜词
     */
    @GetMapping("/getHotKeywords")
    public ResponseVO getHotKeywords(@RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<String> hotKeywords = esSearchComponent.getHotKeywords(limit);
            return getSuccessResponseVO(hotKeywords);
        } catch (Exception e) {
            log.error("获取热搜词失败", e);
            return getServerErrorResponseVO(null);
        }
    }

    /**
     * 获取搜索历史
     */
    @GetMapping("/getSearchHistory")
    public ResponseVO getSearchHistory() {
        try {
            TokenUserInfoDto userInfo = getTokenUserInfoDto();
            if (userInfo == null) {
                return getSuccessResponseVO(new ArrayList<>());
            }
            
            // TODO: 从Redis或数据库获取用户搜索历史
            List<String> history = new ArrayList<>();
            return getSuccessResponseVO(history);
        } catch (Exception e) {
            log.error("获取搜索历史失败", e);
            return getServerErrorResponseVO(null);
        }
    }

    /**
     * 保存搜索历史
     */
    @GetMapping("/saveSearchHistory")
    public ResponseVO saveSearchHistory(@RequestParam String keyword) {
        try {
            TokenUserInfoDto userInfo = getTokenUserInfoDto();
            if (userInfo == null || keyword == null || keyword.trim().isEmpty()) {
                return getSuccessResponseVO(null);
            }
            
            // TODO: 保存搜索历史到Redis或数据库
            return getSuccessResponseVO(null);
        } catch (Exception e) {
            log.error("保存搜索历史失败", e);
            return getServerErrorResponseVO(null);
        }
    }
}
