import test from 'node:test'
import assert from 'node:assert/strict'

import { buildLoginRedirectUrl } from '../../src/utils/authRedirect.js'

test('builds a login redirect that preserves the current path, query, and hash', () => {
  const loginUrl = buildLoginRedirectUrl({
    pathname: '/admin/system/users',
    search: '?page=2&keyword=zhang',
    hash: '#table',
  })

  assert.equal(
    loginUrl,
    '/login?redirect=%2Fadmin%2Fsystem%2Fusers%3Fpage%3D2%26keyword%3Dzhang%23table',
  )
})

test('keeps the current login redirect query when already on the login page', () => {
  const loginUrl = buildLoginRedirectUrl({
    pathname: '/login',
    search: '?redirect=%2Ffamily%2Fprofile',
    hash: '',
  })

  assert.equal(loginUrl, '/login?redirect=%2Ffamily%2Fprofile')
})
