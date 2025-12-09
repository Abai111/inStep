# Elasticsearch 索引检查脚本

Write-Host "正在检查 Elasticsearch 索引..." -ForegroundColor Green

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

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "1. 检查 IK 插件是否安装" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "$esUrl/_cat/plugins?v" -Method Get -Headers $headers -UseBasicParsing
    Write-Host $response.Content
    if ($response.Content -match "analysis-ik") {
        Write-Host "✓ IK 分词器已安装" -ForegroundColor Green
    } else {
        Write-Host "✗ IK 分词器未安装！请先安装 IK 插件" -ForegroundColor Red
    }
} catch {
    Write-Host "✗ 检查插件失败: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "2. 检查索引是否存在" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
$indices = @("photo_post", "photo_wanted", "photo_user")
foreach ($index in $indices) {
    try {
        $response = Invoke-WebRequest -Uri "$esUrl/$index" -Method Get -Headers $headers -UseBasicParsing
        Write-Host "✓ 索引 $index 存在" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 404) {
            Write-Host "○ 索引 $index 不存在" -ForegroundColor Yellow
        } else {
            Write-Host "✗ 检查索引 $index 失败: $($_.Exception.Message)" -ForegroundColor Red
        }
    }
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "3. 检查 photo_post 索引映射" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "$esUrl/photo_post/_mapping" -Method Get -Headers $headers -UseBasicParsing
    $mapping = $response.Content | ConvertFrom-Json
    
    # 检查 title 字段的分词器
    $titleMapping = $mapping.photo_post.mappings.properties.title
    if ($titleMapping.analyzer -eq "ik_max_word") {
        Write-Host "✓ title 字段已配置 IK 分词器 (analyzer: $($titleMapping.analyzer))" -ForegroundColor Green
    } else {
        Write-Host "✗ title 字段未配置 IK 分词器 (当前: $($titleMapping.type))" -ForegroundColor Red
        Write-Host "  需要删除索引并重建！" -ForegroundColor Yellow
    }
} catch {
    Write-Host "✗ 检查映射失败: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "4. 统计索引文档数量" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
foreach ($index in $indices) {
    try {
        $response = Invoke-WebRequest -Uri "$esUrl/$index/_count" -Method Get -Headers $headers -UseBasicParsing
        $count = ($response.Content | ConvertFrom-Json).count
        Write-Host "$index : $count 个文档" -ForegroundColor Cyan
    } catch {
        Write-Host "$index : 索引不存在或查询失败" -ForegroundColor Gray
    }
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "检查完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan

# 暂停以查看结果
Read-Host "`n按 Enter 键退出"
