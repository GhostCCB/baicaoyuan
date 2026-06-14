<template>
  <div class="companion-page">
    <section class="companion-hero">
      <p class="eyebrow">AI 陪伴预留</p>
      <h1>想聊聊天吗？</h1>
      <p>后续接入 AI 后，这里可以陪老人聊天、读新闻、提醒活动和用药。现在先保留页面框架与交互位置。</p>
    </section>

    <section class="companion-panel">
      <div class="chat-card">
        <div v-for="item in demoMessages" :key="item.text" class="message" :class="item.role">
          <span>{{ item.name }}</span>
          <p>{{ item.text }}</p>
        </div>
      </div>

      <div class="quick-actions">
        <button type="button" @click="selectPrompt('今天有什么活动？')">今天有什么活动？</button>
        <button type="button" @click="selectPrompt('帮我读一下健康建议')">读健康建议</button>
        <button type="button" @click="selectPrompt('我想联系护工')">联系护工</button>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const demoMessages = ref([
  { role: 'assistant', name: '百草园助手', text: '您好，我在这里陪您。以后我可以帮您读页面、提醒活动，也可以和您聊天。' },
  { role: 'user', name: '我', text: '今天下午有什么活动？' },
  { role: 'assistant', name: '百草园助手', text: '下午有太极和书法活动。行动不便时，可以请护工协助参加。' },
])

function selectPrompt(prompt) {
  ElMessage.info(`AI 接口预留：${prompt}`)
}
</script>

<style scoped>
.companion-page {
  display: grid;
  gap: 28px;
}

.companion-hero,
.companion-panel {
  border-radius: 28px;
  background: #ffffff;
  box-shadow: 0 16px 36px rgba(31, 122, 77, 0.08);
}

.companion-hero {
  padding: clamp(28px, 5vw, 48px);
}

.eyebrow {
  margin: 0 0 10px;
  color: #1f7a4d;
  font-weight: 900;
  letter-spacing: 0.16em;
}

.companion-hero h1 {
  margin: 0;
  font-size: clamp(2.4rem, 6vw, 4.4rem);
  line-height: 1.05;
}

.companion-hero p {
  max-width: 760px;
  color: #52615b;
  line-height: 1.8;
}

.companion-panel {
  display: grid;
  gap: 22px;
  padding: 26px;
}

.chat-card {
  display: grid;
  gap: 16px;
}

.message {
  width: min(760px, 100%);
  padding: 18px 20px;
  border-radius: 22px;
  background: #f2f7f3;
}

.message.user {
  justify-self: end;
  background: #1f7a4d;
  color: #ffffff;
}

.message span {
  display: block;
  margin-bottom: 8px;
  font-weight: 900;
}

.message p {
  margin: 0;
  line-height: 1.7;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 14px;
}

.quick-actions button {
  min-height: 60px;
  border: 2px solid #dce8df;
  border-radius: 18px;
  background: #ffffff;
  color: #17372f;
  font: inherit;
  font-weight: 900;
  cursor: pointer;
}
</style>
