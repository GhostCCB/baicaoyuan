package com.baicaoyuan.service;

import com.baicaoyuan.dto.CenterTaskDTO;
import com.baicaoyuan.dto.FamilyRelationDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.dto.ScheduleDTO;
import com.baicaoyuan.dto.StaffDTO;
import com.baicaoyuan.entity.CaregiverSchedule;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.TaskVO;
import com.baicaoyuan.vo.UserVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.Map;

public interface CenterManagementService {

    Map<String, Object> getDashboard();

    Page<UserVO> getStaff(PageDTO dto);

    void createStaff(StaffDTO dto);

    void updateStaff(Long id, StaffDTO dto);

    void toggleStaff(Long id, Integer status);

    void resetStaffPassword(Long id);

    List<CaregiverSchedule> getSchedules(String startDate, String endDate);

    void createSchedule(ScheduleDTO dto);

    void deleteSchedule(Long id);

    Page<TaskVO> getTasks(PageDTO dto);

    void createTask(CenterTaskDTO dto);

    void updateTask(Long id, CenterTaskDTO dto);

    List<Map<String, Object>> getFamilyRelations(Long elderlyId);

    void addFamilyRelation(Long elderlyId, FamilyRelationDTO dto);

    void deleteFamilyRelation(Long elderlyId, Long relationId);

    List<FamilyMessageVO> getFamilyMessages();

    void markFamilyMessageRead(Long messageId);

    void replyFamilyMessage(Long messageId, String content);
}
