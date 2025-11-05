package com.aba1.entity.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Value("${admin.account}")
    private String adminAccount;

    @Value("${admin.password}")
    private String adminPassword;

    @Value("${project.folder}")
    private String projectFolder;

    @Value("${project.default-avatar}")
    private String defaultAvatar;

    @Value("${ws-server.port}")
    private Integer wsPort;

    public Integer getWsPort() {
        return wsPort;
    }

    public String getDefaultAvatar() {
        return defaultAvatar;
    }

    public String getAdminAccount() {
        return adminAccount;
    }

    public String getAdminPassword() {
        return adminPassword;
    }

    public String getProjectFolder() {
        return projectFolder;
    }
}
