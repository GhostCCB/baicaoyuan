<template>
  <div class="elderly-page">
    <section class="elderly-hero">
      <p class="eyebrow">今日活动</p>
      <h1>想参加什么活动？</h1>
      <p>这里会展示适合您的活动。需要报名或行动不便时，可以一键请护工协助。</p>
    </section>

    <section class="activity-grid">
      <article v-for="activity in activities" :key="activity.title" class="activity-card">
        <span class="activity-card__time">{{ activity.time }}</span>
        <h2>{{ activity.title }}</h2>
        <p>{{ activity.description }}</p>
        <div class="activity-card__meta">
          <span>{{ activity.location }}</span>
          <strong>{{ activity.level }}</strong>
        </div>
        <button type="button" @click="requestHelp(activity.title)">
          请护工帮我参加
        </button>
      </article>
    </section>

    <section class="assist-card">
      <h2>护工协助说明</h2>
      <p>如果您看不清、不会操作，或行动不便，可以让当班护工代您选择活动。系统后续会记录“由谁协助、何时协助、参加哪个活动”。</p>
    </section>
  </div>
</template>

<script setup>
import { ElMessage } from 'element-plus'

const activities = [
  {
    time: '09:30',
    title: '晨间舒展操',
    description: '轻柔拉伸和呼吸训练，适合多数长者。',
    location: '一楼康复区',
    level: '低强度',
  },
  {
    time: '13:30',
    title: '午后太极',
    description: '由护工带领热身，节奏缓慢、安全可控。',
    location: '一楼活动厅',
    level: '中低强度',
  },
  {
    time: '15:00',
    title: '书法雅集',
    description: '练习基础笔画，也可以只观看和交流。',
    location: '书画室',
    level: '静态活动',
  },
]

function requestHelp(title) {
  ElMessage.success(`已记录协助请求：${title}`)
}
</script>

<style scoped>
.elderly-page {
  display: grid;
  gap: 28px;
}

.elderly-hero,
.assist-card,
.activity-card {
  border-radius: 28px;
  background: #ffffff;
  box-shadow: 0 16px 36px rgba(31, 122, 77, 0.08);
}

.elderly-hero {
  padding: clamp(28px, 5vw, 48px);
}

.eyebrow {
  margin: 0 0 10px;
  color: #1f7a4d;
  font-weight: 900;
  letter-spacing: 0.16em;
}

.elderly-hero h1 {
  margin: 0;
  font-size: clamp(2.4rem, 6vw, 4.4rem);
  line-height: 1.05;
}

.elderly-hero p,
.assist-card p,
.activity-card p {
  color: #52615b;
  line-height: 1.8;
}

.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 18px;
}

.activity-card {
  display: grid;
  gap: 14px;
  padding: 26px;
}

.activity-card__time {
  color: #1f7a4d;
  font-size: 1.35em;
  font-weight: 900;
}

.activity-card h2,
.assist-card h2 {
  margin: 0;
  font-size: 1.7em;
}

.activity-card__meta {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  color: #52615b;
}

.activity-card button {
  min-height: 58px;
  border: 0;
  border-radius: 18px;
  background: #1f7a4d;
  color: #ffffff;
  font: inherit;
  font-weight: 900;
  cursor: pointer;
}

.assist-card {
  padding: 28px;
}
</style>
