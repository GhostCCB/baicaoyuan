package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.service.AuthService;
import com.baicaoyuan.vo.CaptchaVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    @Resource
    private AuthService authService;

    @GetMapping
    public Result<CaptchaVO> getCaptcha() {
        return Result.success(authService.generateCaptcha());
    }
}
