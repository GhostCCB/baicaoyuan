package com.baicaoyuan.service;

import com.baicaoyuan.dto.TaskDTO;
import com.baicaoyuan.dto.PageDTO;
import com.baicaoyuan.vo.FamilyMessageVO;
import com.baicaoyuan.vo.ActivityParticipantVO;
import com.baicaoyuan.vo.TaskVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.Map;

public interface CaregiverService {

    Page<TaskVO> getTaskPageList(PageDTO dto);

    TaskVO getTaskById(Long id);

    Page<ActivityParticipantVO> getActivityParticipantsForTask(Long taskId, PageDTO dto);

    void createTask(TaskDTO dto);

    void updateTask(Long id, TaskDTO dto);

    void completeTask(Long id, String remark);

    void cancelTask(Long id, String reason);

    List<Map<String, Object>> getSchedule(String startDate, String endDate);

    Map<String, Object> signIn(Double latitude, Double longitude);

    Map<String, Object> previewSignOut();

    Map<String, Object> signOut(boolean forceEarly);

    List<Map<String, Object>> getAssignedElderly();

    List<FamilyMessageVO> getFamilyMessages();

    void markFamilyMessageRead(Long messageId);

    void replyFamilyMessage(Long messageId, String content);
}
