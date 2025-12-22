package com.aba1.service;

import java.util.List;
import java.util.Map;

public interface SearchService {

    Map<String, Object> searchAll(String keyword, Integer pageNo, Integer pageSize, Integer currentUserId);

    Map<String, Object> searchPosts(String keyword, Integer pageNo, Integer pageSize);

    Map<String, Object> searchWanted(String keyword, Integer pageNo, Integer pageSize, Integer currentUserId);

    Map<String, Object> searchUsers(String keyword, Integer pageNo, Integer pageSize, Integer currentUserId);

    void saveSearchHistory(Integer userId, String keyword);

    List<String> getSearchHistory(Integer userId);

    List<String> getHotKeywords(Integer limit);
}
