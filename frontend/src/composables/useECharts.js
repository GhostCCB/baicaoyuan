import { ref, onMounted, onUnmounted, watch } from 'vue'

let echartsModule = null

function linearGradient(colorStops) {
  return {
    type: 'linear',
    x: 0,
    y: 0,
    x2: 0,
    y2: 1,
    colorStops,
  }
}

async function loadECharts() {
  if (!echartsModule) {
    echartsModule = await import('echarts')
  }
  return echartsModule
}

/**
 * ECharts图表组合式函数
 */
export function useECharts(elementRef, options = {}) {
  let chartInstance = null
  let disposed = false

  /**
   * 初始化图表
   */
  async function initChart() {
    if (!elementRef.value) return
    const echarts = await loadECharts()
    if (!elementRef.value || disposed) return
    chartInstance = echarts.init(elementRef.value)
    if (options) {
      chartInstance.setOption(options)
    }
  }

  /**
   * 设置配置项
   */
  function setOption(option) {
    chartInstance?.setOption(option)
  }

  /**
   * 更新配置项
   */
  function updateOption(option, notMerge = false) {
    chartInstance?.setOption(option, notMerge)
  }

  /**
   * 响应式调整大小
   */
  function resize() {
    chartInstance?.resize()
  }

  /**
   * 销毁图表
   */
  function dispose() {
    chartInstance?.dispose()
    chartInstance = null
  }

  /**
   * 显示加载动画
   */
  function showLoading(loadingOptions) {
    chartInstance?.showLoading(loadingOptions || true)
  }

  /**
   * 隐藏加载动画
   */
  function hideLoading() {
    chartInstance?.hideLoading()
  }

  onMounted(() => {
    disposed = false
    initChart()
    window.addEventListener('resize', resize)
  })

  onUnmounted(() => {
    disposed = true
    window.removeEventListener('resize', resize)
    dispose()
  })

  return {
    chartInstance,
    initChart,
    setOption,
    updateOption,
    resize,
    dispose,
    showLoading,
    hideLoading,
  }
}

/**
 * 常用图表配置工厂
 */
export const chartConfigs = {
  /**
   * 心率折线图配置
   */
  heartRateLine(data) {
    return {
      tooltip: {
        trigger: 'axis',
        formatter: '{b}<br/>心率: {c} 次/分',
      },
      xAxis: {
        type: 'category',
        data: data.map(d => d.time),
        axisLabel: { fontSize: 12 },
      },
      yAxis: {
        type: 'value',
        min: 40,
        max: 120,
        axisLabel: { fontSize: 12 },
      },
      series: [{
        data: data.map(d => d.value),
        type: 'line',
        smooth: true,
        lineStyle: { color: '#DC2626', width: 2 },
        itemStyle: { color: '#DC2626' },
        areaStyle: {
          color: linearGradient([
            { offset: 0, color: 'rgba(220, 38, 38, 0.3)' },
            { offset: 1, color: 'rgba(220, 38, 38, 0.05)' },
          ]),
        },
      }],
    }
  },

  /**
   * 体温折线图配置
   */
  temperatureLine(data) {
    return {
      tooltip: {
        trigger: 'axis',
        formatter: '{b}<br/>体温: {c} °C',
      },
      xAxis: {
        type: 'category',
        data: data.map(d => d.time),
        axisLabel: { fontSize: 12 },
      },
      yAxis: {
        type: 'value',
        min: 35,
        max: 40,
        axisLabel: { fontSize: 12, formatter: '{value}°' },
      },
      series: [{
        data: data.map(d => d.value),
        type: 'line',
        smooth: true,
        lineStyle: { color: '#0051FF', width: 2 },
        itemStyle: { color: '#0051FF' },
        markLine: {
          silent: true,
          data: [
            { yAxis: 37.5, lineStyle: { color: '#DC2626' }, label: { formatter: '发烧线' } },
          ],
        },
      }],
    }
  },

  /**
   * 饼图配置
   */
  pieChart(data) {
    return {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)',
      },
      legend: {
        bottom: 10,
        left: 'center',
      },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2,
        },
        label: {
          show: true,
          formatter: '{b}\n{c}人',
        },
        data,
      }],
    }
  },

  /**
   * 柱状图配置
   */
  barChart(data) {
    return {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' },
      },
      xAxis: {
        type: 'category',
        data: data.map(d => d.name),
        axisLabel: { fontSize: 12 },
      },
      yAxis: {
        type: 'value',
        axisLabel: { fontSize: 12 },
      },
      series: [{
        type: 'bar',
        data: data.map(d => d.value),
        itemStyle: {
          color: linearGradient([
            { offset: 0, color: '#0051FF' },
            { offset: 1, color: '#83bff6' },
          ]),
          borderRadius: [4, 4, 0, 0],
        },
      }],
    }
  },

  /**
   * 仪表盘配置
   */
  gaugeChart(value, min = 0, max = 100, label = '') {
    return {
      series: [{
        type: 'gauge',
        startAngle: 180,
        endAngle: 0,
        min,
        max,
        splitNumber: 5,
        itemStyle: {
          color: value > 80 ? '#DC2626' : value > 60 ? '#F59E0B' : '#16A34A',
        },
        progress: {
          show: true,
          width: 18,
        },
        pointer: {
          show: true,
          length: '60%',
          width: 6,
        },
        axisLine: {
          lineStyle: {
            width: 18,
          },
        },
        axisTick: { show: false },
        splitLine: { show: false },
        axisLabel: { show: false },
        title: { show: true, offset: [-10, 20], fontSize: 14 },
        detail: {
          valueAnimation: true,
          fontSize: 36,
          fontWeight: 'bold',
          offsetCenter: [0, '40%'],
          formatter: '{value}',
        },
        data: [{ value, name: label }],
      }],
    }
  },
}
