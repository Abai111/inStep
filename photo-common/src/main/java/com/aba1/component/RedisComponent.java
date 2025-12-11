package com.aba1.component;

import com.aba1.entity.constants.Constants;
import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.redis.RedisUtils;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.UUID;

@Component
public class RedisComponent {
    @Resource
    private RedisUtils redisUtils;

    /**
     * 保存短信验证码
     */
    public void saveMessageCode(String phone, String code) {
        redisUtils.setex(Constants.REDIS_KEY_SMS_CODE + phone, code, Constants.REDIS_KEY_EXPIRES_MINUTE * 5);
    }

    /**
     * 获取短信验证码
     */
    public String getMessageCode(String phone) {
        return (String) redisUtils.get(Constants.REDIS_KEY_SMS_CODE + phone);
    }

    /**
     * 清除短信验证码
     */
    public void cleanMessageCode(String phone) {
        redisUtils.delete(Constants.REDIS_KEY_SMS_CODE + phone);
    }

    /**
     * 保存用户token信息
     */
    public void saveTokenInfo(TokenUserInfoDto tokenUserInfoDto) {
        String token = tokenUserInfoDto.getToken();
        if (token == null) {
            token = UUID.randomUUID().toString();
        }
        tokenUserInfoDto.setExpireAt(System.currentTimeMillis() + Constants.REDIS_KEY_EXPIRES_DAY * 7);
        tokenUserInfoDto.setToken(token);
        redisUtils.setex(Constants.REDIS_KEY_TOKEN_WEB + token, tokenUserInfoDto, Constants.REDIS_KEY_EXPIRES_DAY * 7);
    }

    /**
     * 清除用户token信息
     */
    public void clearUserTokenInfo(String token) {
        redisUtils.delete(Constants.REDIS_KEY_TOKEN_WEB + token);
    }

    public String saveTokenInfo4Admin(String account) {
        String token = UUID.randomUUID().toString();
        redisUtils.setex(Constants.REDIS_KEY_TOKEN_ADMIN + token, account, Constants.REDIS_KEY_EXPIRES_DAY);
        return token;
    }

    public void cleanToken4Admin(String token) {
        redisUtils.delete(Constants.REDIS_KEY_TOKEN_ADMIN + token);
    }

    public void cleanAdminTokenInfo(String token) {
        if (!StringTools.isEmpty(token)) {
            redisUtils.delete(Constants.REDIS_KEY_TOKEN_ADMIN + token);
        }
    }

    public void updateTokenUserInfoDto(TokenUserInfoDto tokenUserInfoDto) {
        redisUtils.setex(Constants.REDIS_KEY_TOKEN_WEB + tokenUserInfoDto.getToken(), tokenUserInfoDto, Constants.REDIS_KEY_EXPIRES_DAY * 7);
    }

    public TokenUserInfoDto getTokenInfo(String token) {
        return (TokenUserInfoDto) redisUtils.get(Constants.REDIS_KEY_TOKEN_WEB + token);
    }

    public TokenUserInfoDto getTokenInfoByUserId(String userId) {
        return (TokenUserInfoDto) redisUtils.get(Constants.REDIS_KEY_TOKEN_WEB + userId);
    }

    public void saveList(String key, java.util.List<String> list, Integer expireSeconds) {
        redisUtils.delete(key);
        if (list != null && !list.isEmpty()) {
            for (String item : list) {
                redisUtils.lpush(key, item, null);
            }
            if (expireSeconds != null && expireSeconds > 0) {
                redisUtils.expire(key, expireSeconds * 1000L);
            }
        }
    }

    public java.util.List<String> getList(String key) {
        return redisUtils.lrange(key, 0, -1);
    }

    public java.util.Set<String> getZSetReverseRange(String key, Integer start, Integer end) {
        return redisUtils.zrevrange(key, start, end);
    }

    public void incrementZSetScore(String key, String member, Double score) {
        redisUtils.zincrby(key, member, score);
    }
}
