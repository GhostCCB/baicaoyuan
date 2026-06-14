package com.baicaoyuan.service;

import com.baicaoyuan.dto.CenterDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.vo.CenterVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.Map;

public interface CenterService {

    Page<CenterVO> getPageList(PageDTO dto);

    CenterVO getById(Long id);

    void create(CenterDTO dto);

    void update(Long id, CenterDTO dto);

    void delete(Long id);

    void toggleStatus(Long id, String status);

    Map<String, Object> getStats(Long id);
}
