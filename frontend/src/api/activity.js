import request from '@/utils/request'

/**
 * 获取活动列表
 * @param {Object} params
 */
export function getActivityList(params) {
  return request({
    url: '/center/activities',
    method: 'get',
    params,
  })
}

/**
 * 获取活动详情
 * @param {number} id
 */
export function getActivity(id) {
  return request({
    url: `/center/activities/${id}`,
    method: 'get',
  })
}

/**
 * 创建活动
 * @param {Object} data
 */
export function createActivity(data) {
  return request({
    url: '/center/activities',
    method: 'post',
    data,
  })
}

/**
 * 更新活动
 * @param {number} id
 * @param {Object} data
 */
export function updateActivity(id, data) {
  return request({
    url: `/center/activities/${id}`,
    method: 'put',
    data,
  })
}

/**
 * 删除活动
 * @param {number} id
 */
export function deleteActivity(id) {
  return request({
    url: `/center/activities/${id}`,
    method: 'delete',
  })
}

/**
 * 活动签到
 * @param {number} id
 * @param {Object} data { elderlyId }
 */
export function signInActivity(id, data) {
  return request({
    url: `/center/activities/${id}/sign-in`,
    method: 'post',
    data,
  })
}

/**
 * 结束活动并记录活动回顾
 * @param {number} id
 * @param {Object} data { summary, feedbackImages }
 */
export function completeActivity(id, data) {
  return request({
    url: `/center/activities/${id}/complete`,
    method: 'post',
    data,
  })
}

/**
 * 获取活动参与老人列表
 * @param {number} id
 * @param {Object} params
 */
export function getActivityParticipants(id, params) {
  return request({
    url: `/center/activities/${id}/participants`,
    method: 'get',
    params,
  })
}

/**
 * 获取活动日历数据
 * @param {string} startDate
 * @param {string} endDate
 */
export function getActivityCalendar(startDate, endDate) {
  return request({
    url: '/center/activities/calendar',
    method: 'get',
    params: { startDate, endDate },
  })
}
