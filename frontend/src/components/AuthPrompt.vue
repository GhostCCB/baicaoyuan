<template>
  <div class="auth-prompt-overlay">
    <div class="auth-prompt-card">
      <div class="auth-prompt-icon">
        <svg width="64" height="64" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
          <circle cx="32" cy="32" r="32" fill="#F0F7F3"/>
          <path d="M32 20C26.477 20 22 24.477 22 30C22 33.18 23.69 35.99 26.24 37.62V42C26.24 43.1 27.14 44 28.24 44H35.76C36.86 44 37.76 43.1 37.76 42V37.62C40.31 35.99 42 33.18 42 30C42 24.477 37.523 20 32 20ZM28.24 38H35.76V42H28.24V38ZM35.55 36H28.45C27.47 36 26.68 35.21 26.68 34.23V30C26.68 27.36 29.04 25 31.68 25C34.32 25 36.68 27.36 37.32 29.77C37.34 29.87 37.35 29.97 37.35 30.07V34.23C37.35 35.21 36.56 36 35.55 36Z" fill="#00B864"/>
        </svg>
      </div>
      <h2 class="auth-prompt-title">{{ title }}</h2>
      <p class="auth-prompt-desc">{{ description }}</p>
      <div class="auth-prompt-actions">
        <router-link :to="loginTo" class="btn-primary">{{ loginLabel }}</router-link>
        <router-link to="/register" class="btn-secondary">注册</router-link>
        <router-link v-if="homeTo" :to="homeTo" class="btn-secondary">{{ homeLabel }}</router-link>
      </div>
      <p class="auth-prompt-hint">登录后可查看完整内容</p>
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    default: '登录后即可访问'
  },
  description: {
    type: String,
    default: '该功能需要登录后才能查看，请先登录您的账号'
  },
  loginLabel: {
    type: String,
    default: '登录'
  },
  loginTo: {
    type: [String, Object],
    default: '/login'
  },
  homeLabel: {
    type: String,
    default: '返回首页'
  },
  homeTo: {
    type: [String, Object],
    default: null
  }
})
</script>

<style scoped>
.auth-prompt-overlay {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: 4rem 2rem;
}

.auth-prompt-card {
  background: #ffffff;
  border: 1px solid #e8ecef;
  border-radius: 16px;
  padding: 3rem 2.5rem;
  max-width: 400px;
  width: 100%;
  text-align: center;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.06);
}

.auth-prompt-icon {
  margin-bottom: 1.5rem;
}

.auth-prompt-title {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 0.75rem;
  letter-spacing: -0.01em;
}

.auth-prompt-desc {
  font-size: 0.9375rem;
  color: #666666;
  line-height: 1.6;
  margin-bottom: 2rem;
}

.auth-prompt-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
  justify-content: center;
  margin-bottom: 1rem;
}

.btn-primary {
  display: inline-block;
  padding: 0.625rem 1.75rem;
  background: #00b864;
  color: #ffffff;
  font-size: 0.9375rem;
  font-weight: 600;
  border-radius: 8px;
  text-decoration: none;
  transition: all 0.2s;
}

.btn-primary:hover {
  background: #00a058;
  transform: translateY(-1px);
}

.btn-secondary {
  display: inline-block;
  padding: 0.625rem 1.75rem;
  background: #ffffff;
  color: #1a1a1a;
  font-size: 0.9375rem;
  font-weight: 600;
  border: 1.5px solid #e0e0e0;
  border-radius: 8px;
  text-decoration: none;
  transition: all 0.2s;
}

.btn-secondary:hover {
  border-color: #00b864;
  color: #00b864;
}

.auth-prompt-hint {
  font-size: 0.8125rem;
  color: #aaaaaa;
}
</style>
