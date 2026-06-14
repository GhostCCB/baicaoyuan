package com.baicaoyuan.controller;

import com.baicaoyuan.common.Result;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Profile;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
@Profile("dev")
@PreAuthorize("hasAuthority('admin')")
public class TestController {

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private UserMapper userMapper;

    /**
     * 生成密码哈希（调试用）
     */
    @GetMapping("/hash")
    public Result<String> generateHash(@RequestParam String password) {
        String hash = passwordEncoder.encode(password);
        return Result.success(hash);
    }

    /**
     * 初始化测试账号（直接使用明文密码）
     */
    @PostMapping("/init-account")
    public Result<String> initTestAccount(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String realName,
            @RequestParam String role) {

        // 检查是否已存在
        User existing = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setRole(role);
        user.setStatus(1);

        if (existing != null) {
            user.setId(existing.getId());
            userMapper.updateById(user);
            return Result.success("账号已更新: " + username + " -> " + password);
        } else {
            userMapper.insert(user);
            return Result.success("账号创建成功: " + username + " -> " + password);
        }
    }
}
