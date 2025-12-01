package com.aba1.entity.constants;

public class Constants {

    public static final Integer LENGTH_30 = 30;

    public static final Long REDIS_KEY_EXPIRES_SECOND = 1000L;

    public static final Long REDIS_KEY_EXPIRES_MINUTE = REDIS_KEY_EXPIRES_SECOND * 60;

    public static final Long REDIS_KEY_EXPIRES_HOUR = REDIS_KEY_EXPIRES_MINUTE * 60;

    public static final Long REDIS_KEY_EXPIRES_DAY = REDIS_KEY_EXPIRES_HOUR * 12;

    public static final String TOKEN_ADMIN = "adminToken";

    public static final String REDIS_KEY_PREFIX = "photo:";

    public static final String REDIS_KEY_TOKEN_WEB = REDIS_KEY_PREFIX + "token:web:";

    public static final String REDIS_KEY_SMS_CODE = REDIS_KEY_PREFIX + "sms:code:";

    public static final String REDIS_KEY_IMG_CODE = REDIS_KEY_PREFIX + "img:code:";

    public static final String REDIS_KEY_TOKEN_ADMIN = REDIS_KEY_PREFIX + "token:admin:";

    public static final String FILE_FOLDER = "file/";

    public static final String FILE_IMAGE = "image/";

    public static final String FILE_IMAGE_POST = FILE_IMAGE + "post/";

    public static final String FILE_IMAGE_WANTED = FILE_IMAGE + "wanted/";

    public static final String FILE_IMAGE_AVATAR = FILE_IMAGE + "avatar/";

    public static final String FILE_IMAGE_CHAT = FILE_IMAGE + "chat/";

    public static final String FILE_IMAGE_PHOTO_INIT = FILE_IMAGE + "photo_init/";

    public static final String FILE_IMAGE_PHOTO_FINAL = FILE_IMAGE + "photo_final/";

    public static final String TOKEN_WEB = "token";
}
