package com.aba1.utils;


import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.tea.TeaException;
import org.springframework.stereotype.Component;


@Component
public class SendSms {

    private static String accessKeyId = "LTAI5t6XcUKMqcMz536zq7Hs";
    private static String accessKeySecret = "1xk3uky8fzYwoKSTEkV7KVNWhPZvSt";

    public Client createClient() throws Exception {
        // 工程代码建议使用更安全的无 AK 方式，凭据配置方式请参见：https://help.aliyun.com/document_detail/378657.html。
        com.aliyun.credentials.Client credential = new com.aliyun.credentials.Client();
        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret)
                .setCredential(credential);
        // Endpoint 请参考 https://api.aliyun.com/product/Dypnsapi
        config.endpoint = "dypnsapi.aliyuncs.com";
        return new Client(config);
    }

    public String getMessageCode(String phone) throws Exception {

        Client client = createClient();
        SendSmsVerifyCodeRequest sendSmsVerifyCodeRequest = new SendSmsVerifyCodeRequest()
                .setSignName("速通互联验证码")
                .setPhoneNumber(phone)
                .setTemplateCode("100001")
                .setTemplateParam("{\"code\":\"##code##\",\"min\":\"5\"}")
                .setCodeType(1L)
                .setDuplicatePolicy(1L)
                .setCodeLength(6L)
                .setInterval(1L)
                .setReturnVerifyCode(true);
        com.aliyun.teautil.models.RuntimeOptions runtime = new com.aliyun.teautil.models.RuntimeOptions();
        SendSmsVerifyCodeResponse sendSmsVerifyCodeResponse = new SendSmsVerifyCodeResponse();
        try {
            // 复制代码运行请自行打印 API 的返回值
            sendSmsVerifyCodeResponse = client.sendSmsVerifyCodeWithOptions(sendSmsVerifyCodeRequest, runtime);


        } catch (TeaException error) {
            // 此处仅做打印展示，请谨慎对待异常处理，在工程项目中切勿直接忽略异常。
            // 错误 message
            System.out.println(error.getMessage());
            // 诊断地址
            System.out.println(error.getData().get("Recommend"));
            com.aliyun.teautil.Common.assertAsString(error.message);
        } catch (Exception _error) {
            TeaException error = new TeaException(_error.getMessage(), _error);
            // 此处仅做打印展示，请谨慎对待异常处理，在工程项目中切勿直接忽略异常。
            // 错误 message
            System.out.println(error.getMessage());
            // 诊断地址
            System.out.println(error.getData().get("Recommend"));
            com.aliyun.teautil.Common.assertAsString(error.message);
        }
        return sendSmsVerifyCodeResponse.getBody().getModel().getVerifyCode();
    }
}
