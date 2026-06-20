const MANAGEMENT_MENU = [
  { path: '/admin/management', label: '运营总览', icon: 'DataBoard' },
  { path: '/admin/management/residents', label: '老人档案', icon: 'UserFilled' },
  { path: '/admin/management/staff', label: '人员管理', icon: 'Avatar' },
  { path: '/admin/management/schedules', label: '排班与任务', icon: 'Calendar' },
  { path: '/admin/management/activities', label: '活动管理', icon: 'Flag' },
  { path: '/admin/management/announcements', label: '通知公告', icon: 'Bell' },
  { path: '/admin/management/messages', label: '家属留言', icon: 'ChatDotRound' },
  { path: '/admin/management/alerts', label: '预警中心', icon: 'WarningFilled' },
]

const SYSTEM_MENU = [
  { path: '/admin/system', label: '系统概览', icon: 'Monitor' },
  { path: '/admin/system/centers', label: '机构管理', icon: 'OfficeBuilding' },
  { path: '/admin/system/users', label: '账号权限', icon: 'Key' },
  { path: '/admin/system/business', label: '业务只读', icon: 'View' },
  { path: '/admin/system/health', label: '系统健康', icon: 'Cpu' },
  { path: '/admin/system/logs', label: '操作日志', icon: 'Document' },
  { path: '/admin/system/configs', label: '基础配置', icon: 'Setting' },
]

const CAREGIVER_MENU = [
  { path: '/caregiver', label: '今日工作台', icon: 'DataBoard' },
  { path: '/caregiver/elderly', label: '服务老人', icon: 'UserFilled' },
  { path: '/caregiver/monitor', label: '健康监控', icon: 'Monitor' },
  { path: '/caregiver/tasks', label: '任务管理', icon: 'List' },
  { path: '/caregiver/schedule', label: '排班打卡', icon: 'Calendar' },
  { path: '/caregiver/messages', label: '家属联系', icon: 'ChatDotRound' },
  { path: '/caregiver/announcements', label: '通知公告', icon: 'Bell' },
]

export function getAdminMenu(role) {
  if (role === 'center_admin') return MANAGEMENT_MENU
  if (role === 'admin') return SYSTEM_MENU
  if (role === 'caregiver') return CAREGIVER_MENU
  return []
}
