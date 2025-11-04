package com.aba1.service;

import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.po.PostInfo;

public interface RuleService {
    /**
     * 获取帖子热度
     */
    double getPostHeat(PostInfo postInfo);

    /**
     * 获取评论热度
     */
    double getCommentHeat(CommentInfo commentInfo);
}
