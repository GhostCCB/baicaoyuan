const ADMIN_HOME_BY_ROLE = {
  admin: '/admin/system',
  center_admin: '/admin/management',
}

const HOME_BY_ROLE = {
  ...ADMIN_HOME_BY_ROLE,
  caregiver: '/caregiver',
  elderly: '/elderly',
  family: '/family',
}

export function getAdminHome(role) {
  return ADMIN_HOME_BY_ROLE[role] || null
}

export function normalizeAdminPath(path = '') {
  if (/^\/admin\/?$/i.test(path)) {
    return '/admin'
  }

  if (/^\/admin\//i.test(path)) {
    const normalized = path.toLowerCase().replace(/\/+$/, '')
    return normalized || '/admin'
  }

  if (/^\/center(?:\/|$)/i.test(path)) {
    const suffix = path.replace(/^\/center\/?/i, '').toLowerCase().replace(/\/+$/, '')
    return suffix ? `/admin/management/${suffix}` : '/admin/management'
  }

  return path
}

export function getRoleAccessRedirect(path, roles = []) {
  const normalizedPath = normalizeAdminPath(path)
  const role = roles.find(item => ADMIN_HOME_BY_ROLE[item])

  if (!normalizedPath.startsWith('/admin/')) {
    return null
  }

  if (!role) {
    const fallback = roles.map(item => HOME_BY_ROLE[item]).find(Boolean) || '/family'
    return {
      path: fallback,
      query: { denied: '1' },
    }
  }

  const home = getAdminHome(role)
  if (normalizedPath === home || normalizedPath.startsWith(`${home}/`)) {
    return null
  }

  return {
    path: home,
    query: { denied: '1' },
  }
}
