<template>
  <div class="admin-page">
    <PageHeader
      eyebrow="Resident Records"
      title="老人档案"
      description="维护入住老人、健康摘要、紧急联系人和家属关联。办理离院后保留历史记录。"
    >
      <template #actions><el-button type="primary" @click="openForm()">新增老人</el-button></template>
    </PageHeader>

    <section class="admin-panel">
      <div class="admin-toolbar">
        <el-input v-model="filters.keyword" clearable placeholder="搜索姓名或证件号" @keyup.enter="loadResidents" />
        <el-select v-model="filters.status" clearable placeholder="在册状态">
          <el-option label="在住" value="1" />
          <el-option label="已离院" value="0" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="records" empty-text="暂无老人档案">
        <el-table-column prop="name" label="姓名" min-width="100" />
        <el-table-column prop="genderName" label="性别" width="72" />
        <el-table-column prop="age" label="年龄" width="72" />
        <el-table-column prop="emergencyContact" label="紧急联系人" min-width="120" />
        <el-table-column prop="emergencyPhone" label="联系电话" min-width="130" />
        <el-table-column prop="healthStatus" label="健康状态" width="100">
          <template #default="{ row }"><StatusTag :status="row.healthStatus" /></template>
        </el-table-column>
        <el-table-column prop="status" label="在册状态" width="92">
          <template #default="{ row }"><StatusTag :status="row.status" /></template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-button link type="primary" @click="openRelations(row)">家属关联</el-button>
            <el-button link type="danger" @click="archive(row)">办理离院</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @current-change="loadResidents"
          @size-change="loadResidents"
        />
      </div>
    </section>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑老人档案' : '新增老人档案'" width="720px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="性别"><el-select v-model="form.gender" style="width:100%"><el-option label="男" :value="1" /><el-option label="女" :value="2" /><el-option label="未知" :value="0" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="出生日期"><el-date-picker v-model="form.birthDate" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="证件号"><el-input v-model="form.idCard" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="本人电话"><el-input v-model="form.phone" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="健康状态"><el-select v-model="form.healthStatus" style="width:100%"><el-option label="正常" value="normal" /><el-option label="关注" value="warning" /><el-option label="高风险" value="danger" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="紧急联系人" prop="emergencyContact"><el-input v-model="form.emergencyContact" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="紧急电话" prop="emergencyPhone"><el-input v-model="form.emergencyPhone" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="家庭住址"><el-input v-model="form.address" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="既往病史"><el-input v-model="form.medicalHistory" type="textarea" :rows="2" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="过敏信息"><el-input v-model="form.allergies" type="textarea" :rows="2" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveResident">保存档案</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="老人档案详情" size="480px">
      <el-descriptions v-if="selected" :column="1" border>
        <el-descriptions-item label="姓名">{{ selected.name }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ selected.birthDate || '--' }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人">{{ selected.emergencyContact || '--' }} {{ selected.emergencyPhone || '' }}</el-descriptions-item>
        <el-descriptions-item label="家庭住址">{{ selected.address || '--' }}</el-descriptions-item>
        <el-descriptions-item label="既往病史">{{ selected.medicalHistory || '无记录' }}</el-descriptions-item>
        <el-descriptions-item label="过敏信息">{{ selected.allergies || '无记录' }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>

    <el-drawer v-model="relationsVisible" title="家属关联" size="520px">
      <div class="admin-toolbar">
        <el-input-number v-model="relationForm.familyUserId" :min="1" placeholder="家属用户 ID" />
        <el-input v-model="relationForm.relation" placeholder="关系，例如：女儿" />
        <el-button type="primary" @click="addRelation">添加关联</el-button>
      </div>
      <el-table :data="relations" empty-text="暂无家属关联">
        <el-table-column prop="realName" label="家属姓名" />
        <el-table-column prop="relation" label="关系" />
        <el-table-column prop="phone" label="电话" />
        <el-table-column label="操作" width="80">
          <template #default="{ row }"><el-button link type="danger" @click="removeRelation(row)">解除</el-button></template>
        </el-table-column>
      </el-table>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import PageHeader from '@/components/admin/PageHeader.vue'
import StatusTag from '@/components/admin/StatusTag.vue'
import {
  addFamilyRelation,
  archiveResident,
  createResident,
  deleteFamilyRelation,
  getFamilyRelations,
  getResidentList,
  updateResident,
} from '@/api/management'

const loading = ref(false)
const saving = ref(false)
const records = ref([])
const filters = reactive({ keyword: '', status: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const formVisible = ref(false)
const detailVisible = ref(false)
const relationsVisible = ref(false)
const formRef = ref()
const selected = ref(null)
const relations = ref([])
const relationForm = reactive({ familyUserId: null, relation: '' })
const emptyForm = () => ({ id: null, name: '', gender: 0, birthDate: '', idCard: '', phone: '', address: '', emergencyContact: '', emergencyPhone: '', medicalHistory: '', allergies: '', healthStatus: 'normal', status: 1 })
const form = reactive(emptyForm())
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  emergencyContact: [{ required: true, message: '请输入紧急联系人', trigger: 'blur' }],
  emergencyPhone: [{ required: true, message: '请输入紧急联系电话', trigger: 'blur' }],
}

async function loadResidents() {
  loading.value = true
  try {
    const res = await getResidentList({ ...filters, current: pagination.current, size: pagination.size })
    records.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function search() { pagination.current = 1; loadResidents() }
function resetFilters() { filters.keyword = ''; filters.status = ''; search() }
function openForm(row) { Object.assign(form, emptyForm(), row || {}); formVisible.value = true }
function showDetail(row) { selected.value = row; detailVisible.value = true }

async function saveResident() {
  await formRef.value?.validate()
  saving.value = true
  try {
    const payload = { ...form }
    form.id ? await updateResident(form.id, payload) : await createResident(payload)
    ElMessage.success('老人档案已保存')
    formVisible.value = false
    loadResidents()
  } finally { saving.value = false }
}

async function archive(row) {
  await ElMessageBox.confirm(`确认将“${row.name}”办理离院并归档吗？`, '办理离院', { type: 'warning' })
  await archiveResident(row.id)
  ElMessage.success('已办理离院')
  loadResidents()
}

async function openRelations(row) {
  selected.value = row
  relationForm.familyUserId = null
  relationForm.relation = ''
  relationsVisible.value = true
  const res = await getFamilyRelations(row.id)
  relations.value = res.data || []
}

async function addRelation() {
  if (!relationForm.familyUserId || !relationForm.relation) return ElMessage.warning('请填写家属用户 ID 和关系')
  await addFamilyRelation(selected.value.id, { ...relationForm })
  ElMessage.success('家属关联已添加')
  openRelations(selected.value)
}

async function removeRelation(row) {
  await deleteFamilyRelation(selected.value.id, row.id)
  ElMessage.success('家属关联已解除')
  openRelations(selected.value)
}

onMounted(loadResidents)
</script>
