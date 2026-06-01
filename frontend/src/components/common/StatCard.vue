<template>
  <el-card class="stat-card" shadow="hover">
    <div class="stat-content">
      <div class="stat-icon" :style="{ background: iconBg }">
        <el-icon :size="24" :color="iconColor">
          <component :is="icon" />
        </el-icon>
      </div>
      <div class="stat-info">
        <p class="stat-label">{{ label }}</p>
        <p class="stat-value">{{ displayValue }}</p>
        <p v-if="suffix" class="stat-suffix">{{ suffix }}</p>
      </div>
    </div>
    <div v-if="$slots.footer" class="stat-footer">
      <slot name="footer" />
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  icon: {
    type: [String, Object],
    required: true,
  },
  label: {
    type: String,
    required: true,
  },
  value: {
    type: [Number, String],
    required: true,
  },
  suffix: {
    type: String,
    default: '',
  },
  iconBg: {
    type: String,
    default: '#E6F0FF',
  },
  iconColor: {
    type: String,
    default: '#0051FF',
  },
  loading: {
    type: Boolean,
    default: false,
  },
})

const displayValue = computed(() => {
  if (props.loading) return '--'
  return props.value
})
</script>

<style scoped>
.stat-card {
  height: 100%;
}

.stat-content {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-label {
  font-size: 14px;
  color: #737373;
  margin: 0 0 4px 0;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #171717;
  margin: 0;
  line-height: 1.2;
}

.stat-suffix {
  font-size: 12px;
  color: #737373;
  margin: 2px 0 0 0;
}

.stat-footer {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #E5E5E5;
}
</style>
