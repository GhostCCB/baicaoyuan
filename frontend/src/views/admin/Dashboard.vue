<template>
  <div class="admin-page">
    <PageHeader eyebrow="Platform Operations" title="系统运行概览" description="从租户、账号、业务规模和基础服务四个维度确认养老平台是否正常运行。">
      <template #actions><el-button :loading="loading" @click="load"><el-icon><Refresh /></el-icon>刷新状态</el-button></template>
    </PageHeader>
    <div v-if="error" class="admin-error"><p>{{error}}</p><el-button type="primary" @click="load">重新加载</el-button></div>
    <template v-else>
      <section class="metric-grid" v-loading="loading">
        <article v-for="item in metrics" :key="item.label" class="metric-card" :style="{'--metric-accent':item.accent}"><p class="metric-label">{{item.label}}</p><p class="metric-value">{{item.value}}</p><p class="metric-note">{{item.note}}</p></article>
      </section>
      <section class="admin-two-column">
        <div class="admin-panel">
          <div class="admin-panel-header"><div><h2 class="admin-panel-title">基础服务健康</h2><p class="admin-panel-subtitle">仅展示非敏感可用性结果</p></div><el-button text type="primary" @click="$router.push('/admin/system/health')">查看详情</el-button></div>
          <el-table :data="healthRows" empty-text="暂无健康状态"><el-table-column prop="name" label="服务" /><el-table-column prop="status" label="状态"><template #default="{row}"><StatusTag :status="row.status" /></template></el-table-column><el-table-column prop="description" label="说明" /></el-table>
        </div>
        <div class="admin-panel">
          <div class="admin-panel-header"><div><h2 class="admin-panel-title">最近操作</h2><p class="admin-panel-subtitle">平台与机构后台的最新写操作</p></div><el-button text type="primary" @click="$router.push('/admin/system/logs')">查看日志</el-button></div>
          <el-table :data="dashboard.recentLogs||[]" empty-text="暂无操作日志"><el-table-column prop="username" label="操作者" /><el-table-column prop="action" label="动作" width="78" /><el-table-column prop="requestPath" label="资源" min-width="150" show-overflow-tooltip /></el-table>
        </div>
      </section>
    </template>
  </div>
</template>
<script setup>
import { computed, onMounted, ref } from 'vue'; import PageHeader from '@/components/admin/PageHeader.vue'; import StatusTag from '@/components/admin/StatusTag.vue'; import { getSystemDashboard } from '@/api/systemOperations'; import { apiErrorMessage } from '@/utils/apiError'
const dashboard=ref({}),loading=ref(false),error=ref('');const metrics=computed(()=>[{label:'养老机构',value:dashboard.value.centerCount??'--',note:`启用 ${dashboard.value.activeCenterCount??'--'} 家`,accent:'#dcefe6'},{label:'平台账号',value:dashboard.value.userCount??'--',note:'全角色账号总量',accent:'#dce8f3'},{label:'在册老人',value:dashboard.value.residentCount??'--',note:'仅用于运维规模判断',accent:'#eee9d8'},{label:'待处理预警',value:dashboard.value.pendingAlertCount??'--',note:'全平台业务只读统计',accent:'#f3ded8'}]);const healthRows=computed(()=>[['应用服务',dashboard.value.health?.application,'Spring Boot API'],['数据库',dashboard.value.health?.database,'业务数据存储'],['Redis',dashboard.value.health?.redis,'实时健康缓存']].map(([name,status,description])=>({name,status,description})))
async function load(){loading.value=true;error.value='';try{const r=await getSystemDashboard();dashboard.value=r.data||{}}catch(e){error.value=apiErrorMessage(e,'系统概览加载失败')}finally{loading.value=false}} onMounted(load)
</script>
