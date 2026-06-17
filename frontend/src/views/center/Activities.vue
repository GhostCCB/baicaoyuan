<template>
  <div class="admin-page">
    <PageHeader eyebrow="Activity Planning" title="活动管理" description="安排适合老人参与的机构活动，跟踪时间、场地、人数和执行状态。">
      <template #actions><el-button type="primary" @click="openForm()">创建活动</el-button></template>
    </PageHeader>

    <section class="admin-panel">
      <div class="admin-toolbar">
        <el-input v-model="filters.keyword" clearable placeholder="搜索活动名称" @keyup.enter="search" />
        <el-select v-model="filters.status" clearable placeholder="活动状态">
          <el-option label="待开始" value="upcoming" /><el-option label="进行中" value="ongoing" /><el-option label="已结束" value="finished" /><el-option label="已取消" value="cancelled" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
      <el-table v-loading="loading" :data="records" empty-text="暂无活动安排">
        <el-table-column prop="title" label="活动名称" min-width="150" />
        <el-table-column prop="location" label="地点" min-width="110" />
        <el-table-column label="活动时间" min-width="190">
          <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="参与人数" width="110">
          <template #default="{ row }">{{ row.currentParticipants || 0 }} / {{ row.maxParticipants || '不限' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100"><template #default="{ row }"><StatusTag :status="row.status" /></template></el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openParticipants(row)">参与者</el-button>
            <el-button link type="success" :disabled="row.status === 'finished' || row.status === 'cancelled'" @click="openCompletion(row)">结束</el-button>
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="table-footer"><el-pagination v-model:current-page="page.current" v-model:page-size="page.size" :total="page.total" layout="total, prev, pager, next" @current-change="load" /></div>
    </section>

    <el-dialog v-model="visible" :title="form.id ? '编辑活动' : '创建活动'" width="640px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="活动名称" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="活动地点" prop="location"><el-input v-model="form.location" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="开始时间" prop="startTime"><el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="结束时间"><el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="人数上限"><el-input-number v-model="form.maxParticipants" :min="0" /></el-form-item>
        <el-form-item v-if="form.id" label="活动状态"><el-select v-model="form.status"><el-option label="待开始" value="upcoming" /><el-option label="进行中" value="ongoing" /><el-option label="已结束" value="finished" /><el-option label="已取消" value="cancelled" /></el-select></el-form-item>
        <el-form-item label="活动说明"><el-input v-model="form.description" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="saving" @click="save">保存活动</el-button></template>
    </el-dialog>

    <el-dialog v-model="completionVisible" :title="completionTitle" width="620px">
      <el-form label-width="100px">
        <el-form-item label="活动总结">
          <el-input
            v-model="completionForm.summary"
            type="textarea"
            :rows="5"
            maxlength="1000"
            show-word-limit
            placeholder="例如：活动已完成，12 位老人参加，整体状态平稳。"
          />
        </el-form-item>
        <el-form-item label="照片/视频">
          <el-input
            v-model="completionForm.feedbackImages"
            type="textarea"
            :rows="3"
            placeholder="可填写图片或视频链接，一行一个，后续可接入上传组件"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completionVisible=false">取消</el-button>
        <el-button type="primary" :loading="completionSaving" @click="submitCompletion">保存回顾并结束</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="participantsVisible" :title="participantsTitle" width="820px">
      <el-table v-loading="participantsLoading" :data="participants" empty-text="暂无报名或签到老人">
        <el-table-column prop="elderlyName" label="老人" min-width="110" />
        <el-table-column label="房间/床位" min-width="160">
          <template #default="{ row }">{{ participantRoomBedText(row) }}</template>
        </el-table-column>
        <el-table-column prop="careLevel" label="护理等级" min-width="100">
          <template #default="{ row }">{{ row.careLevel || '--' }}</template>
        </el-table-column>
        <el-table-column label="健康状态" width="110">
          <template #default="{ row }">
            <StatusTag v-if="row.healthStatus" :status="row.healthStatus" :title="participantHealthText(row)" />
            <span v-else>--</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="参与状态" width="100">
          <template #default="{ row }"><StatusTag :status="row.status" /></template>
        </el-table-column>
        <el-table-column label="报名/签到时间" min-width="170">
          <template #default="{ row }">{{ formatTime(row.signInTime) }}</template>
        </el-table-column>
      </el-table>
      <div class="table-footer">
        <el-pagination v-model:current-page="participantPage.current" v-model:page-size="participantPage.size" :total="participantPage.total" layout="total, prev, pager, next" @current-change="loadParticipants" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import PageHeader from '@/components/admin/PageHeader.vue'
