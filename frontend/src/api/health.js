import request from '@/utils/request'

/**
 * 获取健康监控数据
 * @param {number} elderlyId
 * @param {Object} params { startTime, endTime, type }
 */
export function getHealthData(elderlyId, params) {
  return request({
    url: `/health/${elderlyId}`,
    method: 'get',
    params,
  })
}

/**
 * 获取实时健康数据
 * @param {number} elderlyId
 */
export function getRealtimeHealth(elderlyId) {
  return request({
    url: `/health/${elderlyId}/realtime`,
    method: 'get',
  })
}

/**
 * 获取健康统计
 * @param {number} elderlyId
 * @param {string} period day/week/month
 */
export function getHealthStats(elderlyId, period) {
  return request({
    url: `/health/${elderlyId}/stats`,
    method: 'get',
    params: { period },
  })
}

/**
 * 获取异常告警列表
 * @param {Object} params
 */
export function getAlerts(params) {
  return request({
    url: '/health/alerts',
    method: 'get',
    params,
  })
}

/**
 * 处理告警
 * @param {number} id
 * @param {Object} data { status, remark }
 */
export function handleAlert(id, data) {
  return request({
    url: `/health/alerts/${id}`,
    method: 'put',
    data,
  })
}

/**
 * 获取健康报告
 * @param {number} elderlyId
 */
export function getHealthReport(elderlyId) {
  return request({
    url: `/health/${elderlyId}/report`,
    method: 'get',
  })
}

/**
 * 请求AI生成健康报告
 * @param {number} elderlyId
 */
export function requestAIReport(elderlyId) {
  return request({
    url: `/health/${elderlyId}/report/generate`,
    method: 'post',
  })
}

/**
 * 获取大屏监控数据
 */
export function getDashboardData() {
  return request({
    url: '/health/dashboard',
    method: 'get',
  })
}
