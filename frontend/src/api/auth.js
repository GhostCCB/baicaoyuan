import request from '@/utils/request'

/**
 * 用户登录
 * @param {Object} data { username, password, captcha, captchaId }
 */
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data,
  })
}

/**
 * 注册家属账号
 * @param {Object} data { username, password, realName, phone, email, gender }
 */
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data,
  })
}

/**
 * 获取验证码
 */
export function getCaptcha() {
  return request({
    url: '/auth/captcha',
    method: 'get',
  })
}

/**
 * 退出登录
 */
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post',
  })
}

/**
 * 获取当前用户信息
 */
export function getCurrentUser() {
  return request({
    url: '/auth/current',
    method: 'get',
  })
}

/**
 * 修改密码
 * @param {Object} data { oldPassword, newPassword }
 */
export function changePassword(data) {
  return request({
    url: '/auth/password',
    method: 'put',
    data,
  })
}
