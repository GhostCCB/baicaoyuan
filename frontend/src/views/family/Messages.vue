<template>
  <div class="messages-page">
    <section class="messages-shell" v-loading="loading">
      <header class="messages-hero">
        <p class="eyebrow">Family Contact</p>
        <h1>联系与留言</h1>
        <p>选择已绑定老人后，可以在线联系对应护工，或向机构管理者留言反馈建议与需求。</p>
      </header>

      <section class="messages-grid">
        <aside class="panel elderly-panel">
          <div class="panel-header">
            <span>已绑定老人</span>
          </div>
          <div v-if="elderlyList.length" class="elderly-list">
            <button
              v-for="elderly in elderlyList"
              :key="elderly.id"
              type="button"
              class="elderly-card"
              :class="{ active: elderly.id === selectedElderlyId }"
              @click="selectElderly(elderly.id)"
            >
              <strong>{{ elderly.name }}</strong>
              <span>{{ elderly.relation }} · {{ healthStatusText(elderly.healthStatus) }}</span>
            </button>
          </div>
          <el-empty v-else description="暂无绑定老人" />
        </aside>

        <main class="panel compose-panel">
          <div class="panel-header">
            <span>选择联系对象</span>
            <el-button link type="primary" @click="reloadCurrent">刷新</el-button>
          </div>

          <div v-if="targets.length" class="target-grid">
            <button
              v-for="target in targets"
              :key="target.targetType"
              type="button"
              class="target-card"
              :class="{ active: form.targetType === target.targetType }"
              @click="form.targetType = target.targetType"
            >
              <span>{{ target.targetName || messageTargetName(target.targetType) }}</span>
              <strong>{{ target.receiverName }}</strong>
              <small>{{ target.description }}</small>
            </button>
          </div>
          <el-empty v-else description="当前老人暂无可联系对象" />

          <el-form class="message-form" label-position="top">
            <el-form-item label="留言内容">
              <el-input
                v-model="form.content"
                type="textarea"
                :rows="5"
                maxlength="500"
                show-word-limit
                placeholder="例如：想了解今天的护理情况，或希望增加康复活动安排。"
              />
            </el-form-item>
            <el-button
              class="send-button"
              type="primary"
              round
              :loading="sending"
              :disabled="!canSubmit"
              @click="submitMessage"
            >
              发送留言
            </el-button>
          </el-form>
        </main>
      </section>

      <section class="panel history-panel">
        <div class="panel-header">
          <span>留言记录</span>
          <span class="history-count">{{ messages.length }} 条</span>
        </div>

        <div v-if="messages.length" class="message-list">
          <article v-for="item in messages" :key="item.id || item.createTime" class="message-item">
            <div class="message-item__top">
              <strong>{{ item.targetName || messageTargetName(item.targetType) }}</strong>
              <span>{{ messageTimeText(item.createTime) }}</span>
            </div>
            <p class="message-item__meta">
              {{ item.elderlyName }} · {{ messageDirectionText(item) }}
            </p>
            <p class="message-item__content">{{ item.content }}</p>
          </article>
        </div>
        <el-empty v-else description="暂无留言记录" />
      </section>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getMessageTargets,
  getMessages,
  getMyElderly,
  sendMessage,
} from '@/api/family'
import {
  canSendMessage,
  messageDirectionText,
  messageTargetName,
  messageTimeText,
} from './familyMessagesViewModel'

const loading = ref(false)
const sending = ref(false)
const elderlyList = ref([])
const targets = ref([])
const messages = ref([])
const selectedElderlyId = ref(null)
const form = reactive({
  targetType: '',
  content: '',
})

const canSubmit = computed(() =>
  canSendMessage(selectedElderlyId.value, form.targetType, form.content),
)

onMounted(loadInitialData)

async function loadInitialData() {
  loading.value = true
  try {
    const res = await getMyElderly()
    elderlyList.value = Array.isArray(res.data) ? res.data : []
    selectedElderlyId.value = elderlyList.value[0]?.id ?? null
    if (selectedElderlyId.value) {
      await reloadCurrent()
    }
  } catch (error) {
    ElMessage.error(error.message || '联系信息加载失败')
  } finally {
    loading.value = false
  }
}

async function selectElderly(elderlyId) {
  if (elderlyId === selectedElderlyId.value) {
    return
  }
  selectedElderlyId.value = elderlyId
  form.targetType = ''
  form.content = ''
  await reloadCurrent()
}

