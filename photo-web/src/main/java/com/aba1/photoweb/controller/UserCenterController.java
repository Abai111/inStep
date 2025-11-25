package com.aba1.photoweb.controller;

import com.aba1.component.RedisComponent;
import com.aba1.entity.config.AppConfig;
import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.po.UserInfo;
import com.aba1.entity.query.UserActionQuery;
import com.aba1.entity.query.UserFocusQuery;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.exception.BusinessException;
import com.aba1.service.PostInfoService;
import com.aba1.service.UserActionService;
import com.aba1.service.UserFocusService;
import com.aba1.service.UserInfoService;
import com.aba1.utils.StringTools;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户中心
 */
@RestController
@RequestMapping("/UserCenter")
public class UserCenterController extends ABaseController {

    @Resource
    private AppConfig appConfig;

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private UserFocusService userFocusService;

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private UserActionService userActionService;

    @Resource
    private PostInfoService postInfoService;

    /**
     * 加载用户信息
     */
    @RequestMapping("/getUserInfo")
    public ResponseVO getUserInfo(@RequestParam("userId") Integer userId) {
        UserInfo userInfo = userInfoService.getUserInfoByUserId(userId);
        if (userInfo == null) {
            return getBusinessErrorResponseVO(new BusinessException("用户不存在"), null);
        }
        // 清空密码等敏感信息
        userInfo.setPassword(null);

        // 关注数
        UserFocusQuery focusQuery = new UserFocusQuery();
        focusQuery.setUserId(String.valueOf(userId));
        Integer focusCount = userFocusService.findCountByParam(focusQuery);

        // 粉丝数
        UserFocusQuery fansQuery = new UserFocusQuery();
        fansQuery.setFocusUserId(String.valueOf(userId));
        Integer fansCount = userFocusService.findCountByParam(fansQuery);

        // 收藏数 (我收藏的)
        UserActionQuery collectionQuery = new UserActionQuery();
        collectionQuery.setUserId(String.valueOf(userId));
        collectionQuery.setActionType(3); // 3: Post Collect
        Integer collectionCount = userActionService.findCountByParam(collectionQuery);

        // 获赞数 (我收到的赞)
        UserActionQuery receivedLikesQuery = new UserActionQuery();
        receivedLikesQuery.setPostUserId(String.valueOf(userId));
        receivedLikesQuery.setActionType(2); // 2: Post Like
        Integer receivedLikesCount = userActionService.findCountByParam(receivedLikesQuery);

        // 获收藏数 (我收到的收藏)
        UserActionQuery receivedCollectionsQuery = new UserActionQuery();
        receivedCollectionsQuery.setPostUserId(String.valueOf(userId));
        receivedCollectionsQuery.setActionType(3); // 3: Post Collect
        Integer receivedCollectionsCount = userActionService.findCountByParam(receivedCollectionsQuery);

        Map<String, Object> result = new HashMap<>();
        result.put("userInfo", userInfo);
        result.put("focusCount", focusCount);
        result.put("fansCount", fansCount);
        result.put("collectionCount", collectionCount);
        result.put("receivedLikesCount", receivedLikesCount);
        result.put("receivedCollectionsCount", receivedCollectionsCount);

        return getSuccessResponseVO(result);
    }

    /**
     * 修改用户信息
     */
    @RequestMapping("/updateUserInfo")
    public ResponseVO updateUserInfo(@RequestBody UserInfo bean) throws IOException {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto == null) {
            return getBusinessErrorResponseVO(new BusinessException("未登录"), null);
        }
        userInfoService.updateUserInfoByUserId(bean, tokenUserInfoDto.getUserId());

        tokenUserInfoDto.setNickName(bean.getNickName());
        tokenUserInfoDto.setAvatar(bean.getAvatar());
        redisComponent.updateTokenUserInfoDto(tokenUserInfoDto);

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
     * 是否关注
     */
    @RequestMapping("/isFocus")
    public ResponseVO isFocus(@NotEmpty String focusUserId) {
        if (String.valueOf(getTokenUserInfoDto().getUserId()).equals(focusUserId)) {
            return getSuccessResponseVO(null);
        }
        Integer status = userFocusService.getFocusStatus(String.valueOf(getTokenUserInfoDto().getUserId()), focusUserId);
        return getSuccessResponseVO(status);
    }


    /**
     * 加载关注列表
     */
    @RequestMapping("/loadFocusList")
    public ResponseVO loadFocusList(String userId, String nickName, Integer pageNo, Integer pageSize) {
        String currentUserId = null;
        if (getTokenUserInfoDto() != null) {
            currentUserId = String.valueOf(getTokenUserInfoDto().getUserId());
        }
        if (StringTools.isEmpty(userId)) {
            if (currentUserId != null) {
                userId = currentUserId;
            } else {
                return getBusinessErrorResponseVO(new BusinessException("UserId不能为空"), null);
            }
        }
        return getSuccessResponseVO(userFocusService.loadFocusList(userId, nickName, pageNo, pageSize, currentUserId));
    }


    /**
     * 加载粉丝列表
     */
    @RequestMapping("/loadFansList")
    public ResponseVO loadFansList(String userId, String nickName, Integer pageNo, Integer pageSize) {
        String currentUserId = null;
        if (getTokenUserInfoDto() != null) {
            currentUserId = String.valueOf(getTokenUserInfoDto().getUserId());
        }
        if (StringTools.isEmpty(userId)) {
            if (currentUserId != null) {
                userId = currentUserId;
            } else {
                return getBusinessErrorResponseVO(new BusinessException("UserId不能为空"), null);
            }
        }
        return getSuccessResponseVO(userFocusService.loadFansList(userId, nickName, pageNo, pageSize, currentUserId));
    }


    /**
     * 加载收藏列表
     */
    @RequestMapping("/loadUserCollection")
    public ResponseVO loadUserCollection(String userId, Integer pageNo, Integer pageSize) {
        if (StringTools.isEmpty(userId)) {
            if (getTokenUserInfoDto() != null) {
                userId = String.valueOf(getTokenUserInfoDto().getUserId());
            } else {
                return getBusinessErrorResponseVO(new BusinessException("UserId不能为空"), null);
            }
        }
        return getSuccessResponseVO(postInfoService.findUserCollection(userId, pageNo, pageSize));
    }

}
