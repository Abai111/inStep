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
}
