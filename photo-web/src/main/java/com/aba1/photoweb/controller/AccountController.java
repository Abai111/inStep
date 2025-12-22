package com.aba1.photoweb.controller;

import com.aba1.component.RedisComponent;
import com.aba1.entity.constants.Constants;
import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.vo.RegisterLoginByCodeVO;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.UserInfoService;
import com.aba1.utils.CheckUtils;
import com.aba1.utils.SendSms;
import com.aba1.utils.StringTools;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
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
    public ResponseVO getCode(@NotEmpty String phone) throws Exception {
        CheckUtils.checkPhone(phone);
        redisComponent.saveMessageCode(
                phone,
                new SendSms().getMessageCode(phone)
                //todo 测试用
                //"123123"
        );
        return getSuccessResponseVO(null);
    }

    /**
     * 登录
     */
    @RequestMapping("/login")
    public ResponseVO login(HttpServletRequest request,
                            HttpServletResponse response,
                            @NotEmpty String phone,
                            @NotEmpty String password) {
        try {
            CheckUtils.checkPhone(phone);
            CheckUtils.checkPassword(password);
            String ip = getIpAddr();
            TokenUserInfoDto tokenUserInfoDto = userInfoService.login(phone, password, ip);
            saveToken2Cookie(response, tokenUserInfoDto.getToken());
            return getSuccessResponseVO(tokenUserInfoDto);
        } finally {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                String token = null;
                for (Cookie cookie : cookies) {
                    if (Constants.TOKEN_WEB.equals(cookie.getName())) {
                        token = cookie.getValue();
                    }
                }
                if (!StringTools.isEmpty(token)) {
                    redisComponent.clearUserTokenInfo(token);
                }
            }
        }
    }

    /**
     * 手机验证码登录注册
     */
    @RequestMapping("/registerLoginByCode")
    public ResponseVO registerLoginByCode(@NotEmpty String phone,
                                          @NotEmpty String checkCode) {
        CheckUtils.checkPhone(phone);
        userInfoService.verifyCode(phone, checkCode);
        String ip = getIpAddr();
        RegisterLoginByCodeVO registerLoginByCodeVO = userInfoService.registerLoginByCode(phone, ip);
        return getSuccessResponseVO(registerLoginByCodeVO);
    }

//    /**
//     * 验证码确认
//     */
//    @RequestMapping("/verifyCode")
//    public ResponseVO verifyCode(@NotEmpty String phone,
//                                 @NotEmpty String checkCode) {
//        CheckUtils.checkPhone(phone);
//        userInfoService.verifyCode(phone, checkCode);
//        return getSuccessResponseVO(null);
//    }

    /**
     * 自动登录
     */
    @RequestMapping("/autoLogin")
    public ResponseVO autoLogin(HttpServletResponse response) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto == null) {
            return getSuccessResponseVO(null);
        }
        //登录之后延长token有效期
        if (tokenUserInfoDto.getExpireAt() - System.currentTimeMillis() < Constants.REDIS_KEY_EXPIRES_DAY * 7) {
            redisComponent.saveTokenInfo(tokenUserInfoDto);
            saveToken2Cookie(response, tokenUserInfoDto.getToken());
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

//    /**
//     * 注册
//     */
//    @RequestMapping("/register")
//    public ResponseVO register(@NotEmpty String phone, @NotEmpty String password) {
//        CheckUtils.checkPhone(phone);
//        CheckUtils.checkPassword(password);
//        userInfoService.register(phone, password);
//        return getSuccessResponseVO(null);
//    }
}
