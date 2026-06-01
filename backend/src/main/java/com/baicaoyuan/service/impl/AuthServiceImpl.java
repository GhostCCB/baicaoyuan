package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.LoginDTO;
import com.baicaoyuan.dto.PasswordDTO;
import com.baicaoyuan.dto.RegisterDTO;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CustomUserDetailsService;
import com.baicaoyuan.security.JwtUtil;
import com.baicaoyuan.service.AuthService;
import com.baicaoyuan.vo.LoginVO;
import com.baicaoyuan.vo.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class AuthServiceImpl implements AuthService {

    @Resource
    private AuthenticationManager authenticationManager;

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private UserMapper userMapper;

    @Resource
    private CustomUserDetailsService userDetailsService;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public LoginVO login(LoginDTO dto) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
            );
        } catch (Exception e) {
            throw new CustomerException("用户名或密码错误");
        }

        User user = userDetailsService.getUserByUsername(dto.getUsername());
        if (user == null) {
            throw new CustomerException("用户不存在");
        }

        if (user.getStatus() != 1) {
            throw new CustomerException("账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setRoles(Collections.singletonList(user.getRole()));
        vo.setExpireTime(jwtUtil.getExpiration());

        UserVO userVO = convertToUserVO(user);
        vo.setUserInfo(userVO);

        return vo;
    }

    @Override
    public void logout() {
        // 可选：将token加入黑名单
    }

    @Override
    public UserVO getCurrentUser() {
        User user = userDetailsService.getUserByUsername(
                org.springframework.security.core.context.SecurityContextHolder
                        .getContext().getAuthentication().getName()
        );
        if (user == null) {
            throw new CustomerException("用户未登录");
        }
        return convertToUserVO(user);
    }

    @Override
    public void changePassword(PasswordDTO dto) {
        User user = userDetailsService.getUserByUsername(
                org.springframework.security.core.context.SecurityContextHolder
                        .getContext().getAuthentication().getName()
        );

        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new CustomerException("旧密码错误");
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public void register(RegisterDTO dto) {
        User existUser = userDetailsService.getUserByUsername(dto.getUsername());
        if (existUser != null) {
            throw new CustomerException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setGender(dto.getGender());
        user.setRole(dto.getRole() != null ? dto.getRole() : "ROLE_ELDERLY");
        user.setStatus(1);

        userMapper.insert(user);
    }

    @Override
    public String generateCaptcha() {
        String captchaId = UUID.randomUUID().toString();
        // 实际实现需要生成图形验证码并存储到Redis
        // 这里返回ID，实际验证码通过/CaptchaController生成
        return captchaId;
    }

    @Override
    public boolean validateCaptcha(String captchaId, String captchaCode) {
        // 实际实现需要从Redis获取并验证
        return true;
    }

    private UserVO convertToUserVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setGender(user.getGender());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setCenterId(user.getCenterId());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
