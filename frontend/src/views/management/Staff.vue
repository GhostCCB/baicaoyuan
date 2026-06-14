<template>
  <div class="admin-page">
    <PageHeader eyebrow="People & Care" title="人员管理" description="维护本机构护理人员账号、联系方式和在岗状态。新账号默认密码为 123456。">
      <template #actions><el-button type="primary" @click="openForm()">新增护理人员</el-button></template>
    </PageHeader>
    <section class="admin-panel">
      <div class="admin-toolbar">
        <el-input v-model="filters.keyword" clearable placeholder="搜索姓名或账号" @keyup.enter="search" />
        <el-select v-model="filters.status" clearable placeholder="账号状态"><el-option label="正常" value="1" /><el-option label="停用" value="0" /></el-select>
        <el-button type="primary" @click="search">查询</el-button><el-button @click="reset">重置</el-button>
      </div>
      <el-table v-loading="loading" :data="records" empty-text="暂无护理人员">
        <el-table-column prop="realName" label="姓名" /><el-table-column prop="username" label="登录账号" /><el-table-column prop="phone" label="联系电话" /><el-table-column prop="email" label="邮箱" min-width="160" />
        <el-table-column prop="status" label="状态" width="90"><template #default="{row}"><StatusTag :status="row.status" /></template></el-table-column>
        <el-table-column label="操作" width="210" fixed="right"><template #default="{row}"><el-button link type="primary" @click="openForm(row)">编辑</el-button><el-button link type="primary" @click="resetPassword(row)">重置密码</el-button><el-button link :type="row.status===1?'danger':'success'" @click="toggle(row)">{{ row.status===1?'停用':'启用' }}</el-button></template></el-table-column>
      </el-table>
      <div class="table-footer"><el-pagination v-model:current-page="page.current" v-model:page-size="page.size" :total="page.total" layout="total, prev, pager, next" @current-change="load" /></div>
    </section>
    <el-dialog v-model="visible" :title="form.id?'编辑护理人员':'新增护理人员'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="登录账号" prop="username"><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="姓名" prop="realName"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="性别"><el-radio-group v-model="form.gender"><el-radio :value="1">男</el-radio><el-radio :value="2">女</el-radio><el-radio :value="0">未知</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="saving" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import PageHeader from '@/components/admin/PageHeader.vue'; import StatusTag from '@/components/admin/StatusTag.vue'
import { createStaff, getStaffList, resetStaffPassword, toggleStaffStatus, updateStaff } from '@/api/management'
const records=ref([]),loading=ref(false),saving=ref(false),visible=ref(false),formRef=ref(); const filters=reactive({keyword:'',status:''}); const page=reactive({current:1,size:10,total:0}); const blank=()=>({id:null,username:'',realName:'',phone:'',email:'',gender:0,status:1}); const form=reactive(blank()); const rules={username:[{required:true,message:'请输入账号',trigger:'blur'}],realName:[{required:true,message:'请输入姓名',trigger:'blur'}]}
async function load(){loading.value=true;try{const r=await getStaffList({...filters,current:page.current,size:page.size});records.value=r.data?.records||[];page.total=r.data?.total||0}finally{loading.value=false}} function search(){page.current=1;load()} function reset(){filters.keyword='';filters.status='';search()} function openForm(row){Object.assign(form,blank(),row||{});visible.value=true}
async function save(){await formRef.value?.validate();saving.value=true;try{form.id?await updateStaff(form.id,{...form}):await createStaff({...form});ElMessage.success('人员信息已保存');visible.value=false;load()}finally{saving.value=false}}
async function toggle(row){await ElMessageBox.confirm(`确认${row.status===1?'停用':'启用'}“${row.realName}”的账号吗？`,'账号状态',{type:'warning'});await toggleStaffStatus(row.id,row.status===1?0:1);ElMessage.success('账号状态已更新');load()}
async function resetPassword(row){await ElMessageBox.confirm(`确认将“${row.realName}”的密码重置为 123456 吗？`,'重置密码',{type:'warning'});await resetStaffPassword(row.id);ElMessage.success('密码已重置')}
onMounted(load)
</script>
