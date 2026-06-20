<template>
  <div class="register-page">
    <div class="register-card">
      <p class="register-eyebrow">Family Account</p>
      <h1 class="register-title">家属账号注册</h1>
      <p class="register-desc">{{ registerRoleNotice }}</p>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="register-form"
        @submit.prevent="submit"
      >
        <el-form-item label="家属账号" prop="username">
          <el-input v-model="form.username" size="large" placeholder="用于登录，例如 family-wang" />
        </el-form-item>

        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" size="large" placeholder="请输入家属真实姓名" />
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" size="large" placeholder="请输入11位手机号" />
        </el-form-item>

        <el-form-item label="邮箱（可选）" prop="email">
          <el-input v-model="form.email" size="large" placeholder="用于后续接收通知，可不填" />
        </el-form-item>

        <el-form-item label="性别（可选）">
          <el-radio-group v-model="form.gender">
            <el-radio-button :label="1">男</el-radio-button>
            <el-radio-button :label="2">女</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="登录密码" prop="password">
          <el-input v-model="form.password" type="password" size="large" show-password placeholder="至少6位" />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" size="large" show-password placeholder="请再次输入密码" />
        </el-form-item>

        <el-alert
          title="注册成功后，请登录家属端；老人绑定需要机构管理者在后台确认。"
          type="info"
          show-icon
          :closable="false"
          class="register-tip"
        />

        <el-button type="primary" size="large" class="register-btn" :loading="loading" @click="submit">
          {{ loading ? '提交中...' : '注册家属账号' }}
        </el-button>
      </el-form>

      <div class="register-actions">
        <router-link to="/login" class="back-link">已有账号，返回登录</router-link>
        <router-link to="/family" class="home-link">返回首页</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'
import { apiErrorMessage } from '@/utils/apiError'
import {
  buildFamilyRegisterPayload,
  registerRoleNotice,
  validateFamilyRegisterForm,
} from './registerViewModel'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  gender: null,
  password: '',
  confirmPassword: '',
})

const rules = {
  username: [{ required: true, message: '请输入家属账号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请再次输入密码', trigger: 'blur' }],
}

async function submit() {
  if (loading.value) return

  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  const validation = validateFamilyRegisterForm(form)
  if (!validation.valid) {
    ElMessage.warning(validation.message)
    return
  }

  loading.value = true
  try {
    await register(buildFamilyRegisterPayload(form))
    ElMessage.success('家属账号注册成功，请登录后联系机构绑定老人')
    router.push('/login')
  } catch (error) {
    ElMessage.error(apiErrorMessage(error, '注册失败，请稍后重试'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    radial-gradient(circle at 15% 20%, rgba(72, 187, 120, 0.12), transparent 32%),
    linear-gradient(180deg, #ffffff 0%, #f8fafb 100%);
  padding: 2rem;
}

.register-card {
  background: #ffffff;
  border: 1px solid #e8ecef;
  border-radius: 24px;
  padding: 2.5rem;
  max-width: 520px;
  width: 100%;
  text-align: left;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.06);
}

.register-eyebrow {
  margin: 0 0 0.5rem;
  color: #00a85a;
  font-size: 0.75rem;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.register-title {
  font-size: 1.75rem;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 0.75rem;
}

.register-desc {
  font-size: 0.9375rem;
  color: #666666;
  line-height: 1.7;
  margin-bottom: 1.5rem;
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
}

.register-tip {
  margin: 0.5rem 0 1rem;
}

.register-btn {
  width: 100%;
  height: 46px;
  border-radius: 999px;
  font-weight: 700;
  background: #00b864;
  border-color: #00b864;
}

.register-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  margin-top: 1.25rem;
}

.back-link {
  color: #00b864;
  text-decoration: none;
  font-size: 0.9375rem;
  font-weight: 500;
}

.home-link {
  color: #667085;
  text-decoration: none;
  font-size: 0.9375rem;
}

.back-link:hover {
  text-decoration: underline;
}

.home-link:hover {
  color: #00b864;
}

@media (max-width: 640px) {
  .register-card {
    padding: 2rem 1.25rem;
  }

  .register-actions {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
