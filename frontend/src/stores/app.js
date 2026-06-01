import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  // 侧边栏折叠状态
  const sidebarCollapsed = ref(false)
  // 全局加载状态
  const loading = ref(false)
  // 告警数量
  const alertCount = ref(0)
  // 主题
  const theme = ref('light')

  /**
   * 切换侧边栏
   */
  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  /**
   * 设置加载状态
   */
  function setLoading(value) {
    loading.value = value
  }

  /**
   * 设置告警数量
   */
  function setAlertCount(count) {
    alertCount.value = count
  }

  /**
   * 设置主题
   */
  function setTheme(value) {
    theme.value = value
    document.documentElement.classList.toggle('dark', value === 'dark')
  }

  return {
    sidebarCollapsed,
    loading,
    alertCount,
    theme,
    toggleSidebar,
    setLoading,
    setAlertCount,
    setTheme,
  }
})
