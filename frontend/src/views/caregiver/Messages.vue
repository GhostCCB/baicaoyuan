<template>
  <div class="caregiver-page" v-loading="loading">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Family Inbox</p>
        <h1>家属联系</h1>
      </div>
      <el-button type="primary" plain @click="loadMessages">刷新消息</el-button>
    </div>

    <section class="message-summary">
      <div>
        <p>待跟进咨询</p>
        <strong>{{ pendingMessages.length }}</strong>
      </div>
      <span>这里集中展示绑定老人家属发给当前护工的咨询、建议与照护需求，未读 {{ unreadMessages.length }} 条。</span>
    </section>

    <section class="message-filters">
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
    </section>

    <div v-if="messageItems.length" class="message-list">
      <article v-for="message in messageItems" :key="message.id || message.createTime" class="message-card">
        <div class="message-meta">
          <div>
            <strong>{{ message.subtitle }}</strong>
            <span>{{ message.timeText }}</span>
          </div>
          <div class="message-tags">
            <el-tag size="small" type="success">护工收件</el-tag>
            <el-tag size="small" :type="message.readStatus === 'unread' ? 'danger' : 'info'">
              {{ message.readStatusText }}
            </el-tag>
            <el-tag size="small" :type="message.replyStatus === 'replied' ? 'success' : 'warning'">
              {{ message.replyStatusText }}
            </el-tag>
          </div>
        </div>
        <p>{{ message.content }}</p>
        <div class="ai-draft">
          <span>AI 回复草稿</span>
          <p>{{ message.aiReplyDraft }}</p>
        </div>
        <div class="message-actions">
          <el-tag size="small">{{ message.categoryName }}</el-tag>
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

    <el-empty v-else-if="!loading" description="暂无家属消息" />

    <el-dialog v-model="replyVisible" title="回复家属消息" width="520px">
      <div v-if="selectedMessage" class="reply-context">
        <strong>{{ selectedMessage.subtitle }}</strong>
        <p>{{ selectedMessage.content }}</p>
      </div>
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="5"
        maxlength="300"
        show-word-limit
        placeholder="请输入回复内容，例如：今天已完成康复训练，精神状态平稳。"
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
import { getFamilyMessages, markFamilyMessageRead, replyFamilyMessage } from '@/api/caregiver'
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
})
const previewMessages = computed(() => buildFamilyMessagePreview(messages.value, 50))
const messageItems = computed(() => filterFamilyMessageInbox(previewMessages.value, filters))
const pendingMessages = computed(() => previewMessages.value.filter(message => message.replyStatus === 'pending'))
const unreadMessages = computed(() => previewMessages.value.filter(message => message.readStatus === 'unread'))

async function loadMessages() {
  loading.value = true
  try {
    const res = await getFamilyMessages()
    messages.value = Array.isArray(res.data) ? res.data : []
  } catch (error) {
    ElMessage.error(error.message || '家属消息加载失败')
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
      await markFamilyMessageRead(message.id)
      message.readStatus = 'read'
      message.readStatusText = '已读'
    } catch (error) {
      ElMessage.error(error.message || '标记已读失败')
    }
  }
}

async function submitReply() {
  if (!selectedMessage.value?.id) {
    ElMessage.warning('无法定位原始消息')
    return
  }
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replying.value = true
  try {
    await replyFamilyMessage(selectedMessage.value.id, { content: replyContent.value.trim() })
    ElMessage.success('回复已发送')
    replyVisible.value = false
    await loadMessages()
  } catch (error) {
    ElMessage.error(error.message || '回复发送失败')
  } finally {
    replying.value = false
  }
}

onMounted(loadMessages)
</script>

<style scoped>
.caregiver-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.page-heading h1 {
  margin: 4px 0 0;
  color: #172622;
  font-size: 28px;
  font-weight: 760;
}

.eyebrow {
  margin: 0;
  color: #7a8b85;
  font-size: 12px;
  letter-spacing: .14em;
  text-transform: uppercase;
}

.message-summary {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 22px;
  border: 1px solid #deebe4;
  border-radius: 22px;
  background:
    radial-gradient(circle at left top, rgba(108, 184, 148, .14), transparent 38%),
    #fff;
}

.message-summary p,
.message-summary strong {
  margin: 0;
}

.message-summary p {
  color: #74857f;
  font-size: 12px;
}

.message-summary strong {
  display: block;
  margin-top: 4px;
  color: #183a32;
  font-size: 34px;
}

.message-summary span {
  color: #687b73;
  line-height: 1.7;
}

.message-filters,
.message-tags,
.message-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.message-filters {
  align-items: center;
}

.message-list {
  display: grid;
  gap: 14px;
}

.message-card {
  padding: 20px;
  border: 1px solid #dde8e2;
  border-radius: 20px;
  background: #fff;
  box-shadow: 0 12px 28px rgba(28, 59, 48, .05);
}

.message-meta {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
}

.message-meta div {
  display: grid;
  gap: 5px;
}

.message-meta strong {
  color: #172622;
  font-size: 17px;
}

.message-meta span {
  color: #8a9892;
  font-size: 12px;
}

.message-card p {
  margin: 16px 0 0;
  color: #41524b;
  line-height: 1.8;
}

.message-actions {
  align-items: center;
  justify-content: flex-end;
  margin-top: 16px;
}

.ai-draft,
.dialog-ai-draft {
  padding: 12px 14px;
  border: 1px dashed #b8d7c8;
  border-radius: 14px;
  background: #f6fbf8;
}

.ai-draft span,
.dialog-ai-draft span {
  color: #4f7666;
  font-size: 12px;
  font-weight: 700;
}

.ai-draft p,
.dialog-ai-draft p {
  margin: 6px 0 0;
  color: #53665f;
  font-size: 13px;
  line-height: 1.7;
}

.dialog-ai-draft {
  display: grid;
  gap: 10px;
  margin-top: 14px;
}

.reply-context {
  padding: 14px;
  margin-bottom: 14px;
  border-radius: 14px;
  background: #f5f8f6;
}

.reply-context strong {
  color: #172622;
}

.reply-context p {
  margin: 8px 0 0;
  color: #53665f;
  line-height: 1.7;
}

@media (max-width: 720px) {
  .page-heading,
  .message-summary,
  .message-meta {
    align-items: flex-start;
    flex-direction: column;
  }

  .message-actions {
    justify-content: flex-start;
  }
}
</style>
