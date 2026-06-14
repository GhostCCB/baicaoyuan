export function getAuthRequiredLinks(redirect) {
  const safeRedirect = typeof redirect === 'string' && redirect.startsWith('/')
    ? redirect
    : '/family'

  return {
    loginTo: {
      path: '/login',
      query: { redirect: safeRedirect },
    },
    homeTo: '/family',
  }
}
