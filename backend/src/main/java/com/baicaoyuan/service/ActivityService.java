package com.baicaoyuan.service;

import com.baicaoyuan.dto.ActivityDTO;
import com.baicaoyuan.dto.ActivityCompletionDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.vo.ActivityParticipantVO;
import com.baicaoyuan.vo.ActivityVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface ActivityService {

    Page<ActivityVO> getPageList(PageDTO dto);

    ActivityVO getById(Long id);

    void create(ActivityDTO dto);

    void update(Long id, ActivityDTO dto);

    void delete(Long id);

    void signIn(Long activityId, Long elderlyId);

    void completeActivity(Long activityId, ActivityCompletionDTO dto);

    Page<ActivityParticipantVO> getParticipants(Long activityId, PageDTO dto);
}