import StatusTag from '@/components/admin/StatusTag.vue'
import { completeActivity, createActivity, deleteActivity, getActivityList, getActivityParticipants, updateActivity } from '@/api/activity'
import { participantHealthText, participantRoomBedText } from './activityParticipantsViewModel'

const records = ref([]); const loading = ref(false); const saving = ref(false); const visible = ref(false); const formRef = ref()
const filters = reactive({ keyword: '', status: '' }); const page = reactive({ current: 1, size: 10, total: 0 })
const participantsVisible = ref(false); const participantsLoading = ref(false); const participants = ref([]); const selectedActivity = ref(null)
const participantPage = reactive({ current: 1, size: 10, total: 0 })
const participantsTitle = computed(() => selectedActivity.value ? `参与者 · ${selectedActivity.value.title}` : '活动参与者')
const completionVisible = ref(false); const completionSaving = ref(false); const completionActivity = ref(null)
const completionForm = reactive({ summary: '', feedbackImages: '' })
const completionTitle = computed(() => completionActivity.value ? `活动回顾 · ${completionActivity.value.title}` : '活动回顾')
const blank = () => ({ id: null, title: '', description: '', location: '', startTime: '', endTime: '', maxParticipants: 20, status: 'upcoming' })
const form = reactive(blank())
const rules = { title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }], location: [{ required: true, message: '请输入地点', trigger: 'blur' }], startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }] }
async function load() { loading.value=true; try { const res=await getActivityList({ ...filters, current:page.current, size:page.size }); records.value=res.data?.records||[]; page.total=res.data?.total||0 } finally { loading.value=false } }
function search(){ page.current=1; load() } function reset(){ filters.keyword=''; filters.status=''; search() } function openForm(row){ Object.assign(form, blank(), row||{}); visible.value=true }
async function save(){ await formRef.value?.validate(); saving.value=true; try { form.id ? await updateActivity(form.id,{...form}) : await createActivity({...form}); ElMessage.success('活动已保存'); visible.value=false; load() } finally { saving.value=false } }
async function remove(row){ await ElMessageBox.confirm(`确认取消“${row.title}”吗？`,'取消活动',{type:'warning'}); await deleteActivity(row.id); ElMessage.success('活动已取消'); load() }
function openCompletion(row){
  completionActivity.value=row
  completionForm.summary=row.summary||''
  completionForm.feedbackImages=row.feedbackImages||''
  completionVisible.value=true
}
async function submitCompletion(){
  if (!completionActivity.value?.id) return
  completionSaving.value=true
  try {
    await completeActivity(completionActivity.value.id,{...completionForm})
    ElMessage.success('活动回顾已保存')
    completionVisible.value=false
    load()
  } finally {
    completionSaving.value=false
  }
}
async function openParticipants(row){ selectedActivity.value=row; participantPage.current=1; participantsVisible.value=true; await loadParticipants() }
async function loadParticipants(){
  if (!selectedActivity.value?.id) return
  participantsLoading.value=true
  try {
    const res=await getActivityParticipants(selectedActivity.value.id,{ current:participantPage.current, size:participantPage.size })
    participants.value=res.data?.records||[]
    participantPage.total=res.data?.total||0
  } finally {
    participantsLoading.value=false
  }
}
function formatTime(v){ return v ? new Date(v).toLocaleString('zh-CN',{hour12:false}) : '--' }
onMounted(load)
</script>
