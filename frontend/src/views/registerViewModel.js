export const registerRoleNotice = '当前仅开放家属账号自助注册。护工、老人、机构管理者和系统管理员账号请由机构或系统管理员统一开通。'

function text(value) {
  return String(value ?? '').trim()
}

export function validateFamilyRegisterForm(form) {
  const username = text(form?.username)
  const password = text(form?.password)
  const confirmPassword = text(form?.confirmPassword)
  const realName = text(form?.realName)
  const phone = text(form?.phone)
  const email = text(form?.email)

  if (!username) return { valid: false, message: '请输入家属账号' }
  if (!realName) return { valid: false, message: '请输入真实姓名' }
  if (!phone) return { valid: false, message: '请输入联系电话' }
  if (!/^1\d{10}$/.test(phone)) return { valid: false, message: '请输入11位手机号' }
  if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) return { valid: false, message: '请输入正确的邮箱地址' }
  if (!password) return { valid: false, message: '请输入密码' }
  if (password.length < 6) return { valid: false, message: '密码至少需要6位' }
  if (!confirmPassword) return { valid: false, message: '请再次输入密码' }
  if (password !== confirmPassword) return { valid: false, message: '两次输入的密码不一致' }

  return { valid: true, message: '' }
}

export function buildFamilyRegisterPayload(form) {
  return {
    username: text(form?.username),
    password: text(form?.password),
    realName: text(form?.realName),
    phone: text(form?.phone),
    email: text(form?.email),
    gender: form?.gender ?? null,
    role: 'family',
  }
}
