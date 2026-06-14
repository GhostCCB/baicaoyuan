import request from '@/utils/request'

export const getSystemDashboard = () => request({ url: '/system/dashboard', method: 'get' })
export const getBusinessPage = (resource, params) => request({ url: `/system/business/${resource}`, method: 'get', params })
export const getSystemHealth = () => request({ url: '/system/health', method: 'get' })
export const getOperationLogs = params => request({ url: '/system/operation-logs', method: 'get', params })
export const getSystemConfigs = () => request({ url: '/system/configs', method: 'get' })
export const updateSystemConfig = (id, value) => request({ url: `/system/configs/${id}`, method: 'put', data: { value } })
