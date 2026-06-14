export function toTimeLabel(recordTime) {
  if (!recordTime) {
    return ''
  }
  return String(recordTime).replace('T', ' ').slice(5, 16)
}

export function buildHeartRateTrendOption(records = []) {
  return {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>心率：{c} 次/分',
    },
    grid: {
      left: 42,
      right: 18,
      top: 28,
      bottom: 34,
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: records.map(item => toTimeLabel(item.recordTime)),
      axisLabel: { color: '#6b7280', fontSize: 11 },
      axisLine: { lineStyle: { color: '#e5e7eb' } },
    },
    yAxis: {
      type: 'value',
      min: 50,
      max: 110,
      axisLabel: { color: '#6b7280', fontSize: 11 },
      splitLine: { lineStyle: { color: '#edf2f0' } },
    },
    series: [
      {
        name: '心率',
        type: 'line',
        smooth: true,
        symbolSize: 7,
        data: records.map(item => item.heartRate),
        lineStyle: { color: '#16a34a', width: 3 },
        itemStyle: { color: '#16a34a' },
        areaStyle: { color: 'rgba(22, 163, 74, 0.1)' },
      },
    ],
  }
}

export function buildHealthTrendRows(records = []) {
  return records.map(item => ({
    time: toTimeLabel(item.recordTime),
    heartRate: item.heartRate ?? '--',
    temperature: item.temperature ?? '--',
    bloodPressure: item.bloodPressureHigh && item.bloodPressureLow
      ? `${item.bloodPressureHigh}/${item.bloodPressureLow}`
      : '--/--',
    bloodOxygen: item.bloodOxygen === null || item.bloodOxygen === undefined ? '--' : `${item.bloodOxygen}%`,
    status: item.status === 'warning' ? '需关注' : '正常',
  }))
}
