package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.LoginDTO;
import com.baicaoyuan.dto.PasswordDTO;
import com.baicaoyuan.dto.RegisterDTO;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CustomUserDetailsService;
import com.baicaoyuan.security.JwtUtil;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.security.TokenBlacklistService;
import com.baicaoyuan.service.AuthService;
import com.baicaoyuan.vo.CaptchaVO;
import com.baicaoyuan.vo.LoginVO;
import com.baicaoyuan.vo.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wf.captcha.SpecCaptcha;
import com.wf.captcha.base.Captcha;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.annotation.Resource;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class AuthServiceImpl implements AuthService {

    private final Map<String, String> localCaptchaStore = new ConcurrentHashMap<>();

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

    @Resource
    private TokenBlacklistService tokenBlacklistService;

    @Resource
    private HttpServletRequest request;

    @Override
    public LoginVO login(LoginDTO dto) {
        if (!validateCaptcha(dto.getCaptchaId(), dto.getCaptcha())) {
            throw new CustomerException("验证码错误或已过期");
        }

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
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return;
        }

        String token = authorization.substring(7);
        long ttlMillis = jwtUtil.getRemainingMillis(token);
        tokenBlacklistService.blacklist(token, ttlMillis);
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
        String username = normalize(dto.getUsername());
        String password = normalize(dto.getPassword());
        String realName = normalize(dto.getRealName());
        String phone = normalize(dto.getPhone());
        String email = normalize(dto.getEmail());

        User existUser = userDetailsService.getUserByUsername(username);
        if (existUser != null) {
            throw new CustomerException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);
        user.setGender(dto.getGender());
        user.setRole(RoleConstants.FAMILY);
        user.setStatus(1);

        userMapper.insert(user);
    }

    @Override
    public CaptchaVO generateCaptcha() {
        String captchaId = UUID.randomUUID().toString();
        SpecCaptcha captcha = new SpecCaptcha(130, 48, 5);
        captcha.setFont(new java.awt.Font("Verdana", java.awt.Font.PLAIN, 32));
        captcha.setCharType(Captcha.TYPE_DEFAULT);

        String code = captcha.text().toLowerCase();
        cacheCaptcha(captchaId, code);

        CaptchaVO vo = new CaptchaVO();
        vo.setCaptchaId(captchaId);
        vo.setImageBase64(captcha.toBase64());
        return vo;
    }

    @Override
    public boolean validateCaptcha(String captchaId, String captchaCode) {
        if (captchaId == null || captchaId.isBlank() || captchaCode == null || captchaCode.isBlank()) {
            return false;
        }

        String cached = getCachedCaptcha(captchaId);
        if (cached != null && cached.equalsIgnoreCase(captchaCode)) {
            removeCaptcha(captchaId);
            return true;
        }
        return false;
    }

    private void cacheCaptcha(String captchaId, String code) {
        localCaptchaStore.put(captchaId, code);
        try {
            redisTemplate.opsForValue().set(captchaKey(captchaId), code, 300, TimeUnit.SECONDS);
        } catch (RedisConnectionFailureException ignored) {
            // Demo mode can keep captcha validation available inside the current JVM.
        }
    }

    private String getCachedCaptcha(String captchaId) {
        try {
            String redisCaptcha = redisTemplate.opsForValue().get(captchaKey(captchaId));
            if (redisCaptcha != null) {
                return redisCaptcha;
            }
        } catch (RedisConnectionFailureException ignored) {
            // Fall back to the in-memory store when Redis is unavailable.
        }
        return localCaptchaStore.get(captchaId);
    }

    private void removeCaptcha(String captchaId) {
        localCaptchaStore.remove(captchaId);
        try {
            redisTemplate.delete(captchaKey(captchaId));
        } catch (RedisConnectionFailureException ignored) {
            // The local fallback is already cleared.
        }
    }

    private String captchaKey(String captchaId) {
        return "captcha:" + captchaId;
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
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
