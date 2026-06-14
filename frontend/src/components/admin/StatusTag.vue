<template>
  <el-tag :type="type" effect="light" round>{{ label }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  status: { type: [String, Number], default: '' },
})

const map = {
  0: ['已停用', 'info'],
  1: ['正常', 'success'],
  active: ['运行中', 'success'],
  disabled: ['已停用', 'info'],
  pending: ['待处理', 'warning'],
  handled: ['已处理', 'success'],
  resolved: ['已解决', 'success'],
  upcoming: ['待开始', 'primary'],
  ongoing: ['进行中', 'success'],
  finished: ['已结束', 'info'],
  cancelled: ['已取消', 'danger'],
  registered: ['已报名', 'primary'],
  signed: ['已签到', 'success'],
  scheduled: ['已排班', 'primary'],
  working: ['在岗', 'success'],
  off: ['已签退', 'info'],
  completed: ['已完成', 'success'],
  normal: ['正常', 'success'],
  warning: ['关注', 'warning'],
  danger: ['高风险', 'danger'],
  UP: ['正常', 'success'],
  DOWN: ['异常', 'danger'],
  success: ['成功', 'success'],
  failure: ['失败', 'danger'],
}

const item = computed(() => map[props.status] || [props.status || '未知', 'info'])
const label = computed(() => item.value[0])
const type = computed(() => item.value[1])
</script>
