<template>
  <div class="register-page">
    <div class="register-card">
      <h1 class="register-title">注册</h1>
      <p class="register-desc">注册功能正在开发中，敬请期待...</p>
      <router-link to="/login" class="back-link">返回登录</router-link>
    </div>
  </div>
</template>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #ffffff 0%, #f8fafb 100%);
  padding: 2rem;
}

.register-card {
  background: #ffffff;
  border: 1px solid #e8ecef;
  border-radius: 16px;
  padding: 3rem 2.5rem;
  max-width: 400px;
  width: 100%;
  text-align: center;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.06);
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
  margin-bottom: 2rem;
}

.back-link {
  display: inline-block;
  color: #00b864;
  text-decoration: none;
  font-size: 0.9375rem;
  font-weight: 500;
}

.back-link:hover {
  text-decoration: underline;
}
</style>
