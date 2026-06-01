package com.baicaoyuan.service;

import com.baicaoyuan.dto.TaskDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.vo.TaskVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.Map;

public interface CaregiverService {

    Page<TaskVO> getTaskPageList(PageDTO dto);

    TaskVO getTaskById(Long id);

    void createTask(TaskDTO dto);

    void updateTask(Long id, TaskDTO dto);

    void completeTask(Long id, String remark);

    void cancelTask(Long id, String reason);

    List<Map<String, Object>> getSchedule(String startDate, String endDate);

    void signIn(Double latitude, Double longitude);

    void signOut();

    List<Map<String, Object>> getAssignedElderly();
}
