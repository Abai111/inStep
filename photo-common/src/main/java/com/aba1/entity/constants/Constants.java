package com.aba1.entity.constants;

public class Constants {


    public static final Long REDIS_KEY_EXPIRES_SECOND = 1000L;

    public static final Long REDIS_KEY_EXPIRES_MINUTE = REDIS_KEY_EXPIRES_SECOND * 60;

    public static final Long REDIS_KEY_EXPIRES_HOUR = REDIS_KEY_EXPIRES_MINUTE * 60;

    public static final Long REDIS_KEY_EXPIRES_DAY = REDIS_KEY_EXPIRES_HOUR * 12;

    public static final String REDIS_KEY_TOKEN_WEB = "token:web:";

    public static final String REDIS_KEY_SMS_CODE = "sms:code:";

}
