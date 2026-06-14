import request from '@/utils/request'

/**
 * 获取活动中心列表
 * @param {Object} params
 */
export function getCenterList(params) {
  return request({
    url: '/system/centers',
    method: 'get',
    params,
  })
}

/**
 * 获取活动中心详情
 * @param {number} id
 */
export function getCenter(id) {
  return request({
    url: `/system/centers/${id}`,
    method: 'get',
  })
}

/**
 * 创建活动中心
 * @param {Object} data
 */
export function createCenter(data) {
  return request({
    url: '/system/centers',
    method: 'post',
    data,
  })
}

/**
 * 更新活动中心
 * @param {number} id
 * @param {Object} data
 */
export function updateCenter(id, data) {
  return request({
    url: `/system/centers/${id}`,
    method: 'put',
    data,
  })
}

/**
 * 删除活动中心
 * @param {number} id
 */
export function deleteCenter(id) {
  return request({
    url: `/system/centers/${id}`,
    method: 'delete',
  })
}

export function toggleCenterStatus(id, status) {
  return request({
    url: `/system/centers/${id}/status`,
    method: 'put',
    params: { status },
  })
}

/**
 * 获取活动中心统计数据
 * @param {number} id
 */
export function getCenterStats(id) {
  return request({
    url: `/system/centers/${id}/stats`,
    method: 'get',
  })
}
