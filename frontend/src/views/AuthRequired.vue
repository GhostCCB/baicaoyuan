<template>
  <main class="auth-required-page">
    <AuthPrompt
      title="登录后即可访问"
      description="该功能需要登录后才能查看，您可以先浏览其他公开内容，或点击登录继续访问。"
      login-label="点击登录"
      :login-to="links.loginTo"
      home-label="返回首页"
      :home-to="links.homeTo"
    />
  </main>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import AuthPrompt from '@/components/AuthPrompt.vue'
import { getAuthRequiredLinks } from './authRequiredLinks'

const route = useRoute()

const links = computed(() => getAuthRequiredLinks(route.query.redirect))
</script>

<style scoped>
.auth-required-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  background: linear-gradient(180deg, #ffffff 0%, #f6faf8 100%);
}

.auth-required-page :deep(.auth-prompt-overlay) {
  width: 100%;
}
</style>
