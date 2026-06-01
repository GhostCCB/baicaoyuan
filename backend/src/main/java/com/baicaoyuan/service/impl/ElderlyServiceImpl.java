package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.ElderlyDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.service.ElderlyService;
import com.baicaoyuan.vo.ElderlyVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;

@Service
public class ElderlyServiceImpl implements ElderlyService {

    @Resource
    private ElderlyMapper elderlyMapper;

    @Override
    public Page<ElderlyVO> getPageList(PageDTO dto) {
        Page<Elderly> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<Elderly> wrapper = new LambdaQueryWrapper<>();

        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.like(Elderly::getName, dto.getKeyword())
                    .or()
                    .like(Elderly::getIdCard, dto.getKeyword());
        }

        if (dto.getStatus() != null) {
            wrapper.eq(Elderly::getStatus, dto.getStatus());
        }

        wrapper.orderByDesc(Elderly::getCreateTime);
        Page<Elderly> result = elderlyMapper.selectPage(page, wrapper);

        Page<ElderlyVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).toList());

        return voPage;
    }

    @Override
    public ElderlyVO getById(Long id) {
        Elderly elderly = elderlyMapper.selectById(id);
        if (elderly == null) {
            throw new CustomerException("老人档案不存在");
        }
        return convertToVO(elderly);
    }

    @Override
    public void create(ElderlyDTO dto) {
        Elderly elderly = new Elderly();
        BeanUtils.copyProperties(dto, elderly);
        elderly.setStatus(1);
        elderly.setHealthStatus("normal");
        elderlyMapper.insert(elderly);
    }

    @Override
    public void update(Long id, ElderlyDTO dto) {
        Elderly elderly = elderlyMapper.selectById(id);
        if (elderly == null) {
            throw new CustomerException("老人档案不存在");
        }
        BeanUtils.copyProperties(dto, elderly);
        elderlyMapper.updateById(elderly);
    }

    @Override
    public void delete(Long id) {
        elderlyMapper.deleteById(id);
    }

    @Override
    public ElderlyVO getHealthInfo(Long id) {
        return getById(id);
    }

    private ElderlyVO convertToVO(Elderly elderly) {
        ElderlyVO vo = new ElderlyVO();
        BeanUtils.copyProperties(elderly, vo);

        vo.setGenderName(switch (elderly.getGender()) {
            case 1 -> "男";
            case 2 -> "女";
            default -> "未知";
        });

        if (elderly.getBirthDate() != null) {
            vo.setAge(Period.between(elderly.getBirthDate(), LocalDate.now()).getYears());
        }

        return vo;
    }
}
