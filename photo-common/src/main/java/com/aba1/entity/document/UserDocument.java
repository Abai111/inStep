package com.aba1.entity.document;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserDocument implements Serializable {

    private Integer userId;
    private String nickName;
    private String avatar;
    private Integer sex;
    private String personIntroduction;
    private Integer identify;

    // 关注状态字段（搜索时动态填充）
    private Boolean haveFocus;  // 当前用户是否关注了该用户
    private Boolean isFan;      // 该用户是否是当前用户的粉丝
}
