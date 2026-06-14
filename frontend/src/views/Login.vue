<template>
  <div class="login-page">
    <!-- 背景效果 -->
    <div class="login-bg"></div>

    <!-- 角色选择区域 -->
    <div class="login-container">
      <header class="login-header">
        <h1 class="login-title">百草园</h1>
        <p class="login-subtitle">智慧养老 · 温暖相伴</p>
      </header>

      <!-- 角色选择卡片 -->
      <div class="role-cards">
        <div
          v-for="role in roles"
          :key="role.id"
          class="role-card"
          :class="{ active: selectedRole === role.id }"
          @click="selectRole(role)"
        >
          <div class="role-card__icon">
            <el-icon :size="28"><component :is="role.icon" /></el-icon>
          </div>
          <h3 class="role-card__title">{{ role.name }}</h3>
          <p class="role-card__desc">{{ role.description }}</p>
        </div>
      </div>

      <!-- 返回按钮 -->
      <div class="back-home">
        <button class="back-btn" @click="goHome">
          <el-icon :size="16"><ArrowLeft /></el-icon>
          <span>返回首页</span>
        </button>
      </div>
    </div>

    <!-- 登录表单遮罩层 -->
    <transition name="modal">
      <div v-if="selectedRole" class="login-modal-overlay" @click.self="closeModal">
        <div class="login-modal">
          <!-- 关闭按钮 -->
          <button class="modal-close" @click="closeModal">
            <el-icon :size="20"><Close /></el-icon>
          </button>

          <div class="login-form-header">
            <span class="login-form-role">{{ currentRole?.name }}</span>
            <span class="login-form-tip">{{ currentRole?.tip }}</span>
          </div>

          <el-form
            :model="form"
            :rules="rules"
            ref="formRef"
            @submit.prevent="handleLogin"
            class="login-form"
          >
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                :placeholder="currentRole?.usernamePlaceholder"
                size="large"
                prefix-icon="User"
              />
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                :placeholder="currentRole?.passwordPlaceholder"
                size="large"
                prefix-icon="Lock"
                show-password
              />
            </el-form-item>

            <el-form-item prop="captcha">
              <div class="captcha-row">
                <el-input
                  v-model="form.captcha"
                  placeholder="请输入验证码"
                  size="large"
                  maxlength="5"
                  class="captcha-row__input"
                />

                <button
                  type="button"
                  class="captcha-row__preview"
                  :disabled="captchaLoading"
                  @click="refreshCaptcha"
                >
                  <img
                    v-if="captchaImage"
                    :src="captchaImage"
                    alt="验证码"
                    class="captcha-row__image"
                  >
                  <span v-else class="captcha-row__placeholder">
                    {{ captchaLoading ? '加载中' : '点击获取' }}
                  </span>
                </button>
              </div>
            </el-form-item>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="login-btn"
                :loading="loading"
                @click="handleLogin"
              >
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </transition>

    <!-- 底部信息 -->
    <footer class="login-footer">
      <p>让科技传递关爱 · 让守护更有温度</p>
    </footer>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getCaptcha } from '@/api/auth'
import { ElMessage } from 'element-plus'
import { Setting, Monitor, User, UserFilled, Lock, Close, ArrowLeft } from '@element-plus/icons-vue'
import { resolveLoginRole, resolvePostLoginTarget } from '@/router/postLoginRedirect'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 角色定义
const roles = [
  {
    id: 'admin',
    name: '管理员',
    description: '系统管理 · 多中心运营',
    tip: '支持系统管理员和中心管理员账号',
    usernamePlaceholder: '请输入管理员账号',
    passwordPlaceholder: '请输入密码',
    icon: Setting,
    route: '/admin',
  },
  {
    id: 'caregiver',
    name: '护工',
    description: '工作台 · 监控任务',
    tip: '护工专属工作入口',
    usernamePlaceholder: '请输入工号',
    passwordPlaceholder: '请输入密码',
    icon: Monitor,
    route: '/caregiver',
  },
  {
    id: 'elderly',
    name: '老人',
    description: '大字模式 · 语音辅助',
    tip: '老人专属适老化入口，可由护工协助登录',
    usernamePlaceholder: '请输入老人账号',
    passwordPlaceholder: '请输入密码',
    icon: UserFilled,
    route: '/elderly',
  },
  {
    id: 'family',
    name: '家属',
    description: '活动 · 健康 · 报告',
    tip: '查看家人动态，了解健康状态',
    usernamePlaceholder: '请输入家属账号',
    passwordPlaceholder: '请输入密码',
    icon: User,
    route: '/family',
  },
]

const selectedRole = ref(null)
const loading = ref(false)
const captchaLoading = ref(false)
const captchaImage = ref('')
const formRef = ref(null)

