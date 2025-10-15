package com.aba1.entity.vo;

import com.aba1.entity.dto.TokenUserInfoDto;
import lombok.Data;

@Data
public class RegisterLoginByCodeVO {
    private TokenUserInfoDto tokenUserInfoDto;
    private Boolean firstLoginFlag;
}
