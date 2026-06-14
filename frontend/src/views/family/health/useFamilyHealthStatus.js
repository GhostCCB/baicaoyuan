import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getElderlyStatus, getHealthTrend, getMyElderly } from '@/api/family'
import { resolveSelectedElderlyId } from '@/views/family/familyHealthOverviewViewModel'

export {
  formatHealthLabel,
  formatPercent,
  formatRecordTime,
  formatValue,
} from './formatters.js'

export function useFamilyHealthStatus() {
  const route = useRoute()
  const userStore = useUserStore()
  const isLoggedIn = computed(() => !!localStorage.getItem('token') || !!userStore.token)
  const elderlyList = ref([])
  const selectedElderlyId = ref(null)
  const healthStatus = ref(null)
  const healthTrend = ref([])
  const loading = ref(false)

  const selectedElderly = computed(() =>
    elderlyList.value.find(item => item.id === selectedElderlyId.value) || null,
  )

  onMounted(() => {
    if (isLoggedIn.value) {
      loadHealthStatus()
    }
  })

  async function loadHealthStatus() {
    loading.value = true
    try {
      const elderlyRes = await getMyElderly()
      elderlyList.value = Array.isArray(elderlyRes.data) ? elderlyRes.data : []
      selectedElderlyId.value = resolveSelectedElderlyId(elderlyList.value, route.query.elderlyId)

      if (!selectedElderlyId.value) {
        healthStatus.value = null
        return
      }

      const statusRes = await getElderlyStatus(selectedElderlyId.value)
      healthStatus.value = statusRes.data || null
      const trendRes = await getHealthTrend(selectedElderlyId.value, 'week')
      healthTrend.value = Array.isArray(trendRes.data) ? trendRes.data : []
    } catch (error) {
      healthStatus.value = null
      healthTrend.value = []
      ElMessage.error(error.message || '健康数据加载失败')
    } finally {
      loading.value = false
    }
  }

  return {
    isLoggedIn,
    loading,
    healthStatus,
    healthTrend,
    selectedElderly,
  }
}
