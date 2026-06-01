import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { PERMISSION } from '@/utils/constants'

/**
 * 权限验证钩子
 */
export function usePermission() {
  const userStore = useUserStore()

  /**
   * 检查是否有权限
   */
  function hasPermission(permission) {
    if (!permission) return true
    return userStore.roles.includes(permission)
  }

  /**
   * 检查是否有任意权限
   */
  function hasAnyPermission(...permissions) {
    if (!permissions.length) return true
    return permissions.some(p => userStore.roles.includes(p))
  }

  /**
   * 检查是否有所有权限
   */
  function hasAllPermissions(...permissions) {
    if (!permissions.length) return true
    return permissions.every(p => userStore.roles.includes(p))
  }

  /**
   * 是否为管理员
   */
  const isAdmin = computed(() => hasPermission(PERMISSION.ADMIN))

  /**
   * 是否为中心管理员
   */
  const isCenterAdmin = computed(() => hasPermission(PERMISSION.CENTER_ADMIN))

  /**
   * 是否为护工
   */
  const isCaregiver = computed(() => hasPermission(PERMISSION.CAREGIVER))

  /**
   * 是否为家属
   */
  const isFamily = computed(() => hasPermission(PERMISSION.FAMILY))

  /**
   * 是否为老人
   */
  const isElderly = computed(() => hasPermission(PERMISSION.ELDERLY))

  return {
    hasPermission,
    hasAnyPermission,
    hasAllPermissions,
    isAdmin,
    isCenterAdmin,
    isCaregiver,
    isFamily,
    isElderly,
  }
}

/**
 * 路由守卫辅助
 */
export function useAuthGuard() {
  const router = useRouter()
  const userStore = useUserStore()

  /**
   * 检查是否已登录
   */
  function isAuthenticated() {
    return !!userStore.token
  }

  /**
   * 检查是否有指定角色
   */
  function hasRole(role) {
    return userStore.roles.includes(role)
  }

  /**
   * 获取默认跳转路径
   */
  function getDefaultRedirectPath() {
    const { isAdmin, isCenterAdmin, isCaregiver, isFamily, isElderly } = usePermission()
    if (isAdmin.value) return '/admin'
    if (isCenterAdmin.value) return '/center'
    if (isCaregiver.value) return '/caregiver'
    if (isFamily.value) return '/family'
    if (isElderly.value) return '/elderly'
    return '/login'
  }

  /**
   * 跳转登录
   */
  function redirectToLogin() {
    router.push('/login')
  }

  return {
    isAuthenticated,
    hasRole,
    getDefaultRedirectPath,
    redirectToLogin,
  }
}
