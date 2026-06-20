import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildFamilyRegisterPayload,
  validateFamilyRegisterForm,
  registerRoleNotice,
} from '../../src/views/registerViewModel.js'

test('validateFamilyRegisterForm requires family account basics and matching password', () => {
  assert.deepEqual(validateFamilyRegisterForm({
    username: '',
    password: 'family123',
    confirmPassword: 'family123',
    realName: '王小明',
    phone: '13900000001',
  }), { valid: false, message: '请输入家属账号' })

  assert.deepEqual(validateFamilyRegisterForm({
    username: 'new-family',
    password: 'family123',
    confirmPassword: 'family321',
    realName: '王小明',
    phone: '13900000001',
  }), { valid: false, message: '两次输入的密码不一致' })

  assert.deepEqual(validateFamilyRegisterForm({
    username: 'new-family',
    password: 'family123',
    confirmPassword: 'family123',
    realName: '王小明',
    phone: '13900000001',
  }), { valid: true, message: '' })
})

test('buildFamilyRegisterPayload trims input and always registers a family role', () => {
  const payload = buildFamilyRegisterPayload({
    username: ' new-family ',
    password: ' family123 ',
    confirmPassword: ' family123 ',
    realName: ' 王小明 ',
    phone: ' 13900000001 ',
    email: ' family@example.com ',
    gender: 1,
    role: 'admin',
  })

  assert.deepEqual(payload, {
    username: 'new-family',
    password: 'family123',
    realName: '王小明',
    phone: '13900000001',
    email: 'family@example.com',
    gender: 1,
    role: 'family',
  })
})

test('registerRoleNotice explains institutional accounts are opened by staff', () => {
  assert.match(registerRoleNotice, /家属/)
  assert.match(registerRoleNotice, /护工/)
  assert.match(registerRoleNotice, /机构/)
})
