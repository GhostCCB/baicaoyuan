<template>
  <div class="admin-page">
    <PageHeader
      eyebrow="Safe Configuration"
      title="基础配置"
      description="仅展示和编辑系统定义的非敏感白名单配置，不提供任意配置键、密钥或连接信息编辑。"
    />

    <div class="readonly-banner">
      <el-icon><CircleCheck /></el-icon>
      <span>配置白名单已启用。不可编辑项目会保留只读状态，编辑项会按类型校验后提交。</span>
    </div>

    <section class="admin-panel">
      <el-table v-loading="loading" :data="records" empty-text="暂无安全配置">
        <el-table-column prop="displayName" label="配置项" min-width="150" />
        <el-table-column prop="configKey" label="配置键" min-width="190" />
        <el-table-column prop="valueType" label="类型" width="90" />
        <el-table-column prop="configValue" label="当前值" min-width="150" />
        <el-table-column prop="description" label="说明" min-width="220" />
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-button link type="primary" :disabled="row.editable !== 1" @click="edit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="visible" title="修改安全配置" width="500px">
      <el-form label-width="90px">
        <el-form-item label="配置项">{{ selected?.displayName }}</el-form-item>
        <el-form-item label="配置值" :error="validationMessage">
          <el-input v-model="value" />
        </el-form-item>
        <el-form-item label="说明">
          <span class="config-description">{{ selected?.description }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :disabled="Boolean(validationMessage)" @click="save">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CircleCheck } from '@element-plus/icons-vue'
import PageHeader from '@/components/admin/PageHeader.vue'
import { getSystemConfigs, updateSystemConfig } from '@/api/systemOperations'
import { validateConfigValue } from './systemOperationsViewModel'

const records = ref([])
const loading = ref(false)
const visible = ref(false)
const selected = ref(null)
const value = ref('')
const validationMessage = computed(() => selected.value ? validateConfigValue(selected.value, value.value) : '')

async function load() {
  loading.value = true
  try {
    const response = await getSystemConfigs()
    records.value = response.data || []
  } finally {
    loading.value = false
  }
}

function edit(row) {
  selected.value = row
  value.value = row.configValue
  visible.value = true
}

async function save() {
  if (validationMessage.value) {
    ElMessage.warning(validationMessage.value)
    return
  }
  await ElMessageBox.confirm('确认修改该系统配置吗？', '修改配置', { type: 'warning' })
  await updateSystemConfig(selected.value.id, value.value.trim())
  ElMessage.success('配置已更新')
  visible.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.config-description {
  color: #75857f;
}
</style>
