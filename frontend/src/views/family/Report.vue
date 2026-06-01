<template>
  <section class="min-h-screen max-w-4xl mx-auto py-24 px-6 lg:px-12">
    <h1 class="text-elderly-2xl font-bold text-text-primary">AI 行为分析报告</h1>
    <p class="mt-4 text-elderly text-text-secondary">每周自动生成，帮助您了解长者的身心状态</p>
    <div class="mt-12 space-y-8">
      <div v-for="report in reports" :key="report.date" class="border-l-4 border-brand pl-6 py-4">
        <p class="text-sm text-text-secondary">{{ report.date }}</p>
        <h3 class="mt-2 text-elderly-xl font-semibold text-text-primary">{{ report.title }}</h3>
        <p class="mt-3 text-elderly text-text-secondary">{{ report.summary }}</p>
      </div>
    </div>
  </section>
</template>

<script setup>
const reports = [
  { date: '2026-05-31', title: '本周精神状态良好', summary: '参与太极拳活动3次，社交互动频率正常，情绪稳定。' },
  { date: '2026-05-24', title: '建议增加户外活动', summary: '本周室内活动占比较高，建议下周安排1-2次户外散步。' },
]
</script>
