package com.aba1.photoweb.controller;

import com.aba1.component.RedisComponent;
import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.UserInfoService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;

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
    public ResponseVO getCode(@NotEmpty @Pattern(regexp = "^1[3-9]\\d{9}$") String phone) {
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
    public ResponseVO login(@NotEmpty @Pattern(regexp = "^1[3-9]\\d{9}$") String phone, @NotEmpty @Pattern(regexp = "^[A-Za-z0-9]{6,18}$") String password) {
        String ip = getIpAddr();
        TokenUserInfoDto tokenUserInfoDto = userInfoService.login(phone, password, ip);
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
    public ResponseVO register(@NotEmpty @Pattern(regexp = "^1[3-9]\\d{9}$") String phone, @NotEmpty @Pattern(regexp = "^[A-Za-z0-9]{6,18}$") String password, String checkCode) {
        userInfoService.register(phone, password, checkCode);
        return getSuccessResponseVO(null);
    }
}
