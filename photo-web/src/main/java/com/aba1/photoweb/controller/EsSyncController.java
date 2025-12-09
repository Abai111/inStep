package com.aba1.photoweb.controller;

import com.aba1.component.EsDataSyncComponent;
import com.aba1.entity.vo.ResponseVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/esSync")
public class EsSyncController extends ABaseController {

    @Resource
    private EsDataSyncComponent esDataSyncComponent;

    @PostMapping("/syncAll")
    public ResponseVO syncAll() {
        try {
            new Thread(() -> esDataSyncComponent.syncAllData()).start();
            return getSuccessResponseVO("数据同步已开始，请查看日志");
        } catch (Exception e) {
            return getServerErrorResponseVO(null);
        }
    }

    @PostMapping("/syncPosts")
    public ResponseVO syncPosts() {
        try {
            new Thread(() -> esDataSyncComponent.syncAllPosts()).start();
            return getSuccessResponseVO("帖子同步已开始");
        } catch (Exception e) {
            return getServerErrorResponseVO(null);
        }
    }

    @PostMapping("/syncWanted")
    public ResponseVO syncWanted() {
        try {
            new Thread(() -> esDataSyncComponent.syncAllWanted()).start();
            return getSuccessResponseVO("招募同步已开始");
        } catch (Exception e) {
            return getServerErrorResponseVO(null);
        }
    }

    @PostMapping("/syncUsers")
    public ResponseVO syncUsers() {
        try {
            new Thread(() -> esDataSyncComponent.syncAllUsers()).start();
            return getSuccessResponseVO("用户同步已开始");
        } catch (Exception e) {
            return getServerErrorResponseVO(null);
        }
    }
}
