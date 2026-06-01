/**
 * 权限标识常量
 */
export const PERMISSION = {
  // 系统管理员
  ADMIN: 'ROLE_ADMIN',
  // 中心管理员
  CENTER_ADMIN: 'ROLE_CENTER_ADMIN',
  // 护工
  CAREGIVER: 'ROLE_CAREGIVER',
  // 家属
  FAMILY: 'ROLE_FAMILY',
  // 老人
  ELDERLY: 'ROLE_ELDERLY',
}

/**
 * 用户角色映射
 */
export const ROLE_NAMES = {
  ROLE_ADMIN: '系统管理员',
  ROLE_CENTER_ADMIN: '中心管理员',
  ROLE_CAREGIVER: '护工',
  ROLE_FAMILY: '家属',
  ROLE_ELDERLY: '老人',
}

/**
 * 用户状态
 */
export const USER_STATUS = {
  ENABLED: 1,
  DISABLED: 0,
}

/**
 * 性别枚举
 */
export const GENDER = {
  MALE: 1,
  FEMALE: 2,
  UNKNOWN: 0,
}

/**
 * 健康状态
 */
export const HEALTH_STATUS = {
  NORMAL: 'normal',
  WARNING: 'warning',
  DANGER: 'danger',
}

/**
 * 告警级别
 */
export const ALERT_LEVEL = {
  INFO: 'info',
  WARNING: 'warning',
  DANGER: 'danger',
}

/**
 * 活动状态
 */
export const ACTIVITY_STATUS = {
  UPCOMING: 'upcoming',
  ONGOING: 'ongoing',
  FINISHED: 'finished',
  CANCELLED: 'cancelled',
}
