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
          <span>会话记录</span>
          <span class="history-count">{{ filteredConversations.length }} 个会话</span>
        </div>

        <div class="history-filters">
          <el-radio-group v-model="conversationFilters.readStatus" size="small">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="unread">未读回复</el-radio-button>
            <el-radio-button label="read">已读会话</el-radio-button>
          </el-radio-group>
          <el-radio-group v-model="conversationFilters.replyStatus" size="small">
            <el-radio-button label="">全部状态</el-radio-button>
            <el-radio-button label="pending">待回复</el-radio-button>
            <el-radio-button label="replied">已回复</el-radio-button>
          </el-radio-group>
        </div>

        <div v-if="filteredConversations.length" class="conversation-list">
          <article
            v-for="conversation in filteredConversations"
            :key="conversation.conversationKey || conversation.targetType"
            class="conversation-card"
          >
            <div class="conversation-card__top">
              <div>
                <strong>{{ conversation.targetName }}</strong>
                <span>{{ conversation.counterpartName }} · {{ conversation.latestTimeText }}</span>
              </div>
              <div class="conversation-tags">
                <el-tag v-if="conversation.unreadCount" size="small" type="danger">
                  {{ conversation.unreadCount }} 条未读
                </el-tag>
                <el-tag size="small" :type="conversation.replyStatus === 'replied' ? 'success' : 'warning'">
                  {{ conversation.replyStatusText }}
                </el-tag>
              </div>
            </div>

            <div class="conversation-thread">
              <div
                v-for="item in conversation.messages"
                :key="item.id || item.createTime"
                class="message-bubble"
                :class="{ inbound: item.targetType?.endsWith('_reply'), outbound: !item.targetType?.endsWith('_reply') }"
              >
                <div class="message-bubble__meta">
                  <span>{{ item.directionText }}</span>
                  <small>{{ item.timeText }} · {{ item.readStatusText }}</small>
                </div>
                <p>{{ item.content }}</p>
              </div>
            </div>

            <div v-if="conversation.unreadCount" class="conversation-actions">
              <el-button size="small" plain @click="markConversationRepliesRead(conversation)">
                标记回复已读
              </el-button>
            </div>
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
  markMessageRead,
  sendMessage,
} from '@/api/family'
import {
  buildFamilyMessageConversations,
  canSendMessage,
  filterFamilyConversations,
  messageTargetName,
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
const conversationFilters = reactive({
  readStatus: '',
  replyStatus: '',
})

const canSubmit = computed(() =>
  canSendMessage(selectedElderlyId.value, form.targetType, form.content),
)
const conversations = computed(() => buildFamilyMessageConversations(messages.value))
const filteredConversations = computed(() =>
  filterFamilyConversations(conversations.value, conversationFilters),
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

async function markConversationRepliesRead(conversation) {
  if (!selectedElderlyId.value) {
    return
  }

  const unreadReplies = conversation.messages.filter(item =>
    item.id && item.targetType?.endsWith('_reply') && item.readStatus === 'unread',
  )
  if (!unreadReplies.length) {
    return
  }

  try {
    await Promise.all(unreadReplies.map(item => markMessageRead(selectedElderlyId.value, item.id)))
    ElMessage.success('回复已标记为已读')
    await reloadCurrent()
  } catch (error) {
    ElMessage.error(error.message || '标记已读失败')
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

.history-filters {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px 24px 0;
}

.conversation-list {
  display: grid;
  gap: 16px;
  padding: 22px 24px 26px;
}

.conversation-card {
  display: grid;
  gap: 18px;
  padding: 20px;
  border-radius: 20px;
  background: #f7f8f8;
}

.conversation-card__top,
.conversation-actions {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
}

.conversation-card__top strong {
  display: block;
  color: #171a20;
  font-size: 18px;
}

.conversation-card__top span {
  display: block;
  margin-top: 5px;
  color: #707782;
  font-size: 13px;
}

.conversation-tags {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.conversation-thread {
  display: grid;
  gap: 12px;
}

.message-bubble {
  width: min(82%, 620px);
  padding: 14px 16px;
  border: 1px solid #e8ecef;
  border-radius: 18px;
  background: #ffffff;
}

.message-bubble.inbound {
  justify-self: start;
}

.message-bubble.outbound {
  justify-self: end;
  background: #171a20;
  color: #ffffff;
}

.message-bubble__meta {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 8px;
  color: #6d747d;
  font-size: 12px;
}

.message-bubble.outbound .message-bubble__meta {
  color: rgba(255, 255, 255, 0.72);
}

.message-bubble p {
  margin: 8px 0 0;
  line-height: 1.7;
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

  .conversation-card__top,
  .conversation-actions {
    flex-direction: column;
  }

  .message-bubble {
    width: 100%;
  }
}
</style>
