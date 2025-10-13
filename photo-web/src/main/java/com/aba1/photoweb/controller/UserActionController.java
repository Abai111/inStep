package com.aba1.photoweb.controller;

import com.aba1.entity.po.UserAction;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.UserActionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 用户行为 Controller
 */
@RestController("userActionController")
@RequestMapping("/userAction")
public class UserActionController extends ABaseController {

    @Resource
    private UserActionService userActionService;

    /**
     * 记录用户操作
     */
    @RequestMapping("/doAction")
    public ResponseVO doAction(@RequestParam Integer actionType,
                               @RequestParam String postId,
                               Integer commentId) {
        UserAction bean = new UserAction();
        bean.setActionType(actionType);
        bean.setPostId(postId);
        bean.setUserId(String.valueOf(getTokenUserInfoDto().getUserId()));
        bean.setCommentId(commentId);
        userActionService.saveAction(bean);
        return getSuccessResponseVO(null);
    }

}