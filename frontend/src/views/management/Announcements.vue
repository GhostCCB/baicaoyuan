<template>
  <div class="admin-page">
    <PageHeader
      eyebrow="Institution Notices"
      title="通知公告"
      description="发布面向老人、家属和护工的机构公告，支持活动提醒、探访安排和服务通知。"
    >
      <template #actions>
        <el-button type="primary" @click="openCreate">发布公告</el-button>
      </template>
    </PageHeader>

    <section class="admin-panel">
      <el-table v-loading="loading" :data="announcements" empty-text="暂无公告">
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="type" label="类型" width="110">
          <template #default="{ row }">{{ typeName(row.type) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'published' ? 'success' : 'info'">
              {{ statusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="90" />
        <el-table-column prop="publishTime" label="发布时间" min-width="170">
          <template #default="{ row }">{{ formatTime(row.publishTime) }}</template>
        </el-table-column>
        <el-table-column prop="expireTime" label="过期时间" min-width="170">
          <template #default="{ row }">{{ formatTime(row.expireTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="removeAnnouncement(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="visible" :title="editingId ? '编辑公告' : '发布公告'" width="640px">
      <el-form label-width="86px">
        <el-form-item label="标题">
          <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="例如：端午家属开放日安排" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="5" maxlength="2000" show-word-limit />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="通知" value="notice" />
            <el-option label="活动" value="activity" />
            <el-option label="健康提醒" value="health" />
            <el-option label="探访安排" value="visit" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio-button label="published">发布</el-radio-button>
            <el-radio-button label="draft">草稿</el-radio-button>
            <el-radio-button label="archived">归档</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="优先级">
          <el-input-number v-model="form.priority" :min="0" :max="99" />
        </el-form-item>
        <el-form-item label="过期时间">
          <el-date-picker
            v-model="form.expireTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="可选，过期后不再展示"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import PageHeader from '@/components/admin/PageHeader.vue'
import {
  createCenterAnnouncement,
  deleteCenterAnnouncement,
  getCenterAnnouncements,
  updateCenterAnnouncement,
} from '@/api/announcements'
import { apiErrorMessage } from '@/utils/apiError'

const announcements = ref([])
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const editingId = ref(null)
const form = reactive(defaultForm())

function defaultForm() {
  return {
    title: '',
    content: '',
    type: 'notice',
    status: 'published',
    priority: 0,
    expireTime: '',
  }
}

function resetForm(data = {}) {
  Object.assign(form, defaultForm(), data)
}

async function loadAnnouncements() {
  loading.value = true
  try {
    const res = await getCenterAnnouncements()
    announcements.value = Array.isArray(res.data) ? res.data : []
  } catch (error) {
    ElMessage.error(apiErrorMessage(error, '公告加载失败'))
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  resetForm()
  visible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  resetForm({
    title: row.title || '',
    content: row.content || '',
    type: row.type || 'notice',
    status: row.status || 'published',
    priority: row.priority ?? 0,
    expireTime: row.expireTime ? String(row.expireTime).replace(' ', 'T').slice(0, 19) : '',
  })
  visible.value = true
}

async function submit() {
  if (!form.title.trim() || !form.content.trim()) {
    ElMessage.warning('请填写公告标题和内容')
    return
  }

  saving.value = true
  try {
    const payload = {
      ...form,
      expireTime: form.expireTime || null,
    }
    if (editingId.value) {
      await updateCenterAnnouncement(editingId.value, payload)
    } else {
      await createCenterAnnouncement(payload)
    }
    ElMessage.success('公告已保存')
    visible.value = false
    await loadAnnouncements()
  } catch (error) {
    ElMessage.error(apiErrorMessage(error, '公告保存失败'))
  } finally {
    saving.value = false
  }
}

async function removeAnnouncement(row) {
  try {
    await ElMessageBox.confirm(`确定删除公告“${row.title}”吗？`, '删除公告', { type: 'warning' })
    await deleteCenterAnnouncement(row.id)
    ElMessage.success('公告已删除')
    await loadAnnouncements()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(apiErrorMessage(error, '公告删除失败'))
    }
  }
}

function formatTime(value) {
  return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '--'
}

function statusName(status) {
  return { published: '已发布', draft: '草稿', archived: '已归档' }[status] || '待确认'
}

function typeName(type) {
  return { notice: '通知', activity: '活动', health: '健康', visit: '探访' }[type] || '通知'
}

onMounted(loadAnnouncements)
</script>
