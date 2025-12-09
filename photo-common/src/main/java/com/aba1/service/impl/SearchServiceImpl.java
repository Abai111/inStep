package com.aba1.service.impl;

import com.aba1.component.EsSearchComponent;
import com.aba1.component.RedisComponent;
import com.aba1.entity.document.PostDocument;
import com.aba1.entity.document.UserDocument;
import com.aba1.entity.document.WantedDocument;
import com.aba1.service.SearchService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service("searchService")
public class SearchServiceImpl implements SearchService {

    @Resource
    private EsSearchComponent esSearchComponent;

    @Resource
    private RedisComponent redisComponent;

    private static final String SEARCH_HISTORY_KEY = "search:history:";
    private static final String HOT_KEYWORDS_KEY = "search:hot:keywords";
    private static final Integer MAX_HISTORY_SIZE = 10;

    @Override
    public Map<String, Object> searchAll(String keyword, Integer pageNo, Integer pageSize) {
        incrementHotKeyword(keyword);
        return esSearchComponent.searchAll(keyword, pageNo, pageSize);
    }

    @Override
    public Map<String, Object> searchPosts(String keyword, Integer pageNo, Integer pageSize) {
        incrementHotKeyword(keyword);
        Map<String, Object> result = new HashMap<>();
        List<PostDocument> posts = esSearchComponent.searchPosts(keyword, pageNo, pageSize);
        result.put("list", posts);
        result.put("total", posts.size());
        return result;
    }

    @Override
    public Map<String, Object> searchWanted(String keyword, Integer pageNo, Integer pageSize) {
        incrementHotKeyword(keyword);
        Map<String, Object> result = new HashMap<>();
        List<WantedDocument> wanted = esSearchComponent.searchWanted(keyword, pageNo, pageSize);
        result.put("list", wanted);
        result.put("total", wanted.size());
        return result;
    }

    @Override
    public Map<String, Object> searchUsers(String keyword, Integer pageNo, Integer pageSize) {
        incrementHotKeyword(keyword);
        Map<String, Object> result = new HashMap<>();
        List<UserDocument> users = esSearchComponent.searchUsers(keyword, pageNo, pageSize);
        result.put("list", users);
        result.put("total", users.size());
        return result;
    }

    @Override
    public void saveSearchHistory(Integer userId, String keyword) {
        if (userId == null || keyword == null || keyword.trim().isEmpty()) {
            return;
        }
        String key = SEARCH_HISTORY_KEY + userId;
        List<String> history = getSearchHistory(userId);
        
        history.remove(keyword);
        history.add(0, keyword);
        
        if (history.size() > MAX_HISTORY_SIZE) {
            history = history.subList(0, MAX_HISTORY_SIZE);
        }
        
        redisComponent.saveList(key, history, 30 * 24 * 60 * 60);
    }

    @Override
    public List<String> getSearchHistory(Integer userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        String key = SEARCH_HISTORY_KEY + userId;
        List<String> history = redisComponent.getList(key);
        return history != null ? history : new ArrayList<>();
    }

    @Override
    public List<String> getHotKeywords(Integer limit) {
        Set<String> keywords = redisComponent.getZSetReverseRange(HOT_KEYWORDS_KEY, 0, limit - 1);
        return keywords != null ? new ArrayList<>(keywords) : new ArrayList<>();
    }

    private void incrementHotKeyword(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            redisComponent.incrementZSetScore(HOT_KEYWORDS_KEY, keyword, 1.0);
        }
    }
}
