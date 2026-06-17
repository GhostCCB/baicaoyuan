import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildMetricDetailState,
  buildHealthConcernAdvice,
  buildHealthMetricCards,
  buildStepDemoSummary,
  bloodPressureText,
  filterNotificationsByElderly,
  healthDetailRoute,
  healthStatusText,
  latestRecordSummary,
  reportGenerationMode,
  resolveSelectedElderlyId,
} from '../../src/views/family/familyHealthOverviewViewModel.js'

test('bloodPressureText formats pressure only when both values exist', () => {
  assert.equal(bloodPressureText({ bloodPressureHigh: 128, bloodPressureLow: 78 }), '128/78')
  assert.equal(bloodPressureText({ bloodPressureHigh: 128 }), '--/--')
})

test('buildHealthMetricCards maps latest health status into dashboard cards', () => {
  const cards = buildHealthMetricCards({
    heartRate: 78,
    temperature: 36.5,
    bloodPressureHigh: 145,
    bloodPressureLow: 92,
    bloodOxygen: 94,
  })

  assert.equal(cards.length, 4)
  assert.equal(cards[0].label, '心率')
  assert.equal(cards[0].value, 78)
  assert.equal(cards[1].value, '145/92')
  assert.equal(cards[1].status, 'warning')
  assert.equal(cards[3].statusText, '需关注')
})

test('healthStatusText keeps backend health labels readable', () => {
  assert.equal(healthStatusText('normal'), '状态平稳')
  assert.equal(healthStatusText('attention'), '需要关注')
  assert.equal(healthStatusText('warning'), '重点关注')
  assert.equal(healthStatusText('unknown'), '待评估')
})

test('filterNotificationsByElderly keeps notifications for selected elderly only', () => {
  const result = filterNotificationsByElderly([
    { id: 1, elderlyId: 1, message: 'A' },
    { id: 2, elderlyId: 2, message: 'B' },
  ], 2)

  assert.deepEqual(result, [{ id: 2, elderlyId: 2, message: 'B' }])
})

test('latestRecordSummary describes record freshness', () => {
  assert.equal(latestRecordSummary('2026-06-08T08:30:00'), '最近同步：2026-06-08 08:30')
  assert.equal(latestRecordSummary(null), '暂无设备同步记录')
})

test('resolveSelectedElderlyId prefers a bound elderly id from the route', () => {
  const elderlyList = [{ id: 1 }, { id: 2 }]

  assert.equal(resolveSelectedElderlyId(elderlyList, '2'), 2)
  assert.equal(resolveSelectedElderlyId(elderlyList, '99'), 1)
  assert.equal(resolveSelectedElderlyId([], '2'), null)
})

test('healthDetailRoute carries the selected elderly id to detail pages', () => {
  assert.deepEqual(healthDetailRoute('/family/health/heart', 2), {
    path: '/family/health/heart',
    query: { elderlyId: 2 },
  })
  assert.deepEqual(healthDetailRoute('/family/health/heart', null), {
    path: '/family/health/heart',
    query: {},
  })
})

test('buildHealthConcernAdvice explains abnormal metrics with family actions', () => {
  const advice = buildHealthConcernAdvice({
    heartRate: 108,
    temperature: 36.6,
    bloodPressureHigh: 145,
    bloodPressureLow: 92,
    bloodOxygen: 93,
  })

  assert.deepEqual(advice.map(item => item.metric), ['心率', '血压', '血氧'])
  assert.equal(advice[0].title, '心率偏高')
  assert.equal(advice[1].action, '建议联系护工确认老人是否已复测，并关注是否伴随头晕、胸闷等不适。')
  assert.equal(advice[2].level, 'warning')

  const normal = buildHealthConcernAdvice({ heartRate: 76, temperature: 36.4, bloodOxygen: 98 })
  assert.deepEqual(normal, [{
    metric: '整体状态',
    title: '当前指标平稳',
    level: 'normal',
    action: '保持日常观察，若老人主诉不适或设备长时间未同步，可联系护工确认。',
  }])
})

test('buildMetricDetailState keeps detail pages consistent about source and abnormal values', () => {
  assert.deepEqual(buildMetricDetailState('heartRate', {
    heartRate: 108,
    dataSource: 'demo',
  }), {
    label: '心率偏高',
    level: 'warning',
    sourceLabel: '演示数据',
    sourceType: 'info',
    note: '该指标高于建议范围，建议联系护工确认是否已复测。',
  })

  assert.deepEqual(buildMetricDetailState('temperature', {
    temperature: 36.5,
    dataSource: 'device',
  }), {
    label: '正常',
    level: 'normal',
    sourceLabel: '设备数据',
    sourceType: 'success',
    note: '当前指标处于建议范围内，继续保持日常观察。',
  })

  assert.deepEqual(buildMetricDetailState('bloodPressure', {}), {
    label: '待同步',
    level: 'info',
    sourceLabel: '暂无设备数据',
    sourceType: 'warning',
    note: '当前暂无设备同步记录，页面保留空状态，接入设备后会自动显示真实数据。',
  })
})

test('buildStepDemoSummary labels demo steps when no device data exists', () => {
  const demo = buildStepDemoSummary({})

  assert.equal(demo.sourceLabel, '演示数据')
  assert.equal(demo.value, '4,280')
  assert.equal(demo.statusText, '演示数据 · 设备暂未接入')
  assert.equal(demo.distanceText, '约 3.0 公里')

  const synced = buildStepDemoSummary({ steps: 6200 })
  assert.equal(synced.sourceLabel, '设备数据')
  assert.equal(synced.value, '6,200')
  assert.equal(synced.distanceText, '约 4.3 公里')
})

test('reportGenerationMode distinguishes demo reports from future AI output', () => {
  assert.deepEqual(reportGenerationMode({}), {
    label: 'Demo 规则生成',
    type: 'info',
    description: '当前报告由本地演示规则生成，用于展示报告流程；后续可替换为真实 AI 分析。',
  })
  assert.deepEqual(reportGenerationMode({ source: 'ai' }), {
    label: 'AI 生成',
    type: 'success',
    description: '该报告来自 AI 服务分析结果。',
  })
  assert.deepEqual(reportGenerationMode({ aiGenerated: 'ai' }), {
    label: 'AI 生成',
    type: 'success',
    description: '该报告来自 AI 服务分析结果。',
  })
  assert.deepEqual(reportGenerationMode({ aiGenerated: 'true' }), {
    label: 'AI 生成',
    type: 'success',
    description: '该报告来自 AI 服务分析结果。',
  })
})
