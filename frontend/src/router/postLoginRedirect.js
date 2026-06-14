import { getAdminHome, getRoleAccessRedirect, normalizeAdminPath } from './adminAccess.js'

const HOME_BY_ROLE = {
  admin: '/admin/system',
  center_admin: '/admin/management',
  caregiver: '/caregiver',
  elderly: '/elderly',
  family: '/family',
}

const PORTAL_PREFIX_BY_ROLE = {
  caregiver: '/caregiver',
  elderly: '/elderly',
  family: '/family',
}

const NON_REDIRECT_PATHS = new Set([
  '/login',
  '/register',
  '/auth-required',
  '/notFound',
])

export function getRoleHome(role) {
  return getAdminHome(role) || HOME_BY_ROLE[role] || '/family'
}

export function resolveLoginRole(userInfo, selectedRole) {
  return userInfo?.role || userInfo?.roleType || userInfo?.role_type || selectedRole || ''
}

export function resolvePostLoginTarget(redirect, role, roles = role ? [role] : []) {
  const home = getRoleHome(role)
  if (!isInternalRedirect(redirect)) {
    return home
  }

  const normalizedRedirect = normalizeAdminPath(String(redirect))
  const redirectPath = pathOnly(normalizedRedirect)

  if (NON_REDIRECT_PATHS.has(redirectPath)) {
    return home
  }

  if (redirectPath === '/admin') {
    return getAdminHome(role) || home
  }

  const normalizedRoles = Array.isArray(roles) ? roles : (role ? [role] : [])
  const adminRedirect = getRoleAccessRedirect(redirectPath, normalizedRoles)
  if (adminRedirect) {
    return adminRedirect.path
  }

  if (redirectPath.startsWith('/admin/')) {
    return normalizedRedirect
  }

  const rolePrefix = PORTAL_PREFIX_BY_ROLE[role]
  if (redirectPath.startsWith('/family') || redirectPath.startsWith('/caregiver') || redirectPath.startsWith('/elderly')) {
    return rolePrefix && redirectPath.startsWith(rolePrefix) ? normalizedRedirect : home
  }

  return normalizedRedirect
}

function isInternalRedirect(redirect) {
  return typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//')
}

function pathOnly(target) {
  return target.split(/[?#]/)[0]
}
