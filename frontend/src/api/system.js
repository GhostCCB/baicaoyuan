import request from '@/utils/request'

/**
 * 获取用户列表
 * @param {Object} params
 */
export function getUserList(params) {
  return request({
    url: '/system/users',
    method: 'get',
    params,
  })
}

/**
 * 获取用户详情
 * @param {number} id
 */
export function getUser(id) {
  return request({
    url: `/system/users/${id}`,
    method: 'get',
  })
}

/**
 * 创建用户
 * @param {Object} data
 */
export function createUser(data) {
  return request({
    url: '/system/users',
    method: 'post',
    data,
  })
}

/**
 * 更新用户
 * @param {number} id
 * @param {Object} data
 */
export function updateUser(id, data) {
  return request({
    url: `/system/users/${id}`,
    method: 'put',
    data,
  })
}

/**
 * 删除用户
 * @param {number} id
 */
export function deleteUser(id) {
  return request({
    url: `/system/users/${id}`,
    method: 'delete',
  })
}

/**
 * 重置密码
 * @param {number} id
 */
export function resetPassword(id) {
  return request({
    url: `/system/users/${id}/password`,
    method: 'put',
  })
}

/**
 * 切换用户状态
 * @param {number} id
 * @param {number} status
 */
export function toggleUserStatus(id, status) {
  return request({
    url: `/system/users/${id}/status`,
    method: 'put',
    params: { status },
  })
}
