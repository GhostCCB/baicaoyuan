import test from 'node:test'
import assert from 'node:assert/strict'

import {
  EMPTY_STATE_PRESETS,
  emptyText,
  getEmptyState,
} from '../../src/utils/emptyState.js'

test('getEmptyState provides stable copy for common empty surfaces', () => {
  assert.deepEqual(getEmptyState('table'), {
    title: '暂无数据',
    description: '当前筛选条件下没有可展示记录，请调整筛选条件或稍后再试。',
  })
  assert.deepEqual(getEmptyState('chart'), {
    title: '暂无趋势数据',
    description: '设备接入并产生记录后，这里会展示趋势变化。',
  })
  assert.deepEqual(getEmptyState('message'), {
    title: '暂无消息',
    description: '新的家属留言、护工回复或系统通知会显示在这里。',
  })
})

test('getEmptyState supports local overrides without mutating presets', () => {
  const overridden = getEmptyState('device', {
    title: '暂无实时血压',
    actionText: '刷新数据',
  })

  assert.deepEqual(overridden, {
    title: '暂无实时血压',
    description: '当前为演示数据，接入真实设备后会自动同步最新记录。',
    actionText: '刷新数据',
  })
  assert.equal(EMPTY_STATE_PRESETS.device.title, '暂无设备数据')
  assert.equal(emptyText('unknown'), '暂无数据')
  assert.equal(emptyText('relation'), '暂无绑定关系')
})
