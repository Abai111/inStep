package com.aba1.utils;

import com.aba1.exception.BusinessException;

public class CheckUtils {
    /**
     * 检查手机号格式
     */
    public static void checkPhone(String phone) {
        String regexp = "^1[3-9]\\d{9}$";
        if (!phone.matches(regexp)) {
            throw new BusinessException("手机号格式错误");
        }
    }

    /**
     * 检查密码格式,密码必须包含字母、数字,长度在6-18之间
     */
    public static void checkPassword(String password) {
        String regexp = "^[A-Za-z0-9]{6,18}$";
        if (!password.matches(regexp)) {
            throw new BusinessException("密码格式错误");
        }
    }
}