async function reloadCurrent() {
  if (!selectedElderlyId.value) {
    targets.value = []
    messages.value = []
    return
  }

  try {
    const [targetRes, messageRes] = await Promise.all([
      getMessageTargets(selectedElderlyId.value),
      getMessages(selectedElderlyId.value),
    ])
    targets.value = Array.isArray(targetRes.data) ? targetRes.data : []
    messages.value = Array.isArray(messageRes.data) ? messageRes.data : []
    const hasSelectedTarget = targets.value.some(target => target.targetType === form.targetType)
    if (!hasSelectedTarget) {
      form.targetType = targets.value[0]?.targetType || ''
    }
  } catch (error) {
    ElMessage.error(error.message || '留言数据加载失败')
  }
}

async function submitMessage() {
  if (!canSubmit.value) {
    return
  }

  sending.value = true
  try {
    await sendMessage(selectedElderlyId.value, {
      targetType: form.targetType,
      content: form.content,
    })
    ElMessage.success('留言已发送')
    form.content = ''
    await reloadCurrent()
  } catch (error) {
    ElMessage.error(error.message || '留言发送失败')
  } finally {
    sending.value = false
  }
}

function healthStatusText(status) {
  const mapping = {
    normal: '状态平稳',
    attention: '需要关注',
    warning: '重点关注',
  }
  return mapping[status] || '待评估'
}
</script>

<style scoped>
.messages-page {
  min-height: 100vh;
  background: #ffffff;
}

.messages-shell {
  width: min(1120px, calc(100% - 48px));
  margin: 0 auto;
  padding: 104px 0 88px;
}

.messages-hero {
  margin-bottom: 36px;
}

.eyebrow {
  margin: 0 0 12px;
  color: #7a7a7a;
  font-size: 12px;
  letter-spacing: 0.22em;
  text-transform: uppercase;
}

.messages-hero h1 {
  margin: 0;
  color: #171a20;
  font-size: clamp(36px, 5vw, 56px);
  letter-spacing: -0.03em;
}

.messages-hero p {
  max-width: 680px;
  margin: 16px 0 0;
  color: #5f6672;
  font-size: 17px;
  line-height: 1.8;
}

.messages-grid {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 22px;
}

.panel {
  border: 1px solid #e6e8eb;
  border-radius: 28px;
  background: #ffffff;
  box-shadow: 0 18px 40px rgba(23, 26, 32, 0.05);
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 22px 24px;
  border-bottom: 1px solid #eef0f2;
  color: #171a20;
  font-weight: 700;
}

.elderly-list {
  display: grid;
  gap: 12px;
  padding: 18px;
}

.elderly-card,
.target-card {
  width: 100%;
  border: 1px solid #edf0f2;
  border-radius: 18px;
  background: #fbfbfb;
  color: #171a20;
  text-align: left;
  cursor: pointer;
  transition: transform 0.2s ease, border-color 0.2s ease, background 0.2s ease;
}

.elderly-card {
  display: grid;
  gap: 8px;
  padding: 18px;
}

.elderly-card strong {
  font-size: 20px;
}

.elderly-card span {
  color: #6b7280;
  font-size: 14px;
}

.elderly-card:hover,
.target-card:hover {
  transform: translateY(-2px);
  border-color: #171a20;
}

.elderly-card.active,
.target-card.active {
  border-color: #171a20;
  background: #171a20;
  color: #ffffff;
}

.elderly-card.active span,
.target-card.active small {
  color: rgba(255, 255, 255, 0.74);
}

.compose-panel {
  padding-bottom: 24px;
}

.target-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  padding: 22px 24px 0;
}

.target-card {
  display: grid;
  gap: 8px;
  min-height: 142px;
  padding: 20px;
}

.target-card span {
  color: inherit;
  font-size: 13px;
  opacity: 0.75;
}

.target-card strong {
  font-size: 24px;
}

.target-card small {
  color: #6b7280;
  font-size: 13px;
  line-height: 1.6;
}

.message-form {
  padding: 22px 24px 0;
}

.send-button {
  min-width: 132px;
  min-height: 44px;
  border: 0;
  background: #171a20;
  font-weight: 700;
}

.history-panel {
  margin-top: 24px;
}

.history-count {
  color: #7a7a7a;
  font-size: 13px;
  font-weight: 500;
}

.message-list {
  display: grid;
  gap: 14px;
  padding: 22px 24px 26px;
}

.message-item {
  padding: 18px 20px;
  border-radius: 18px;
  background: #f7f8f8;
}

.message-item__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.message-item__top strong {
  color: #171a20;
}

.message-item__top span,
.message-item__meta {
  color: #7a7f87;
  font-size: 13px;
}

.message-item__meta {
  margin: 8px 0 0;
}

.message-item__content {
  margin: 12px 0 0;
  color: #3f4650;
  line-height: 1.8;
}

@media (max-width: 900px) {
  .messages-shell {
    width: calc(100% - 32px);
    padding: 88px 0 64px;
  }

  .messages-grid,
  .target-grid {
    grid-template-columns: 1fr;
  }
}
</style>
