package com.aba1.entity.vo;

import com.aba1.entity.po.UserAction;

import java.util.List;

public class PostInfoResultVO {
    private PostInfoVO postInfoVO;

    private List<UserAction> userActionList;

    public PostInfoVO getPostInfoVO() {
        return postInfoVO;
    }

    public void setPostInfoVO(PostInfoVO postInfoVO) {
        this.postInfoVO = postInfoVO;
    }

    public List<UserAction> getUserActionList() {
        return userActionList;
    }

    public void setUserActionList(List<UserAction> userActionList) {
        this.userActionList = userActionList;
    }


}
