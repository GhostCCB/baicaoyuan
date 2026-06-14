<template>
  <header class="admin-page-header">
    <div>
      <p class="admin-page-eyebrow">{{ eyebrow }}</p>
      <h1 class="admin-page-title">{{ title }}</h1>
      <p v-if="description" class="admin-page-description">{{ description }}</p>
    </div>
    <div v-if="$slots.actions">
      <slot name="actions" />
    </div>
  </header>
</template>

<script setup>
defineProps({
  eyebrow: { type: String, default: 'Baicaoyuan Operations' },
  title: { type: String, required: true },
  description: { type: String, default: '' },
})
</script>