const form = reactive({
  username: '',
  password: '',
  captcha: '',
  captchaId: '',
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captcha: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
}

const currentRole = computed(() => roles.find(r => r.id === selectedRole.value))

function selectRole(role) {
  selectedRole.value = role.id
  form.username = ''
  form.password = ''
  form.captcha = ''
  refreshCaptcha()
}

function closeModal() {
  selectedRole.value = null
  captchaImage.value = ''
}

function goHome() {
  router.push('/')
}

async function handleLogin() {
  if (!formRef.value) {
    console.error('表单引用不存在')
    ElMessage.error('表单初始化失败，请刷新页面')
    return
  }

  try {
    await formRef.value.validate()
  } catch (e) {
    console.log('表单验证失败')
    return
  }

  loading.value = true
  console.log('开始登录:', form.username)

  try {
    const res = await userStore.login(form.username, form.password, form.captcha, form.captchaId)
    console.log('登录响应:', res)
    console.log('用户信息:', userStore.userInfo)
    console.log('用户角色:', userStore.userInfo?.role)

    const selectedLoginRole = selectedRole.value
    const loginUserInfo = res.data?.userInfo || userStore.userInfo
    const loginRole = resolveLoginRole(loginUserInfo, selectedLoginRole)
    const loginRoles = Array.isArray(res.data?.roles)
      ? res.data.roles
      : (Array.isArray(userStore.roles) ? userStore.roles : (loginRole ? [loginRole] : []))
    const targetPath = resolvePostLoginTarget(route.query.redirect, loginRole, loginRoles)

    // 使用不同类型的弹窗提示成功
    ElMessage({
      message: '登录成功！正在跳转...',
      type: 'success',
      duration: 2000,
      grouping: true,
    })

    // 关闭登录弹窗
    closeModal()

    console.log('准备跳转，角色:', loginRole, '目标:', targetPath)
    await router.replace(targetPath)
  } catch (error) {
    console.error('登录失败:', error)
    // 提取错误信息
    let errorMsg = '登录失败，请检查账号密码'
    if (error.response?.data?.msg) {
      errorMsg = error.response.data.msg
    } else if (error.response?.data?.message) {
      errorMsg = error.response.data.message
    } else if (error.message) {
      errorMsg = error.message
    }

    // 使用弹窗组件显示错误
    ElMessage.error({
      message: errorMsg,
      duration: 3000,
      showClose: true,
    })
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

async function refreshCaptcha() {
  captchaLoading.value = true
  try {
    const res = await getCaptcha()
    form.captcha = ''
    form.captchaId = res.data.captchaId
    captchaImage.value = res.data.imageBase64
  } catch (error) {
    captchaImage.value = ''
    form.captchaId = ''
    ElMessage.error(error.message || '验证码加载失败')
  } finally {
    captchaLoading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f8fafb;
  position: relative;
  overflow: hidden;
}

/* 背景渐变效果 */
.login-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, #ffffff 0%, #f0f4f8 50%, #ffffff 100%);
  z-index: 0;
}

/* 装饰圆形 */
.login-bg::before,
.login-bg::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(0, 180, 100, 0.08) 0%, rgba(0, 150, 80, 0.03) 100%);
}

.login-bg::before {
  width: 500px;
  height: 500px;
  top: -150px;
  right: -100px;
}

.login-bg::after {
  width: 400px;
  height: 400px;
  bottom: -100px;
  left: -100px;
}

.login-container {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 900px;
  padding: 40px 24px;
}

/* 头部 */
.login-header {
  text-align: center;
  margin-bottom: 48px;
}

.login-title {
  font-family: 'TDS', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 56px;
  font-weight: 700;
  color: #1a1a1a;
  letter-spacing: -0.02em;
  margin: 0 0 12px 0;
  text-transform: uppercase;
}

.login-subtitle {
  font-size: 18px;
  font-weight: 400;
  color: #666666;
  margin: 0;
  letter-spacing: 0.15em;
}

/* 角色卡片 */
.role-cards {
  display: flex;
  justify-content: center;
  gap: 24px;
}

.role-card {
  flex: 1;
  max-width: 260px;
  background: #ffffff;
  border: 1px solid #e8ecef;
  border-radius: 16px;
  padding: 32px 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.role-card:hover {
  border-color: #00b864;
  box-shadow: 0 8px 24px rgba(0, 184, 100, 0.12);
  transform: translateY(-4px);
}

.role-card.active {
  border-color: #00b864;
  background: linear-gradient(180deg, #f0fff4 0%, #ffffff 100%);
  box-shadow: 0 8px 32px rgba(0, 184, 100, 0.15);
}

.role-card__icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0fff4 0%, #e8f8ed 100%);
  border-radius: 50%;
  font-size: 28px;
  color: #00b864;
}

.role-card__icon :deep(svg) {
  width: 28px;
  height: 28px;
}

.role-card__title {
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 8px 0;
}

.role-card__desc {
  font-size: 14px;
  color: #888888;
  margin: 0;
  line-height: 1.5;
}

/* 返回按钮 */
.back-home {
  display: flex;
  justify-content: center;
  margin-top: 48px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: #ffffff;
  border: 1px solid #e8ecef;
  border-radius: 8px;
  color: #666666;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.back-btn:hover {
  background: #f8fafb;
  border-color: #00b864;
  color: #00b864;
}

/* 登录表单遮罩层 */
.login-modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.login-modal {
  position: relative;
  width: 100%;
  max-width: 400px;
  padding: 40px 32px;
  background: #ffffff;
  border: 1px solid #e8ecef;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
}

.modal-close {
  position: absolute;
  top: 16px;
  right: 16px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8fafb;
  border: none;
  border-radius: 50%;
  color: #888888;
  cursor: pointer;
  transition: all 0.2s ease;
}

.modal-close:hover {
  background: #f0f4f8;
  color: #1a1a1a;
}

.login-form-header {
  text-align: center;
  margin-bottom: 24px;
}

.login-form-role {
  display: block;
  font-size: 24px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.login-form-tip {
  font-size: 14px;
  color: #888888;
}

.login-form {
  margin-top: 0;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.login-form :deep(.el-input__wrapper) {
  background: #f8fafb;
  border: 1px solid #e8ecef;
  border-radius: 8px;
  box-shadow: none;
  padding: 4px 16px;
}

.login-form :deep(.el-input__wrapper:hover) {
  border-color: #00b864;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  border-color: #00b864;
  background: #ffffff;
}

.login-form :deep(.el-input__inner) {
  color: #1a1a1a;
  height: 40px;
}

.login-form :deep(.el-input__inner::placeholder) {
  color: #aaaaaa;
}

.login-form :deep(.el-input__prefix .el-icon) {
  color: #888888;
}

.captcha-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 118px;
  gap: 12px;
  width: 100%;
}

.captcha-row__input {
  min-width: 0;
}

.captcha-row__preview {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 52px;
  padding: 0;
  border: 1px solid #e8ecef;
  border-radius: 10px;
  background: linear-gradient(180deg, #ffffff 0%, #f7fbf8 100%);
  cursor: pointer;
  overflow: hidden;
  transition: border-color 0.2s ease, transform 0.2s ease, box-shadow 0.2s ease;
}

.captcha-row__preview:hover {
  border-color: #00b864;
  box-shadow: 0 8px 18px rgba(0, 184, 100, 0.12);
  transform: translateY(-1px);
}

.captcha-row__preview:disabled {
  cursor: wait;
  transform: none;
  box-shadow: none;
}

.captcha-row__image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.captcha-row__placeholder {
  color: #7d8b86;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.08em;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: #00b864;
  color: #ffffff;
  border: none;
  border-radius: 8px;
  letter-spacing: 0.1em;
  transition: all 0.3s ease;
}

.login-btn:hover {
  background: #00a058;
  transform: translateY(-1px);
}

.login-btn:active {
  transform: translateY(0);
}

/* 底部 */
.login-footer {
  position: absolute;
  bottom: 24px;
  left: 0;
  right: 0;
  text-align: center;
}

.login-footer p {
  font-size: 12px;
  color: #aaaaaa;
  margin: 0;
  letter-spacing: 0.1em;
}

/* 模态框过渡动画 */
.modal-enter-active,
.modal-leave-active {
  transition: all 0.3s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-from .login-modal,
.modal-leave-to .login-modal {
  transform: scale(0.95) translateY(20px);
}

.modal-enter-active .login-modal,
.modal-leave-active .login-modal {
  transition: all 0.3s ease;
}

/* 响应式 */
@media (max-width: 768px) {
  .login-title {
    font-size: 40px;
  }

  .role-cards {
    flex-direction: column;
    align-items: center;
  }

  .role-card {
    max-width: 100%;
    width: 100%;
  }
}

@media (max-width: 480px) {
  .login-container {
    padding: 24px 16px;
  }

  .login-title {
    font-size: 32px;
  }

  .login-subtitle {
    font-size: 14px;
  }

  .role-card {
    padding: 24px 16px;
  }

  .role-card__icon {
    width: 48px;
    height: 48px;
    font-size: 24px;
  }

  .role-card__title {
    font-size: 18px;
  }

  .login-form-role {
    font-size: 20px;
  }

  .login-modal {
    padding: 32px 24px;
  }

  .captcha-row {
    grid-template-columns: 1fr;
  }
}
</style>
