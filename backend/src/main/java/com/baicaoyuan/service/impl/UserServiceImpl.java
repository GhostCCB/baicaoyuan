package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.entity.ActivityCenter;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityCenterMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.CurrentUserService;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.UserService;
import com.baicaoyuan.vo.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private ActivityCenterMapper centerMapper;

    @Resource
    private CurrentUserService currentUserService;

    @Override
    public Page<UserVO> getPageList(PageDTO dto) {
        Page<User> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.like(User::getRealName, dto.getKeyword())
                    .or()
                    .like(User::getUsername, dto.getKeyword());
        }

        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            wrapper.eq(User::getStatus, dto.getStatus());
        }

        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = userMapper.selectPage(page, wrapper);

        Page<UserVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).toList());

        return voPage;
    }

    @Override
    public UserVO getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new CustomerException("用户不存在");
        }
        return convertToVO(user);
    }

    @Override
    public void create(UserVO dto) {
        validateRoleAndCenter(dto.getRole(), dto.getCenterId());
        User existUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        if (existUser != null) {
            throw new CustomerException("用户名已存在");
        }

        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(passwordEncoder.encode("123456")); // 默认密码
        user.setStatus(1);
        userMapper.insert(user);
    }

    @Override
    public void update(Long id, UserVO dto) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new CustomerException("用户不存在");
        }
        preventSelfRoleChange(id, dto.getRole());
        validateRoleAndCenter(dto.getRole(), dto.getCenterId());
        BeanUtils.copyProperties(dto, user, "id", "username", "password", "status", "createTime");
        userMapper.updateById(user);
    }

    @Override
    public void delete(Long id) {
        preventSelfLockout(id);
        userMapper.deleteById(id);
    }

    @Override
    public void resetPassword(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new CustomerException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
    }

    @Override
    public void toggleStatus(Long id, Integer status) {
        validateAccountStatus(status);
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new CustomerException("用户不存在");
        }
        if (status == 0) {
            preventSelfLockout(id);
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    private void validateAccountStatus(Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new CustomerException("不支持的账号状态");
        }
    }

    private void preventSelfLockout(Long id) {
        if (id.equals(currentUserService.requireCurrentUser().getId())) {
            throw new CustomerException("不能禁用或删除当前登录账号");
        }
    }

    private void preventSelfRoleChange(Long id, String role) {
        User currentUser = currentUserService.requireCurrentUser();
        if (id.equals(currentUser.getId()) && !currentUser.getRole().equals(role)) {
            throw new CustomerException("不能修改当前登录账号的角色");
        }
    }

    private void validateRoleAndCenter(String role, Long centerId) {
        if (!RoleConstants.ALL.contains(role)) {
            throw new CustomerException("不支持的用户角色");
        }

        boolean requiresCenter = RoleConstants.CENTER_ADMIN.equals(role)
                || RoleConstants.CAREGIVER.equals(role);
        if (!requiresCenter) {
            return;
        }
        if (centerId == null) {
            throw new CustomerException("该角色必须关联养老机构");
        }
        ActivityCenter center = centerMapper.selectById(centerId);
        if (center == null || !"active".equalsIgnoreCase(center.getStatus())) {
            throw new CustomerException("所选养老机构不存在或已停用");
        }
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
