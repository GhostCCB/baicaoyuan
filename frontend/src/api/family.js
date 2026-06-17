import request from '@/utils/request'

/**
 * 获取家属关注的老人列表
 */
export function getMyElderly() {
  return request({
    url: '/family/elderly',
    method: 'get',
  })
}

/**
 * 获取关注老人的实时健康状态
 * @param {number} elderlyId
 */
export function getElderlyStatus(elderlyId) {
  return request({
    url: `/family/elderly/${elderlyId}/status`,
    method: 'get',
  })
}

/**
 * 获取关注老人的健康趋势
 * @param {number} elderlyId
 * @param {string} period day/week/month
 */
export function getHealthTrend(elderlyId, period = 'week') {
  return request({
    url: `/family/elderly/${elderlyId}/health-trend`,
    method: 'get',
    params: { period },
  })
}

/**
 * 获取老人活动记录
 * @param {number} elderlyId
 * @param {Object} params
 */
export function getElderlyActivities(elderlyId, params) {
  return request({
    url: `/family/elderly/${elderlyId}/activities`,
    method: 'get',
    params,
  })
}

/**
 * 家属代关注老人报名活动
 * @param {number} elderlyId
 * @param {number} activityId
 */
export function registerFamilyActivity(elderlyId, activityId) {
  return request({
    url: `/family/elderly/${elderlyId}/activities/${activityId}/register`,
    method: 'post',
  })
}

/**
 * 家属取消关注老人活动报名
 * @param {number} elderlyId
 * @param {number} activityId
 */
export function cancelFamilyActivity(elderlyId, activityId) {
  return request({
    url: `/family/elderly/${elderlyId}/activities/${activityId}/cancel`,
    method: 'post',
  })
}

/**
 * 获取AI健康报告
 * @param {number} elderlyId
 * @param {string} period week/month
 */
export function getHealthReport(elderlyId, period) {
  return request({
    url: `/family/elderly/${elderlyId}/report`,
    method: 'get',
    params: { period },
  })
}

/**
 * 请求生成AI健康报告
 * @param {number} elderlyId
 */
export function requestReport(elderlyId) {
  return request({
    url: `/family/elderly/${elderlyId}/report/generate`,
    method: 'post',
  })
}

/**
 * 获取当前老人可联系对象
 * @param {number} elderlyId
 */
export function getMessageTargets(elderlyId) {
  return request({
    url: `/family/elderly/${elderlyId}/message-targets`,
    method: 'get',
  })
}

/**
 * 发送关怀消息
 * @param {number} elderlyId
 * @param {{ targetType: string, content: string }} data
 */
export function sendMessage(elderlyId, data) {
  return request({
    url: `/family/elderly/${elderlyId}/message`,
    method: 'post',
    data,
  })
}

/**
 * 获取消息列表
 * @param {number} elderlyId
 */
export function getMessages(elderlyId) {
  return request({
    url: `/family/elderly/${elderlyId}/messages`,
    method: 'get',
  })
}

/**
 * 标记收到的回复已读
 * @param {number} elderlyId
 * @param {number} messageId
 */
export function markMessageRead(elderlyId, messageId) {
  return request({
    url: `/family/elderly/${elderlyId}/messages/${messageId}/read`,
    method: 'put',
  })
}

/**
 * 获取告警通知列表
 */
export function getNotifications() {
  return request({
    url: '/family/notifications',
    method: 'get',
  })
}

/**
 * 标记通知已读
 * @param {number} id
 */
export function markNotificationRead(id) {
  return request({
    url: `/family/notifications/${id}/read`,
    method: 'put',
  })
}
