package com.baicaoyuan.security;

import com.baicaoyuan.entity.ActivityCenter;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.mapper.ActivityCenterMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserMapper userMapper;
    private final ActivityCenterMapper centerMapper;

    public User requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("用户未登录");
        }

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, authentication.getName())
                        .eq(User::getStatus, 1)
        );
        if (user == null) {
            throw new AccessDeniedException("账号不存在或已被禁用");
        }
        return user;
    }

    public User requireRole(String... roles) {
        User user = requireCurrentUser();
        if (Arrays.stream(roles).noneMatch(user.getRole()::equals)) {
            throw new AccessDeniedException("无权执行该操作");
        }
        return user;
    }

    public Long requireCenterId() {
        User user = requireRole(RoleConstants.CENTER_ADMIN, RoleConstants.CAREGIVER);
        if (user.getCenterId() == null) {
            throw new AccessDeniedException("账号尚未关联养老机构");
        }

        ActivityCenter center = centerMapper.selectById(user.getCenterId());
        if (center == null || !"active".equalsIgnoreCase(center.getStatus())) {
            throw new AccessDeniedException("所属养老机构不可用");
        }
        return user.getCenterId();
    }

    public Long getCurrentUserId() {
        return requireCurrentUser().getId();
    }
}
