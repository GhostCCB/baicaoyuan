<template>
  <div v-loading="loading" class="contact-page">
    <section class="page-hero">
      <p class="eyebrow">联系护工</p>
      <h1>需要帮助时，请直接告诉护工</h1>
      <p>一般需求可以留言，紧急情况请使用红色求助按钮。系统会把求助记录为护工任务。</p>
    </section>

    <section class="sos-card">
      <button type="button" class="sos-button" @click="showSOSDialog = true">
        <strong>紧急求助</strong>
        <span>点击后通知护工</span>
      </button>
      <p>请在跌倒、胸闷、头晕或突发不适时使用。</p>
    </section>

    <section class="content-grid">
      <article class="caregiver-card">
        <p class="eyebrow">我的护工</p>
        <h2>{{ caregiver.name || '待确认' }}</h2>
        <p>电话：{{ caregiver.phone || '请联系服务台' }}</p>
        <p>值班：{{ caregiverAvailabilityText(caregiver) }}</p>
      </article>

      <article class="message-card">
        <p class="eyebrow">给护工留言</p>
        <h2>写下需要帮助的事情</h2>
        <el-input
          v-model="messageContent"
          type="textarea"
          :rows="5"
          maxlength="500"
          show-word-limit
          placeholder="例如：午饭后想去花园散步，请护工帮我安排。"
        />
        <button type="button" :disabled="sendingMessage" @click="sendMessage">
          {{ sendingMessage ? '正在发送...' : '发送给护工' }}
        </button>
      </article>
    </section>

    <section class="history-card">
      <div class="history-card__header">
        <div>
          <p class="eyebrow">消息记录</p>
          <h2>最近留言</h2>
        </div>
        <button type="button" @click="loadMessages">刷新</button>
      </div>
      <div v-if="messages.length" class="message-list">
        <article v-for="message in messages" :key="message.id || message.createTime" class="message-row">
          <div>
            <strong>{{ message.receiverName || '护工' }}</strong>
            <span>{{ message.content }}</span>
          </div>
          <small>{{ messageStatusText(message.status) }} · {{ messageTimeText(message.createTime) }}</small>
        </article>
      </div>
      <el-empty v-else description="暂无留言记录" />
    </section>

    <el-dialog v-model="showSOSDialog" title="紧急求助" width="90%" center>
      <div class="sos-dialog">
        <p>请选择最接近的情况，护工会收到任务提醒。</p>
        <button
          v-for="option in sosOptions"
          :key="option.type"
          type="button"
          class="sos-option"
          :disabled="sendingSOS"
          @click="sendSos(option)"
        >
          <strong>{{ option.label }}</strong>
          <span>{{ option.description }}</span>
        </button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyCaregiver, getMyMessages, sendCaregiverMessage, sendSOS } from '@/api/elderly'
import {
  caregiverAvailabilityText,
  messageStatusText,
  messageTimeText,
} from './elderlyViewModel'

const loading = ref(false)
const sendingMessage = ref(false)
const sendingSOS = ref(false)
const showSOSDialog = ref(false)
const messageContent = ref('')
const caregiver = ref({})
const messages = ref([])

const sosOptions = [
  { type: 'fall', label: '我摔倒了', description: '需要护工尽快到场协助。' },
  { type: 'pain', label: '身体不舒服', description: '胸闷、头晕、疼痛或发热。' },
  { type: 'daily', label: '需要日常帮助', description: '如行动协助、取物或其他照护。' },
]

onMounted(loadContact)

async function loadContact() {
  loading.value = true
  try {
    const [caregiverRes, messagesRes] = await Promise.all([
      getMyCaregiver(),
      getMyMessages(),
    ])
    caregiver.value = caregiverRes.data || {}
    messages.value = messagesRes.data || []
  } catch (error) {
    ElMessage.error(error.message || '联系信息加载失败')
  } finally {
    loading.value = false
  }
}

async function loadMessages() {
  try {
    const res = await getMyMessages()
    messages.value = res.data || []
  } catch (error) {
    ElMessage.error(error.message || '消息记录加载失败')
  }
}

async function sendMessage() {
  const content = messageContent.value.trim()
  if (!content) {
    ElMessage.warning('请先输入要告诉护工的内容')
    return
  }

  sendingMessage.value = true
  try {
    await sendCaregiverMessage(content)
    ElMessage.success('消息已发送给护工')
    messageContent.value = ''
    await loadMessages()
  } catch (error) {
    ElMessage.error(error.message || '消息发送失败')
  } finally {
    sendingMessage.value = false
  }
}

async function sendSos(option) {
  sendingSOS.value = true
  try {
    const res = await sendSOS(option.type, option.description)
    ElMessage.success(res.data?.message || '已通知护工')
    showSOSDialog.value = false
  } catch (error) {
    ElMessage.error(error.message || '求助发送失败')
  } finally {
    sendingSOS.value = false
  }
}
</script>

<style scoped>
.contact-page {
  display: grid;
  gap: 24px;
}

.page-hero,
.sos-card,
.caregiver-card,
.message-card,
.history-card {
  border-radius: 28px;
  background: #ffffff;
  box-shadow: 0 16px 36px rgba(31, 122, 77, 0.08);
}

.page-hero,
.sos-card,
.caregiver-card,
.message-card,
.history-card {
  padding: clamp(26px, 5vw, 46px);
}

.eyebrow {
  margin: 0 0 10px;
  color: #1f7a4d;
  font-weight: 900;
  letter-spacing: 0.14em;
}

.page-hero h1,
.caregiver-card h2,
.message-card h2,
.history-card h2 {
  margin: 0;
  color: #172622;
}

.page-hero h1 {
  font-size: clamp(2.3rem, 6vw, 4rem);
}

.page-hero p,
.sos-card p,
.caregiver-card p,
.message-row span,
.message-row small,
.sos-dialog p,
.sos-option span {
  color: #52615b;
  line-height: 1.8;
}

.sos-card {
  display: grid;
  justify-items: center;
  gap: 18px;
  text-align: center;
}

.sos-button {
  display: grid;
  place-items: center;
  width: min(280px, 80vw);
  min-height: 160px;
  border: 0;
  border-radius: 36px;
  background: #c61b1b;
  color: #ffffff;
  font: inherit;
  cursor: pointer;
}

.sos-button strong {
  font-size: 2em;
}

.sos-button span {
  margin-top: 6px;
  font-weight: 900;
}

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 0.8fr) minmax(0, 1.2fr);
  gap: 18px;
}

.caregiver-card,
.message-card {
  display: grid;
  gap: 14px;
}

.message-card button,
.history-card__header button,
.sos-option {
  min-height: 54px;
  border: 0;
  border-radius: 18px;
  background: #1f7a4d;
  color: #ffffff;
  font: inherit;
  font-weight: 900;
  cursor: pointer;
}

.message-card button:disabled,
.sos-option:disabled {
  cursor: not-allowed;
  background: #a9b8af;
}

.history-card__header {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
}

.history-card__header button {
  padding: 0 20px;
}

.message-list,
.sos-dialog {
  display: grid;
  gap: 14px;
  margin-top: 18px;
}

.message-row {
  display: grid;
  gap: 8px;
  border-radius: 20px;
  background: #f7faf8;
  padding: 18px;
}

.message-row div {
  display: grid;
  gap: 6px;
}

.message-row strong {
  color: #172622;
}

.sos-option {
  display: grid;
  gap: 4px;
  padding: 18px;
  text-align: left;
}

.sos-option span {
  color: rgba(255, 255, 255, 0.9);
}

@media (max-width: 760px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .history-card__header {
    flex-direction: column;
  }
}
</style>
