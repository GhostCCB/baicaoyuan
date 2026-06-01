package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.UserMapper;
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

    @Override
    public Page<UserVO> getPageList(PageDTO dto) {
        Page<User> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.like(User::getRealName, dto.getKeyword())
                    .or()
                    .like(User::getUsername, dto.getKeyword());
        }

        if (dto.getStatus() != null) {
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
        BeanUtils.copyProperties(dto, user);
        userMapper.updateById(user);
    }

    @Override
    public void delete(Long id) {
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
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new CustomerException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
