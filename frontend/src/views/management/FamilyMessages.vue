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
        <strong>{{ pendingMessages.length }}</strong>
        <p>待管理者首次回复的留言</p>
      </article>
      <article>
        <span>未读留言</span>
        <strong>{{ unreadMessages.length }}</strong>
        <p>打开留言后会标记已读</p>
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

      <div class="message-filters">
        <el-radio-group v-model="filters.replyStatus" size="small">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="pending">待回复</el-radio-button>
          <el-radio-button label="replied">已回复</el-radio-button>
        </el-radio-group>
        <el-radio-group v-model="filters.readStatus" size="small">
          <el-radio-button label="">全部已读状态</el-radio-button>
          <el-radio-button label="unread">未读</el-radio-button>
          <el-radio-button label="read">已读</el-radio-button>
        </el-radio-group>
        <el-radio-group v-model="filters.category" size="small">
          <el-radio-button label="">全部分类</el-radio-button>
          <el-radio-button label="suggestion">建议</el-radio-button>
          <el-radio-button label="complaint">投诉</el-radio-button>
          <el-radio-button label="special_request">特殊需求</el-radio-button>
          <el-radio-button label="consultation">咨询</el-radio-button>
        </el-radio-group>
      </div>

      <div v-if="messageItems.length" class="message-grid">
        <article v-for="message in messageItems" :key="message.id || message.createTime" class="message-card">
          <div class="message-card__top">
            <div>
              <strong>{{ message.subtitle }}</strong>
              <span>{{ message.timeText }}</span>
            </div>
            <div class="message-tags">
              <el-tag size="small" type="warning">管理者收件</el-tag>
              <el-tag size="small">{{ message.categoryName }}</el-tag>
              <el-tag size="small" :type="message.readStatus === 'unread' ? 'danger' : 'info'">
                {{ message.readStatusText }}
              </el-tag>
            </div>
          </div>
          <p class="message-content">{{ message.content }}</p>
          <div class="ai-draft">
            <span>AI 回复草稿</span>
            <p>{{ message.aiReplyDraft }}</p>
          </div>
          <div class="message-card__footer">
            <el-tag size="small" :type="message.replyStatus === 'replied' ? 'success' : 'warning'">
              {{ message.replyStatusText }}
            </el-tag>
            <el-button
              size="small"
              type="primary"
              plain
              :disabled="!message.id || !message.requiresReply"
              @click="openReply(message)"
            >
              {{ message.requiresReply ? '回复家属' : '已回复' }}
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
      <div v-if="selectedMessage?.aiReplyDraft" class="dialog-ai-draft">
        <span>AI 回复草稿预留</span>
        <p>{{ selectedMessage.aiReplyDraft }}</p>
        <el-button size="small" plain @click="replyContent = selectedMessage.aiReplyDraft">
          使用草稿
        </el-button>
      </div>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replying" @click="submitReply">发送回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/admin/PageHeader.vue'
import {
  getFamilyMessages,
  markManagementFamilyMessageRead,
  replyManagementFamilyMessage,
} from '@/api/management'
import { buildFamilyMessagePreview, filterFamilyMessageInbox } from '@/views/shared/familyMessageViewModel'

const loading = ref(false)
const replying = ref(false)
const replyVisible = ref(false)
const replyContent = ref('')
const selectedMessage = ref(null)
const messages = ref([])
const filters = reactive({
  replyStatus: 'pending',
  readStatus: '',
  category: '',
})

const previewMessages = computed(() => buildFamilyMessagePreview(messages.value, 80))
const messageItems = computed(() => filterFamilyMessageInbox(previewMessages.value, filters))
const pendingMessages = computed(() => previewMessages.value.filter(message => message.replyStatus === 'pending'))
const unreadMessages = computed(() => previewMessages.value.filter(message => message.readStatus === 'unread'))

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

async function openReply(message) {
  selectedMessage.value = message
  replyContent.value = ''
  replyVisible.value = true
  if (message.id && message.readStatus === 'unread') {
    try {
      await markManagementFamilyMessageRead(message.id)
      message.readStatus = 'read'
      message.readStatusText = '已读'
    } catch (error) {
      ElMessage.error(error.response?.data?.msg || error.message || '标记已读失败')
    }
  }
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

.message-filters,
.message-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.message-filters {
  margin: 16px 0 20px;
}

.message-card {
  display: flex;
  min-height: 250px;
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
  margin: 0;
  color: #40534c;
  line-height: 1.8;
}

.message-card__footer {
  align-items: center;
}

.ai-draft,
.dialog-ai-draft {
  padding: 12px 14px;
  border: 1px dashed #bbd5c9;
  border-radius: 14px;
  background: #f6faf8;
}

.ai-draft {
  flex: 1;
}

.ai-draft span,
.dialog-ai-draft span {
  color: #4d7663;
  font-size: 12px;
  font-weight: 700;
}

.ai-draft p,
.dialog-ai-draft p {
  margin: 6px 0 0;
  color: #53645d;
  font-size: 13px;
  line-height: 1.7;
}

.dialog-ai-draft {
  display: grid;
  gap: 10px;
  margin-top: 14px;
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

  .message-card__top,
  .message-card__footer {
    flex-direction: column;
  }
}
</style>
