import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useHealthStore = defineStore('health', () => {
  // 实时健康数据
  const realtimeData = ref({})
  // 健康告警列表
  const alerts = ref([])
  // WebSocket连接状态
  const wsConnected = ref(false)

  /**
   * 更新实时数据
   */
  function updateRealtimeData(elderlyId, data) {
    realtimeData.value[elderlyId] = {
      ...realtimeData.value[elderlyId],
      ...data,
      updateTime: Date.now(),
    }
  }

  /**
   * 添加告警
   */
  function addAlert(alert) {
    alerts.value.unshift(alert)
  }

  /**
   * 标记告警已处理
   */
  function resolveAlert(alertId) {
    const alert = alerts.value.find(a => a.id === alertId)
    if (alert) {
      alert.status = 'resolved'
    }
  }

  /**
   * 清空告警
   */
  function clearAlerts() {
    alerts.value = []
  }

  /**
   * 设置WebSocket连接状态
   */
  function setWsConnected(connected) {
    wsConnected.value = connected
  }

  return {
    realtimeData,
    alerts,
    wsConnected,
    updateRealtimeData,
    addAlert,
    resolveAlert,
    clearAlerts,
    setWsConnected,
  }
})
