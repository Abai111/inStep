package com.aba1.entity.query;

/**
 * 参数
 */
public class UserFocusQuery extends BaseParam {


    /**
     * 用户ID
     */
    private String userId;

    private String userIdFuzzy;

    /**
     * 被关注用户ID
     */
    private String focusUserId;

    private String focusUserIdFuzzy;

    /**
     *
     */
    private String focusTime;

    private String focusTimeStart;

    private String focusTimeEnd;

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserIdFuzzy() {
        return this.userIdFuzzy;
    }

    public void setUserIdFuzzy(String userIdFuzzy) {
        this.userIdFuzzy = userIdFuzzy;
    }

    public String getFocusUserId() {
        return this.focusUserId;
    }

    public void setFocusUserId(String focusUserId) {
        this.focusUserId = focusUserId;
    }

    public String getFocusUserIdFuzzy() {
        return this.focusUserIdFuzzy;
    }

    public void setFocusUserIdFuzzy(String focusUserIdFuzzy) {
        this.focusUserIdFuzzy = focusUserIdFuzzy;
    }

    public String getFocusTime() {
        return this.focusTime;
    }

    public void setFocusTime(String focusTime) {
        this.focusTime = focusTime;
    }

    public String getFocusTimeStart() {
        return this.focusTimeStart;
    }

    public void setFocusTimeStart(String focusTimeStart) {
        this.focusTimeStart = focusTimeStart;
    }

    public String getFocusTimeEnd() {
        return this.focusTimeEnd;
    }

    public void setFocusTimeEnd(String focusTimeEnd) {
        this.focusTimeEnd = focusTimeEnd;
    }

}
