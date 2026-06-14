package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.CenterDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.ActivityCenter;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityCenterMapper;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baicaoyuan.security.RoleConstants;
import com.baicaoyuan.service.CenterService;
import com.baicaoyuan.vo.CenterVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class CenterServiceImpl implements CenterService {

    @Resource
    private ActivityCenterMapper centerMapper;

    @Resource
    private ElderlyMapper elderlyMapper;

    @Resource
    private UserMapper userMapper;

    @Override
    public Page<CenterVO> getPageList(PageDTO dto) {
        Page<ActivityCenter> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<ActivityCenter> wrapper = new LambdaQueryWrapper<>();

        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.like(ActivityCenter::getName, dto.getKeyword());
        }

        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            wrapper.eq(ActivityCenter::getStatus, dto.getStatus());
        }

        wrapper.orderByDesc(ActivityCenter::getCreateTime);
        Page<ActivityCenter> result = centerMapper.selectPage(page, wrapper);

        Page<CenterVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).toList());

        return voPage;
    }

    @Override
    public CenterVO getById(Long id) {
        ActivityCenter center = centerMapper.selectById(id);
        if (center == null) {
            throw new CustomerException("活动中心不存在");
        }
        return convertToVO(center);
    }

    @Override
    public void create(CenterDTO dto) {
        ActivityCenter center = new ActivityCenter();
        BeanUtils.copyProperties(dto, center);
        center.setStatus("active");
        centerMapper.insert(center);
    }

    @Override
    public void update(Long id, CenterDTO dto) {
        ActivityCenter center = centerMapper.selectById(id);
        if (center == null) {
            throw new CustomerException("活动中心不存在");
        }
        BeanUtils.copyProperties(dto, center);
        centerMapper.updateById(center);
    }

    @Override
    public void delete(Long id) {
        ActivityCenter center = centerMapper.selectById(id);
        if (center == null) {
            throw new CustomerException("养老机构不存在");
        }
        center.setStatus("disabled");
        centerMapper.updateById(center);
    }

    @Override
    public void toggleStatus(Long id, String status) {
        ActivityCenter center = centerMapper.selectById(id);
        if (center == null) {
            throw new CustomerException("养老机构不存在");
        }
        if (!"active".equals(status) && !"disabled".equals(status)) {
            throw new CustomerException("不支持的机构状态");
        }
        center.setStatus(status);
        centerMapper.updateById(center);
    }

    @Override
    public Map<String, Object> getStats(Long id) {
        ActivityCenter center = centerMapper.selectById(id);
        if (center == null) {
            throw new CustomerException("活动中心不存在");
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("elderlyCount", elderlyMapper.selectCount(
                new LambdaQueryWrapper<Elderly>().eq(Elderly::getCenterId, id).eq(Elderly::getStatus, 1)
        ));
        stats.put("caregiverCount", userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getCenterId, id)
                        .eq(User::getRole, RoleConstants.CAREGIVER)
                        .eq(User::getStatus, 1)
        ));
        return stats;
    }

    private CenterVO convertToVO(ActivityCenter center) {
        CenterVO vo = new CenterVO();
        BeanUtils.copyProperties(center, vo);
        return vo;
    }
}
