package com.aba1.photoweb.controller;

import com.aba1.controller.ABaseController;
import com.aba1.service.CommentInfoService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/comment")
public class CommentController extends ABaseController {

    @Resource
    private CommentInfoService commentInfoService;

}
