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
 * 签退
 */
export function signOut() {
  return request({
    url: '/caregiver/sign-out',
    method: 'post',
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
