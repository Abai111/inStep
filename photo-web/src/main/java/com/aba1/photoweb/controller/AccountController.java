package com.aba1.photoweb.controller;

import com.aba1.component.RedisComponent;
import com.aba1.entity.constants.Constants;
import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.UserInfoService;
import com.aba1.utils.CheckUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;

@RestController("accountController")
@RequestMapping("/account")
@Validated
public class AccountController extends ABaseController {

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private RedisComponent redisComponent;

    /**
     * 获取手机验证码
     */
    @RequestMapping("/getCode")
    public ResponseVO getCode(@NotEmpty String phone) {
        CheckUtils.checkPhone(phone);
        redisComponent.saveMessageCode(
                phone,
                //SendSms.getMessageCode(phone)
                //todo 测试用
                "123123"
        );
        return getSuccessResponseVO(null);
    }

    /**
     * 登录
     */
    @RequestMapping("/login")
    public ResponseVO login(@NotEmpty String phone,
                            @NotEmpty String password) {
        CheckUtils.checkPhone(phone);
        CheckUtils.checkPassword(password);
        String ip = getIpAddr();
        TokenUserInfoDto tokenUserInfoDto = userInfoService.login(phone, password, ip);
        return getSuccessResponseVO(tokenUserInfoDto);
    }

    /**
     * 自动登录
     */
    @RequestMapping("/autoLogin")
    public ResponseVO autoLogin() {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto == null) {
            return getSuccessResponseVO(null);
        }
        //登录之后延长token有效期
        if (tokenUserInfoDto.getExpireAt() - System.currentTimeMillis() < Constants.REDIS_KEY_EXPIRES_DAY * 7) {
            redisComponent.saveTokenInfo(tokenUserInfoDto);
        }
        return getSuccessResponseVO(tokenUserInfoDto);
    }

    /**
     * 退出登录
     */
    @RequestMapping("/logout")
    public ResponseVO logout(String token) {
        redisComponent.clearUserTokenInfo(token);
        return getSuccessResponseVO(null);
    }

    /**
     * 注册
     */
    @RequestMapping("/register")
    public ResponseVO register(@NotEmpty String phone, @NotEmpty String password, String checkCode) {
        CheckUtils.checkPhone(phone);
        CheckUtils.checkPassword(password);
        userInfoService.register(phone, password, checkCode);
        return getSuccessResponseVO(null);
    }
}
