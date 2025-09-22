package com.aba1.photoweb.controller;

import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.po.WantedInfo;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.WantedInfoService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 帖子表 Controller
 */
@RestController("wantedController")
@RequestMapping("/wanted")
public class WantedController extends ABaseController {

    @Resource
    private WantedInfoService wantedService;

    /**
     * 新增招募
     */
    @RequestMapping("/add")
    public ResponseVO add(WantedInfo wanted) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        wanted.setUserId(tokenUserInfoDto.getUserId());

        return getSuccessResponseVO(wantedService.add(wanted));
    }
}
