package com.aba1.photoweb.controller;

import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.SearchService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/search")
public class SearchController extends ABaseController {

    @Resource
    private SearchService searchService;

    @PostMapping("/all")
    public ResponseVO searchAll(@RequestParam String keyword,
                                @RequestParam(defaultValue = "1") Integer pageNo,
                                @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            TokenUserInfoDto tokenUserInfo = getTokenUserInfoDto();
            Integer currentUserId = null;
            if (tokenUserInfo != null) {
                searchService.saveSearchHistory(tokenUserInfo.getUserId(), keyword);
                currentUserId = tokenUserInfo.getUserId();
            }
            Map<String, Object> result = searchService.searchAll(keyword, pageNo, pageSize, currentUserId);
            return getSuccessResponseVO(result);
        } catch (Exception e) {
            return getServerErrorResponseVO(null);
        }
    }

    @PostMapping("/posts")
    public ResponseVO searchPosts(@RequestParam String keyword,
                                  @RequestParam(defaultValue = "1") Integer pageNo,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            TokenUserInfoDto tokenUserInfo = getTokenUserInfoDto();
            if (tokenUserInfo != null) {
                searchService.saveSearchHistory(tokenUserInfo.getUserId(), keyword);
            }
            Map<String, Object> result = searchService.searchPosts(keyword, pageNo, pageSize);
            return getSuccessResponseVO(result);
        } catch (Exception e) {
            return getServerErrorResponseVO(null);
        }
    }

    @PostMapping("/wanted")
    public ResponseVO searchWanted(@RequestParam String keyword,
                                   @RequestParam(defaultValue = "1") Integer pageNo,
                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            TokenUserInfoDto tokenUserInfo = getTokenUserInfoDto();
            Integer currentUserId = null;
            if (tokenUserInfo != null) {
                searchService.saveSearchHistory(tokenUserInfo.getUserId(), keyword);
                currentUserId = tokenUserInfo.getUserId();
            }
            Map<String, Object> result = searchService.searchWanted(keyword, pageNo, pageSize, currentUserId);
            return getSuccessResponseVO(result);
        } catch (Exception e) {
            return getServerErrorResponseVO(null);
        }
    }

    @PostMapping("/users")
    public ResponseVO searchUsers(@RequestParam String keyword,
                                  @RequestParam(defaultValue = "1") Integer pageNo,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            TokenUserInfoDto tokenUserInfo = getTokenUserInfoDto();
            Integer currentUserId = null;
            if (tokenUserInfo != null) {
                searchService.saveSearchHistory(tokenUserInfo.getUserId(), keyword);
                currentUserId = tokenUserInfo.getUserId();
            }
            Map<String, Object> result = searchService.searchUsers(keyword, pageNo, pageSize, currentUserId);
            return getSuccessResponseVO(result);
        } catch (Exception e) {
            return getServerErrorResponseVO(null);
        }
    }

    @GetMapping("/history")
    public ResponseVO getSearchHistory() {
        try {
            TokenUserInfoDto tokenUserInfo = getTokenUserInfoDto();
            if (tokenUserInfo == null) {
                return getSuccessResponseVO(new java.util.ArrayList<>());
            }
            List<String> history = searchService.getSearchHistory(tokenUserInfo.getUserId());
            return getSuccessResponseVO(history);
        } catch (Exception e) {
            return getServerErrorResponseVO(null);
        }
    }

    @GetMapping("/hotKeywords")
    public ResponseVO getHotKeywords(@RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<String> hotKeywords = searchService.getHotKeywords(limit);
            return getSuccessResponseVO(hotKeywords);
        } catch (Exception e) {
            return getServerErrorResponseVO(null);
        }
    }
}
