import { ref, onMounted } from 'vue'

/**
 * 分页组合式函数
 */
export function usePagination(api, options = {}) {
  const {
    immediate = true,
    pageSize = 10,
    currentPageKey = 'current',
    pageSizeKey = 'size',
    dataKey = 'data.records',
    totalKey = 'data.total',
  } = options

  const loading = ref(false)
  const data = ref([])
  const total = ref(0)
  const currentPage = ref(1)
  const pageSizeRef = ref(pageSize)

  /**
   * 获取数据
   */
  async function fetchData(extraParams = {}) {
    loading.value = true
    try {
      const params = {
        [currentPageKey]: currentPage.value,
        [pageSizeKey]: pageSizeRef.value,
        ...extraParams,
      }
      const res = await api(params)

      // 支持函数形式获取数据
      const rawData = typeof dataKey === 'function' ? dataKey(res) : res[dataKey]
      const rawTotal = typeof totalKey === 'function' ? totalKey(res) : res[totalKey]

      data.value = rawData || []
      total.value = rawTotal || 0
      return res
    } finally {
      loading.value = false
    }
  }

  /**
   * 刷新当前页
   */
  function refresh() {
    return fetchData()
  }

  /**
   * 重置到第一页并刷新
   */
  function reset() {
    currentPage.value = 1
    return fetchData()
  }

  /**
   * 切换页码
   */
  function onPageChange(page) {
    currentPage.value = page
    return fetchData()
  }

  /**
   * 切换每页条数
   */
  function onSizeChange(size) {
    pageSizeRef.value = size
    currentPage.value = 1
    return fetchData()
  }

  if (immediate) {
    onMounted(() => fetchData())
  }

  return {
    loading,
    data,
    total,
    currentPage,
    pageSize: pageSizeRef,
    fetchData,
    refresh,
    reset,
    onPageChange,
    onSizeChange,
  }
}
