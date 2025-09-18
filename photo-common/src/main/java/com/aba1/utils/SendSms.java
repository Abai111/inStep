package com.aba1.utils;


import cn.hutool.http.HttpUtil;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class SendSms {

    private static String appId = "C92204405";

    private static String appSecret = "fec23e75944bfd381d90303547641b81";

    private static String Url = "http://106.ihuyi.com/webservice/sms.php?method=Submit";

    public static String getMessageCode(String phone) {

        String mobile_code = String.valueOf((int) ((Math.random() * 9 + 1) * 100000));

        Map<String, Object> params = new HashMap<>();
        params.put("account", appId);
        params.put("password", appSecret);
        params.put("mobile", phone);
        params.put("content", "您的验证码是：" + mobile_code + "。请不要把验证码泄露给其他人。");

        String result = HttpUtil.get(Url, params);
        System.out.println(result);
        return mobile_code;
    }

}
