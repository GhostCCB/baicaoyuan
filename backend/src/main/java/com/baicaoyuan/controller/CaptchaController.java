package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.wf.captcha.SpecCaptcha;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    private final RedisTemplate<String, String> redisTemplate;

    public CaptchaController(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @GetMapping
    public Map<String, Object> getCaptcha(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 设置响应头
        response.setContentType("image/gif");
        response.setHeader("Pragma", "No-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);

        // 生成验证码
        SpecCaptcha captcha = new SpecCaptcha(130, 48, 5);
        captcha.setFont(new java.awt.Font("Verdana", java.awt.Font.PLAIN, 32));
        captcha.setCharType(com.wf.captcha.Captcha.FIGURE);

        String captchaId = UUID.randomUUID().toString();
        String code = captcha.text().toLowerCase();

        // 存储到Redis，5分钟有效期
        redisTemplate.opsForValue().set("captcha:" + captchaId, code, 300,
                java.util.concurrent.TimeUnit.SECONDS);

        // 输出图片
        captcha.out(response.getOutputStream());

        Map<String, Object> result = new HashMap<>();
        result.put("captchaId", captchaId);
        return result;
    }

    @GetMapping("/validate/{captchaId}")
    public Result<Boolean> validate(@PathVariable String captchaId, @RequestParam String code) {
        String cached = redisTemplate.opsForValue().get("captcha:" + captchaId);
        if (cached != null && cached.equalsIgnoreCase(code)) {
            redisTemplate.delete("captcha:" + captchaId);
            return Result.success(true);
        }
        return Result.success(false);
    }
}
