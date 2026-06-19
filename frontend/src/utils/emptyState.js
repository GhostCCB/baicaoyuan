export const EMPTY_STATE_PRESETS = Object.freeze({
  default: Object.freeze({
    title: '暂无数据',
    description: '当前没有可展示内容，请稍后再试。',
  }),
  table: Object.freeze({
    title: '暂无数据',
    description: '当前筛选条件下没有可展示记录，请调整筛选条件或稍后再试。',
  }),
  list: Object.freeze({
    title: '暂无记录',
    description: '新的业务记录产生后会显示在这里。',
  }),
  chart: Object.freeze({
    title: '暂无趋势数据',
    description: '设备接入并产生记录后，这里会展示趋势变化。',
  }),
  message: Object.freeze({
    title: '暂无消息',
    description: '新的家属留言、护工回复或系统通知会显示在这里。',
  }),
  relation: Object.freeze({
    title: '暂无绑定关系',
    description: '完成老人、家属或护工绑定后，会显示对应关系。',
  }),
  device: Object.freeze({
    title: '暂无设备数据',
    description: '当前为演示数据，接入真实设备后会自动同步最新记录。',
  }),
})

export function getEmptyState(type = 'default', overrides = {}) {
  const preset = EMPTY_STATE_PRESETS[type] || EMPTY_STATE_PRESETS.default
  return {
    ...preset,
    ...overrides,
  }
}

export function emptyText(type = 'default') {
  return getEmptyState(type).title
}
