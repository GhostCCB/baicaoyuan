const ELDERLY_ENTRY_LOGIN_PATH = '/login?redirect=/elderly'

export function getElderlyEntryPath(role) {
  return role === 'elderly' ? '/elderly' : ELDERLY_ENTRY_LOGIN_PATH
}
