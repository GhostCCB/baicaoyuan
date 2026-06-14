<template>
  <div class="admin-page family-messages-page" v-loading="loading">
    <PageHeader
      eyebrow="Family Feedback"
      title="家属留言"
      description="集中处理家属发给管理层的服务建议、特殊需求和投诉反馈，回复会同步回家属端消息记录。"
    >
      <template #actions>
        <el-button :loading="loading" @click="loadMessages">刷新留言</el-button>
      </template>
    </PageHeader>

    <section class="message-overview">
      <article>
        <span>当前留言</span>
        <strong>{{ messages.length }}</strong>
        <p>来自绑定老人家属的管理层留言</p>
      </article>
      <article>
        <span>处理建议</span>
        <strong>24h</strong>
        <p>建议在一个工作日内完成首次回复</p>
      </article>
      <article>
        <span>AI 预留</span>
        <strong>Draft</strong>
        <p>后续可接入模型生成回复草稿和诉求分类</p>
      </article>
    </section>

    <section class="admin-panel">
      <div class="admin-panel-header">
        <div>
          <h2 class="admin-panel-title">留言列表</h2>
          <p class="admin-panel-subtitle">回复内容会以“管理者回复”出现在家属端对应老人的消息时间线中。</p>
        </div>
        <el-tag round type="success">{{ messageItems.length }} 条</el-tag>
      </div>

      <div v-if="messageItems.length" class="message-grid">
        <article v-for="message in messageItems" :key="message.id || message.createTime" class="message-card">
          <div class="message-card__top">
            <div>
              <strong>{{ message.subtitle }}</strong>
              <span>{{ message.timeText }}</span>
            </div>
            <el-tag size="small" type="warning">管理者收件</el-tag>
          </div>
          <p class="message-content">{{ message.content }}</p>
          <div class="message-card__footer">
            <span>{{ messageStatusText(message.status) }}</span>
            <el-button size="small" type="primary" plain :disabled="!message.id" @click="openReply(message)">
              回复家属
            </el-button>
          </div>
        </article>
      </div>

      <el-empty v-else-if="!loading" description="暂无家属留言" />
    </section>

    <el-dialog v-model="replyVisible" title="回复家属留言" width="560px">
      <div v-if="selectedMessage" class="reply-context">
        <strong>{{ selectedMessage.subtitle }}</strong>
        <span>{{ selectedMessage.timeText }}</span>
        <p>{{ selectedMessage.content }}</p>
      </div>
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="6"
        maxlength="400"
        show-word-limit
        placeholder="请输入回复内容，例如：收到您的建议，我们会在本周管理例会上讨论并反馈处理结果。"
      />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replying" @click="submitReply">发送回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/admin/PageHeader.vue'
import { getFamilyMessages, replyManagementFamilyMessage } from '@/api/management'
import { buildFamilyMessagePreview } from '@/views/shared/familyMessageViewModel'

const loading = ref(false)
const replying = ref(false)
const replyVisible = ref(false)
const replyContent = ref('')
const selectedMessage = ref(null)
const messages = ref([])

const messageItems = computed(() => buildFamilyMessagePreview(messages.value, 80))

async function loadMessages() {
  loading.value = true
  try {
    const res = await getFamilyMessages()
    messages.value = Array.isArray(res.data) ? res.data : []
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || '家属留言加载失败')
  } finally {
    loading.value = false
  }
}

function openReply(message) {
  selectedMessage.value = message
  replyContent.value = ''
  replyVisible.value = true
}

async function submitReply() {
  if (!selectedMessage.value?.id) {
    ElMessage.warning('无法定位原始留言')
    return
  }
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  replying.value = true
  try {
    await replyManagementFamilyMessage(selectedMessage.value.id, { content: replyContent.value.trim() })
    ElMessage.success('回复已发送')
    replyVisible.value = false
    await loadMessages()
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || '回复发送失败')
  } finally {
    replying.value = false
  }
}

function messageStatusText(status) {
  if (status === 'replied') return '已回复'
  if (status === 'read') return '已读'
  return '待跟进'
}

onMounted(loadMessages)
</script>

<style scoped>
.family-messages-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.message-overview {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.message-overview article {
  padding: 22px;
  border: 1px solid #dfe9e4;
  border-radius: 22px;
  background:
    radial-gradient(circle at top right, rgba(58, 132, 104, .14), transparent 36%),
    #fff;
  box-shadow: 0 16px 36px rgba(23, 45, 38, .06);
}

.message-overview span,
.message-overview p {
  margin: 0;
  color: #70827b;
}

.message-overview span {
  font-size: 12px;
  letter-spacing: .08em;
}

.message-overview strong {
  display: block;
  margin: 8px 0 6px;
  color: #17372f;
  font-size: 32px;
  line-height: 1;
}

.message-overview p {
  font-size: 13px;
}

.message-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.message-card {
  display: flex;
  min-height: 190px;
  flex-direction: column;
  gap: 16px;
  padding: 20px;
  border: 1px solid #e1ebe6;
  border-radius: 20px;
  background: #fbfdfb;
}

.message-card__top,
.message-card__footer {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
}

.message-card__top strong {
  display: block;
  color: #172622;
  font-size: 16px;
}

.message-card__top span,
.message-card__footer span {
  color: #7c8d87;
  font-size: 12px;
}

.message-content {
  flex: 1;
  margin: 0;
  color: #40534c;
  line-height: 1.8;
}

.message-card__footer {
  align-items: center;
}

.reply-context {
  margin-bottom: 16px;
  padding: 16px;
  border-radius: 16px;
  background: #f4f7f5;
}

.reply-context strong,
.reply-context span {
  display: block;
}

.reply-context strong {
  color: #172622;
}

.reply-context span {
  margin-top: 4px;
  color: #7f8f89;
  font-size: 12px;
}

.reply-context p {
  margin: 10px 0 0;
  color: #4d5f58;
  line-height: 1.7;
}

@media (max-width: 1100px) {
  .message-overview,
  .message-grid {
    grid-template-columns: 1fr;
  }
}
</style>
