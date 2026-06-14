function getCurrentFullPath(locationLike) {
  const pathname = locationLike?.pathname || '/'
  const search = locationLike?.search || ''
  const hash = locationLike?.hash || ''
  return `${pathname}${search}${hash}`
}

export function buildLoginRedirectUrl(locationLike) {
  const currentPath = getCurrentFullPath(locationLike)

  if (locationLike?.pathname === '/login') {
    return currentPath || '/login'
  }

  return `/login?redirect=${encodeURIComponent(currentPath)}`
}
