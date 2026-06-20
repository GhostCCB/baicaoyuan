export function createApiError(payload = {}, status, fallback = '请求失败') {
  const message = payload?.msg || payload?.message || fallback
  const error = new Error(message)
  error.name = 'ApiError'
  error.code = payload?.code
  error.status = status
  error.data = payload?.data
  error.payload = payload
  return error
}

export function normalizeApiError(error, fallback = '请求失败') {
  const response = error?.response
  const payload = response?.data

  if (payload && typeof payload === 'object') {
    const apiError = createApiError(payload, response.status, error?.message || fallback)
    apiError.response = response
    apiError.originalError = error
    return apiError
  }

  if (error instanceof Error) {
    const apiError = new Error(error.message || fallback)
    apiError.name = 'ApiError'
    apiError.originalError = error
    return apiError
  }

  return createApiError({}, undefined, fallback)
}

export function apiErrorMessage(error, fallback = '请求失败') {
  if (error instanceof Error && error.message) {
    return error.message
  }

  const payload = error?.response?.data
  if (payload && typeof payload === 'object') {
    return payload.msg || payload.message || fallback
  }

  return fallback
}
