package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.CenterDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.ActivityCenter;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ActivityCenterMapper;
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

    @Override
    public Page<CenterVO> getPageList(PageDTO dto) {
        Page<ActivityCenter> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<ActivityCenter> wrapper = new LambdaQueryWrapper<>();

        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.like(ActivityCenter::getName, dto.getKeyword());
        }

        if (dto.getStatus() != null) {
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
        centerMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> getStats(Long id) {
        ActivityCenter center = centerMapper.selectById(id);
        if (center == null) {
            throw new CustomerException("活动中心不存在");
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("elderlyCount", center.getElderlyCount());
        stats.put("caregiverCount", center.getCaregiverCount());
        // 可以添加更多统计信息
        return stats;
    }

    private CenterVO convertToVO(ActivityCenter center) {
        CenterVO vo = new CenterVO();
        BeanUtils.copyProperties(center, vo);
        return vo;
    }
}
