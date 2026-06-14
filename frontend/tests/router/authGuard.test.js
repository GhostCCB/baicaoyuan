import test from 'node:test'
import assert from 'node:assert/strict'

import { getAuthRedirect, getRequiredRoleRedirect } from '../../src/router/authGuard.js'
import { getAuthRequiredLinks } from '../../src/views/authRequiredLinks.js'

function createRoute(fullPath, meta = {}) {
  return {
    fullPath,
    matched: [{ meta }],
  }
}

test('redirects an unauthenticated prompt-protected route to the reminder page', () => {
  const to = createRoute('/family/health/heart', { requiresAuthPrompt: true })

  assert.deepEqual(getAuthRedirect(to, false), {
    path: '/auth-required',
    query: { redirect: '/family/health/heart' },
  })
})

test('allows an authenticated user to visit a prompt-protected route', () => {
  const to = createRoute('/family/report', { requiresAuthPrompt: true })

  assert.equal(getAuthRedirect(to, true), null)
})

test('keeps the family health overview public', () => {
  const to = createRoute('/family/health')

  assert.equal(getAuthRedirect(to, false), null)
})

test('keeps direct-auth routes redirecting to login', () => {
  const to = createRoute('/family/profile', { requiresAuth: true })

  assert.deepEqual(getAuthRedirect(to, false), {
    path: '/login',
    query: { redirect: '/family/profile' },
  })
})

test('redirects authenticated users away from routes outside their role', () => {
  const to = createRoute('/caregiver', { roles: ['caregiver'] })

  assert.deepEqual(getRequiredRoleRedirect(to, ['family']), {
    path: '/family',
    query: { denied: '1' },
  })
})

test('redirects elderly users back to the elderly workspace from other role areas', () => {
  const to = createRoute('/family/profile', { roles: ['family'] })

  assert.deepEqual(getRequiredRoleRedirect(to, ['elderly']), {
    path: '/elderly',
    query: { denied: '1' },
  })
})

test('allows authenticated users to open routes matching their role', () => {
  const to = createRoute('/caregiver/tasks', { roles: ['caregiver'] })

  assert.equal(getRequiredRoleRedirect(to, ['caregiver']), null)
})

test('the reminder page provides login continuation and a family home link', () => {
  assert.deepEqual(getAuthRequiredLinks('/family/report'), {
    loginTo: {
      path: '/login',
      query: { redirect: '/family/report' },
    },
    homeTo: '/family',
  })
})
