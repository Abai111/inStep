package com.aba1.photoweb.controller;

import com.aba1.entity.po.UserInfo;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.UserFocusService;
import com.aba1.service.UserInfoService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;

/**
 * 用户中心
 */
@RestController
@RequestMapping("/UserCenter")
public class UserCenterController extends ABaseController {

    @Resource
    private UserFocusService userFocusService;

    @Resource
    private UserInfoService userInfoService;

    /**
     * 加载用户信息
     */
    @RequestMapping("/getUserInfo")
    public ResponseVO getUserInfo(@NotEmpty Integer UserId) {
        return getSuccessResponseVO(null);
    }

    /**
     * 修改用户信息
     */
    @RequestMapping("/updateUserInfo")
    public ResponseVO updateUserInfo(@RequestBody UserInfo bean) {
        userInfoService.updateUserInfoByUserId(bean, getTokenUserInfoDto().getUserId());
        return getSuccessResponseVO(null);
    }


    /**
     * 关注
     */
    @RequestMapping("/focus")
    public ResponseVO focus(@NotEmpty String focusUserId) {
        userFocusService.focusUser(String.valueOf(getTokenUserInfoDto().getUserId()), focusUserId);
        return getSuccessResponseVO(null);
    }


    /**
     * 取消关注
     */
    @RequestMapping("/cancelFocus")
    public ResponseVO cancelFocus(@NotEmpty String focusUserId) {
        userFocusService.cancelFocus(String.valueOf(getTokenUserInfoDto().getUserId()), focusUserId);
        return getSuccessResponseVO(null);
    }


    /**
     * 加载关注列表
     */
    @RequestMapping("/loadFocusList")
    public ResponseVO loadFocusList() {
        return getSuccessResponseVO(null);
    }


    /**
     * 加载粉丝列表
     */
    @RequestMapping("/loadFansList")
    public ResponseVO loadFansList() {
        return getSuccessResponseVO(null);
    }


    /**
     * 加载收藏列表
     */
    @RequestMapping("/loadUserCollection")
    public ResponseVO loadUserCollection() {
        return getSuccessResponseVO(null);
    }
}
