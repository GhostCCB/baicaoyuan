import request from '@/utils/request'

/**
 * 获取护工任务列表
 * @param {Object} params
 */
export function getTaskList(params) {
  return request({
    url: '/caregiver/tasks',
    method: 'get',
    params,
  })
}

/**
 * 获取任务详情
 * @param {number} id
 */
export function getTask(id) {
  return request({
    url: `/caregiver/tasks/${id}`,
    method: 'get',
  })
}

/**
 * 获取当前护工活动任务的参与老人列表
 * @param {number} id
 * @param {Object} params
 */
export function getTaskActivityParticipants(id, params) {
  return request({
    url: `/caregiver/tasks/${id}/participants`,
    method: 'get',
    params,
  })
}

/**
 * 创建任务
 * @param {Object} data
 */
export function createTask(data) {
  return request({
    url: '/caregiver/tasks',
    method: 'post',
    data,
  })
}

/**
 * 更新任务
 * @param {number} id
 * @param {Object} data
 */
export function updateTask(id, data) {
  return request({
    url: `/caregiver/tasks/${id}`,
    method: 'put',
    data,
  })
}

/**
 * 完成任务
 * @param {number} id
 * @param {Object} data { remark }
 */
export function completeTask(id, data) {
  return request({
    url: `/caregiver/tasks/${id}/complete`,
    method: 'post',
    data,
  })
}

/**
 * 取消任务
 * @param {number} id
 * @param {string} reason
 */
export function cancelTask(id, reason) {
  return request({
    url: `/caregiver/tasks/${id}/cancel`,
    method: 'post',
    data: { reason },
  })
}

/**
 * 获取护工排班表
 * @param {string} startDate
 * @param {string} endDate
 */
export function getSchedule(startDate, endDate) {
  return request({
    url: '/caregiver/schedule',
    method: 'get',
    params: { startDate, endDate },
  })
}

/**
 * 签到
 * @param {Object} data { latitude, longitude }
 */
export function signIn(data) {
  return request({
    url: '/caregiver/sign-in',
    method: 'post',
    data,
  })
}

/**
 * 获取签退预检结果
 */
export function previewSignOut() {
  return request({
    url: '/caregiver/sign-out-preview',
    method: 'get',
  })
}

/**
 * 签退
 * @param {Object} data { forceEarly }
 */
export function signOut(data = {}) {
  return request({
    url: '/caregiver/sign-out',
    method: 'post',
    data,
  })
}

/**
 * 获取护工负责的老人列表
 */
export function getAssignedElderly() {
  return request({
    url: '/caregiver/elderly',
    method: 'get',
  })
}

/**
 * 获取家属发给当前护工的留言
 */
export function getFamilyMessages() {
  return request({
    url: '/caregiver/messages',
    method: 'get',
  })
}

/**
 * 标记家属消息已读
 * @param {number} id
 */
export function markFamilyMessageRead(id) {
  return request({
    url: `/caregiver/messages/${id}/read`,
    method: 'put',
  })
}

/**
 * 回复家属消息
 * @param {number} id
 * @param {Object} data { content }
 */
export function replyFamilyMessage(id, data) {
  return request({
    url: `/caregiver/messages/${id}/reply`,
    method: 'post',
    data,
  })
}
