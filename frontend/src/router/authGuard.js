const HOME_BY_ROLE = {
  admin: '/admin/system',
  center_admin: '/admin/management',
  caregiver: '/caregiver',
  elderly: '/elderly',
  family: '/family',
}

export function getAuthRedirect(to, isAuthenticated) {
  if (isAuthenticated) {
    return null
  }

  const requiresAuthPrompt = to.matched.some(record => record.meta.requiresAuthPrompt)
  if (requiresAuthPrompt) {
    return {
      path: '/auth-required',
      query: { redirect: to.fullPath },
    }
  }

  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  if (requiresAuth) {
    return {
      path: '/login',
      query: { redirect: to.fullPath },
    }
  }

  return null
}

export function getRequiredRoleRedirect(to, roles = []) {
  const requiredRoles = to.matched
    .flatMap(record => record.meta.roles || [])
    .filter(Boolean)

  if (requiredRoles.length === 0) {
    return null
  }

  if (requiredRoles.some(role => roles.includes(role))) {
    return null
  }

  const fallback = roles.map(role => HOME_BY_ROLE[role]).find(Boolean) || '/family'
  return {
    path: fallback,
    query: { denied: '1' },
  }
}
