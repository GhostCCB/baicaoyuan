import { ref, onMounted, onUnmounted } from 'vue'
import SockJS from 'sockjs-client'
import stompModule from 'stompjs/lib/stomp.js'
import { ElMessage } from 'element-plus'
import { useHealthStore } from '@/stores/health'
import {
  caregiverTasksTopic,
  familyMessagesTopic,
  parseRealtimeMessage,
} from './realtimeEvents'

const Stomp = stompModule.Stomp || stompModule

/**
 * WebSocket连接管理
 */
export function useWebSocket(options = {}) {
  const stompClient = ref(null)
  const connected = ref(false)
  const healthStore = useHealthStore()
  const subscriptions = ref([])
  const autoConnect = options.autoConnect !== false

  const WS_URL = import.meta.env.VITE_WS_URL || 'http://localhost:8080/ws'

  /**
   * 连接WebSocket
   */
  function connect() {
    if (connected.value) return

    const socket = SockJS(WS_URL)
    stompClient.value = Stomp.over(socket)

    stompClient.value.connect(
      {},
      () => {
        connected.value = true
        healthStore.setWsConnected(true)
        console.log('WebSocket connected')
      },
      (error) => {
        connected.value = false
        healthStore.setWsConnected(false)
        console.error('WebSocket connection error:', error)
        setTimeout(connect, 5000)
      }
    )
  }

  /**
   * 断开连接
   */
  function disconnect() {
    if (stompClient.value) {
      subscriptions.value.forEach(sub => sub.unsubscribe())
      subscriptions.value = []
      stompClient.value.disconnect()
      stompClient.value = null
      connected.value = false
      healthStore.setWsConnected(false)
    }
  }

  /**
   * 订阅健康数据
   */
  function subscribeHealthData(elderlyId, callback) {
    if (!stompClient.value || !connected.value) {
      ElMessage.warning('WebSocket未连接')
      return
    }

    const sub = stompClient.value.subscribe(
      `/topic/health/${elderlyId}`,
      (message) => {
        const event = parseRealtimeMessage(message, 'health_data')
        if (!event) return
        const data = event.data
        healthStore.updateRealtimeData(elderlyId, data)
        callback?.(data, event)
      }
    )
    subscriptions.value.push(sub)
    return sub
  }

  /**
   * 订阅告警消息
   */
  function subscribeAlerts(callback) {
    if (!stompClient.value || !connected.value) {
      ElMessage.warning('WebSocket未连接')
      return
    }

    const sub = stompClient.value.subscribe(
      '/topic/alerts',
      (message) => {
        const event = parseRealtimeMessage(message, 'health_alert')
        if (!event) return
        const alert = event.data
        healthStore.addAlert(alert)
        ElMessage.error(`告警: ${alert.message || '健康预警'}`)
        callback?.(alert, event)
      }
    )
    subscriptions.value.push(sub)
    return sub
  }

  /**
   * 订阅护工任务变化
   */
  function subscribeCaregiverTasks(caregiverId, callback) {
    if (!stompClient.value || !connected.value) {
      ElMessage.warning('WebSocket未连接')
      return
    }

    const sub = stompClient.value.subscribe(
      caregiverTasksTopic(caregiverId),
      (message) => {
        const event = parseRealtimeMessage(message, 'task_updated')
        if (!event) return
        callback?.(event.data, event)
      },
    )
    subscriptions.value.push(sub)
    return sub
  }

  /**
   * 订阅家属消息回复
   */
  function subscribeFamilyMessages(familyUserId, callback) {
    if (!stompClient.value || !connected.value) {
      ElMessage.warning('WebSocket未连接')
      return
    }

    const sub = stompClient.value.subscribe(
      familyMessagesTopic(familyUserId),
      (message) => {
        const event = parseRealtimeMessage(message, 'message_updated')
        if (!event) return
        callback?.(event.data, event)
      },
    )
    subscriptions.value.push(sub)
    return sub
  }

  /**
   * 发送消息
   */
  function send(destination, body) {
    if (!stompClient.value || !connected.value) {
      ElMessage.warning('WebSocket未连接')
      return
    }
    stompClient.value.send(destination, {}, JSON.stringify(body))
  }

  onMounted(() => {
    if (autoConnect) {
      connect()
    }
  })

  onUnmounted(() => {
    disconnect()
  })

  return {
    connected,
    connect,
    disconnect,
    subscribeHealthData,
    subscribeAlerts,
    subscribeCaregiverTasks,
    subscribeFamilyMessages,
    send,
  }
}
