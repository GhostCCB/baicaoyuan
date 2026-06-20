<template>
  <div ref="chartRef" class="echarts-container" :style="{ width, height }"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  option: {
    type: Object,
    required: true,
  },
  width: {
    type: String,
    default: '100%',
  },
  height: {
    type: String,
    default: '300px',
  },
})

const chartRef = ref(null)
let chartInstance = null
let echartsModule = null
let disposed = false

async function loadECharts() {
  if (!echartsModule) {
    echartsModule = await import('echarts')
  }
  return echartsModule
}

async function initChart() {
  if (!chartRef.value) return
  const echarts = await loadECharts()
  if (!chartRef.value || disposed) return
  chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption(props.option)
}

function resize() {
  chartInstance?.resize()
}

watch(
  () => props.option,
  (newOption) => {
    if (chartInstance) {
      chartInstance.setOption(newOption)
    } else {
      initChart()
    }
  },
  { deep: true }
)

onMounted(() => {
  disposed = false
  initChart()
  window.addEventListener('resize', resize)
})

onUnmounted(() => {
  disposed = true
  window.removeEventListener('resize', resize)
  chartInstance?.dispose()
  chartInstance = null
})
</script>

<style scoped>
.echarts-container {
  min-height: 200px;
}
</style>
