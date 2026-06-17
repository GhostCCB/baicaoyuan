import request from '@/utils/request'

/**
 * 获取当前老人档案
 */
export function getMyProfile() {
  return request({
    url: '/elderly/profile',
    method: 'get',
  })
}

/**
 * 获取今日活动
 */
export function getTodayActivities() {
  return request({
    url: '/elderly/activities',
    method: 'get',
  })
}

/**
 * 获取活动详情
 * @param {number} id
 */
export function getActivity(id) {
  return request({
    url: `/elderly/activities/${id}`,
    method: 'get',
  })
}

/**
 * 活动签到
 * @param {number} id
 */
export function signIn(id) {
  return request({
    url: `/elderly/activities/${id}/sign-in`,
    method: 'post',
  })
}

/**
 * 请求护工协助参加活动
 * @param {number} id
 */
export function requestActivityAssist(id) {
  return request({
    url: `/elderly/activities/${id}/assist-request`,
    method: 'post',
  })
}

/**
 * 获取我的健康数据
 * @param {string} period day/week/month
 */
export function getMyHealth(period) {
  return request({
    url: '/elderly/health',
    method: 'get',
    params: { period },
  })
}

/**
 * 获取实时健康状态
 */
export function getRealtimeHealth() {
  return request({
    url: '/elderly/health/realtime',
    method: 'get',
  })
}

/**
 * 获取我的活动记录
 * @param {Object} params
 */
export function getMyActivities(params) {
  return request({
    url: '/elderly/my-activities',
    method: 'get',
    params,
  })
}

/**
 * 获取我的护工联系方式
 */
export function getMyCaregiver() {
  return request({
    url: '/elderly/caregiver',
    method: 'get',
  })
}

/**
 * 获取我的消息
 */
export function getMyMessages() {
  return request({
    url: '/elderly/messages',
    method: 'get',
  })
}

/**
 * 给护工发送消息
 * @param {string} content
 */
export function sendCaregiverMessage(content) {
  return request({
    url: '/elderly/messages',
    method: 'post',
    data: { content },
  })
}

/**
 * 发送紧急求助
 * @param {string} type sos/medical/other
 * @param {string} description
 */
export function sendSOS(type, description) {
  return request({
    url: '/elderly/sos',
    method: 'post',
    data: { type, description },
  })
}

/**
 * 获取公告列表
 */
export function getAnnouncements() {
  return request({
    url: '/elderly/announcements',
    method: 'get',
  })
}
