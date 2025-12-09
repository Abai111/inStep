# Elasticsearch 索引删除脚本

Write-Host "开始删除 Elasticsearch 索引..." -ForegroundColor Green

# 设置认证
$username = "elastic"
$password = "elastic"
$base64AuthInfo = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("${username}:${password}"))
$headers = @{
    Authorization = "Basic $base64AuthInfo"
}

# ES 地址
$esUrl = "https://localhost:9200"

# 忽略 SSL 证书验证（仅开发环境）
if (-not ([System.Management.Automation.PSTypeName]'ServerCertificateValidationCallback').Type) {
    $certCallback = @"
    using System;
    using System.Net;
    using System.Net.Security;
    using System.Security.Cryptography.X509Certificates;
    public class ServerCertificateValidationCallback {
        public static void Ignore() {
            if(ServicePointManager.ServerCertificateValidationCallback == null) {
                ServicePointManager.ServerCertificateValidationCallback += 
                    delegate(
                        Object obj, 
                        X509Certificate certificate, 
                        X509Chain chain, 
                        SslPolicyErrors errors
                    ) {
                        return true;
                    };
            }
        }
    }
"@
    Add-Type $certCallback
}
[ServerCertificateValidationCallback]::Ignore()

# 删除索引
$indices = @("photo_post", "photo_wanted", "photo_user")

foreach ($index in $indices) {
    try {
        Write-Host "正在删除索引: $index" -ForegroundColor Yellow
        $response = Invoke-WebRequest -Uri "$esUrl/$index" -Method Delete -Headers $headers -UseBasicParsing
        Write-Host "✓ 索引 $index 删除成功" -ForegroundColor Green
    }
    catch {
        if ($_.Exception.Response.StatusCode -eq 404) {
            Write-Host "○ 索引 $index 不存在，跳过" -ForegroundColor Gray
        }
        else {
            Write-Host "✗ 删除索引 $index 失败: $($_.Exception.Message)" -ForegroundColor Red
        }
    }
}

Write-Host "`n索引删除完成！" -ForegroundColor Green
Write-Host "请重启 Spring Boot 应用以重建索引。" -ForegroundColor Cyan

# 暂停以查看结果
Read-Host "`n按 Enter 键退出"
