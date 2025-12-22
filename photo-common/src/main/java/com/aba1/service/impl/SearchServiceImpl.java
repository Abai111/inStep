package com.aba1.service.impl;

import com.aba1.component.EsSearchComponent;
import com.aba1.component.RedisComponent;
import com.aba1.entity.document.PostDocument;
import com.aba1.entity.document.UserDocument;
import com.aba1.entity.document.WantedDocument;
import com.aba1.entity.po.UserFocus;
import com.aba1.entity.query.UserFocusQuery;
import com.aba1.mappers.UserFocusMapper;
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

    @Resource
    private UserFocusMapper<UserFocus, UserFocusQuery> userFocusMapper;

    private static final String SEARCH_HISTORY_KEY = "search:history:";
    private static final String HOT_KEYWORDS_KEY = "search:hot:keywords";
    private static final Integer MAX_HISTORY_SIZE = 10;

    @Override
    public Map<String, Object> searchAll(String keyword, Integer pageNo, Integer pageSize, Integer currentUserId) {
        incrementHotKeyword(keyword);
        Map<String, Object> result = esSearchComponent.searchAll(keyword, pageNo, pageSize);

        // 填充用户列表的关注状态
        if (currentUserId != null && result.containsKey("users")) {
            @SuppressWarnings("unchecked")
            List<UserDocument> users = (List<UserDocument>) result.get("users");
            if (users != null && !users.isEmpty()) {
                fillFollowStatus(users, currentUserId);
            }
        }

        return result;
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
    public Map<String, Object> searchWanted(String keyword, Integer pageNo, Integer pageSize, Integer currentUserId) {
        incrementHotKeyword(keyword);
        Map<String, Object> result = new HashMap<>();
        List<WantedDocument> wanted = esSearchComponent.searchWanted(keyword, pageNo, pageSize);

        // 排除当前用户的招募
        if (currentUserId != null) {
            wanted = wanted.stream()
                    .filter(w -> !currentUserId.equals(w.getUserId()))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        result.put("list", wanted);
        result.put("total", wanted.size());
        return result;
    }

    @Override
    public Map<String, Object> searchUsers(String keyword, Integer pageNo, Integer pageSize, Integer currentUserId) {
        incrementHotKeyword(keyword);
        Map<String, Object> result = new HashMap<>();
        List<UserDocument> users = esSearchComponent.searchUsers(keyword, pageNo, pageSize);

        // 填充关注状态
        if (currentUserId != null && !users.isEmpty()) {
            fillFollowStatus(users, currentUserId);
        }
        
        result.put("list", users);
        result.put("total", users.size());
        return result;
    }

    /**
     * 填充用户列表的关注状态
     */
    private void fillFollowStatus(List<UserDocument> users, Integer currentUserId) {
        if (users == null || users.isEmpty()) return;

        // 查询当前用户关注的所有用户ID
        UserFocusQuery focusQuery = new UserFocusQuery();
        focusQuery.setUserId(String.valueOf(currentUserId));
        List<UserFocus> focusList = userFocusMapper.selectList(focusQuery);
        Set<Integer> focusUserIds = focusList.stream()
                .map(uf -> Integer.valueOf(uf.getFocusUserId()))
                .collect(Collectors.toSet());

        // 查询关注当前用户的所有粉丝ID
        UserFocusQuery fansQuery = new UserFocusQuery();
        fansQuery.setFocusUserId(String.valueOf(currentUserId));
        List<UserFocus> fansList = userFocusMapper.selectList(fansQuery);
        Set<Integer> fanUserIds = fansList.stream()
                .map(uf -> Integer.valueOf(uf.getUserId()))
                .collect(Collectors.toSet());

        // 为每个用户设置关注状态
        for (UserDocument user : users) {
            user.setHaveFocus(focusUserIds.contains(user.getUserId()));
            user.setIsFan(fanUserIds.contains(user.getUserId()));
        }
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
