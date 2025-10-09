package com.aba1.photoweb.controller;

import cn.hutool.core.date.DateTime;
import com.aba1.controller.ABaseController;
import com.aba1.entity.po.UserAction;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.UserActionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;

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
                               @RequestParam String postUserId,
                               @RequestParam String userId,
                               Integer commentId) {
        UserAction bean = new UserAction();
        bean.setActionType(actionType);
        bean.setPostId(postId);
        bean.setPostUserId(postUserId);
        bean.setUserId(userId);
        bean.setCommentId(commentId);
        bean.setActionTime(new DateTime(new Date()));
        userActionService.add(bean);
        return getSuccessResponseVO(null);
    }

}