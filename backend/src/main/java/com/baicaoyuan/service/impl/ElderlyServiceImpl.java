package com.baicaoyuan.service.impl;

import com.baicaoyuan.dto.ElderlyDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.entity.Elderly;
import com.baicaoyuan.exception.CustomerException;
import com.baicaoyuan.mapper.ElderlyMapper;
import com.baicaoyuan.security.CurrentUserService;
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

    @Resource
    private CurrentUserService currentUserService;

    @Override
    public Page<ElderlyVO> getPageList(PageDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        Page<Elderly> page = new Page<>(dto.getCurrent(), dto.getSize());
        LambdaQueryWrapper<Elderly> wrapper = new LambdaQueryWrapper<Elderly>()
                .eq(Elderly::getCenterId, centerId);

        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.and(query -> query
                    .like(Elderly::getName, dto.getKeyword())
                    .or()
                    .like(Elderly::getIdCard, dto.getKeyword()));
        }

        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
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
        Elderly elderly = requireOwnedElderly(id);
        return convertToVO(elderly);
    }

    private Elderly requireOwnedElderly(Long id) {
        Long centerId = currentUserService.requireCenterId();
        Elderly elderly = elderlyMapper.selectOne(
                new LambdaQueryWrapper<Elderly>()
                        .eq(Elderly::getId, id)
                        .eq(Elderly::getCenterId, centerId)
        );
        if (elderly == null) {
            throw new CustomerException("资源不存在或无权访问");
        }
        return elderly;
    }

    @Override
    public void create(ElderlyDTO dto) {
        Long centerId = currentUserService.requireCenterId();
        Elderly elderly = new Elderly();
        BeanUtils.copyProperties(dto, elderly);
        elderly.setCenterId(centerId);
        elderly.setStatus(1);
        elderly.setHealthStatus("normal");
        elderlyMapper.insert(elderly);
    }

    @Override
    public void update(Long id, ElderlyDTO dto) {
        Elderly elderly = requireOwnedElderly(id);
        Long centerId = elderly.getCenterId();
        BeanUtils.copyProperties(dto, elderly);
        elderly.setId(id);
        elderly.setCenterId(centerId);
        elderlyMapper.updateById(elderly);
    }

    @Override
    public void delete(Long id) {
        requireOwnedElderly(id);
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
