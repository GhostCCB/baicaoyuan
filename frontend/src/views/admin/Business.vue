<template>
  <div class="admin-page">
    <PageHeader eyebrow="Read-only Troubleshooting" title="全局业务只读" description="用于定位机构侧问题。系统管理员可以跨机构查看业务数据，但此处不提供任何业务修改操作。" />
    <div class="readonly-banner"><el-icon><Lock /></el-icon><span>只读模式：老人、人员、活动和预警只能查看，不能编辑、删除或处理。</span></div>
    <section class="admin-panel">
      <div class="admin-toolbar"><el-select v-model="resource" @change="search"><el-option label="老人档案" value="residents" /><el-option label="护理人员" value="staff" /><el-option label="活动" value="activities" /><el-option label="健康预警" value="alerts" /></el-select><el-select v-model="filters.centerId" clearable placeholder="全部机构" @change="search"><el-option v-for="item in centers" :key="item.id" :label="item.name" :value="item.id" /></el-select><el-input v-model="filters.keyword" clearable placeholder="搜索关键字" @keyup.enter="search" /><el-button type="primary" @click="search">查询</el-button></div>
      <el-table v-loading="loading" :data="records" empty-text="暂无业务数据">
        <template v-if="resource==='residents'"><el-table-column prop="name" label="姓名" /><el-table-column prop="centerId" label="机构 ID" /><el-table-column prop="healthStatus" label="健康状态"><template #default="{row}"><StatusTag :status="row.healthStatus" /></template></el-table-column><el-table-column prop="emergencyContact" label="紧急联系人" /></template>
        <template v-else-if="resource==='staff'"><el-table-column prop="realName" label="姓名" /><el-table-column prop="username" label="账号" /><el-table-column prop="centerId" label="机构 ID" /><el-table-column prop="status" label="状态"><template #default="{row}"><StatusTag :status="row.status" /></template></el-table-column></template>
        <template v-else-if="resource==='activities'"><el-table-column prop="title" label="活动" /><el-table-column prop="centerId" label="机构 ID" /><el-table-column prop="startTime" label="开始时间" /><el-table-column prop="status" label="状态"><template #default="{row}"><StatusTag :status="row.status" /></template></el-table-column></template>
        <template v-else><el-table-column prop="elderlyId" label="老人 ID" /><el-table-column prop="message" label="预警内容" min-width="220" /><el-table-column prop="alertLevel" label="级别"><template #default="{row}"><StatusTag :status="row.alertLevel" /></template></el-table-column><el-table-column prop="status" label="状态"><template #default="{row}"><StatusTag :status="row.status" /></template></el-table-column></template>
      </el-table>
      <div class="table-footer"><el-pagination v-model:current-page="page.current" :total="page.total" layout="total, prev, pager, next" @current-change="load" /></div>
    </section>
  </div>
</template>
<script setup>
import { onMounted,reactive,ref } from 'vue';import PageHeader from '@/components/admin/PageHeader.vue';import StatusTag from '@/components/admin/StatusTag.vue';import { getCenterList } from '@/api/center';import { getBusinessPage } from '@/api/systemOperations'
const resource=ref('residents'),records=ref([]),centers=ref([]),loading=ref(false),filters=reactive({centerId:null,keyword:''}),page=reactive({current:1,size:10,total:0});async function load(){loading.value=true;try{const r=await getBusinessPage(resource.value,{...filters,current:page.current,size:page.size});records.value=r.data?.records||[];page.total=r.data?.total||0}finally{loading.value=false}}function search(){page.current=1;load()}async function loadCenters(){const r=await getCenterList({current:1,size:100});centers.value=r.data?.records||[]}onMounted(()=>Promise.all([load(),loadCenters()]))
</script>
