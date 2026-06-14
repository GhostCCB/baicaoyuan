/**
 * 权限标识常量
 */
export const ROLE = {
  ADMIN: 'admin',
  CENTER_ADMIN: 'center_admin',
  CAREGIVER: 'caregiver',
  ELDERLY: 'elderly',
  FAMILY: 'family',
}

export const PERMISSION = ROLE

/**
 * 用户角色映射
 */
export const ROLE_NAMES = {
  admin: '系统管理员',
  center_admin: '机构管理者',
  caregiver: '护理人员',
  elderly: '老人',
  family: '家属',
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
