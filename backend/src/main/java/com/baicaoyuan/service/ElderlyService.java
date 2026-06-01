package com.baicaoyuan.service;

import com.baicaoyuan.dto.ElderlyDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.vo.ElderlyVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface ElderlyService {

    Page<ElderlyVO> getPageList(PageDTO dto);

    ElderlyVO getById(Long id);

    void create(ElderlyDTO dto);

    void update(Long id, ElderlyDTO dto);

    void delete(Long id);

    ElderlyVO getHealthInfo(Long id);
}
