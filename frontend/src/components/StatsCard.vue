<template>
  <section class="card">
    <header>
      <span class="label">{{ label }}</span>
      <slot name="icon"></slot>
    </header>
    <div class="value">{{ value }}</div>
    <footer v-if="subtitle" class="subtitle">{{ subtitle }}</footer>
  </section>
</template>

<script setup>
defineProps({
  label: {
    type: String,
    required: true
  },
  value: {
    type: [String, Number],
    default: ''
  },
  subtitle: {
    type: String,
    default: ''
  }
});
</script>

<style scoped>
.card {
  background: linear-gradient(180deg, #ffffff 0%, #f9fafb 40%, #f3f4f6 100%);
  border-radius: 18px;
  padding: 20px 22px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 120px;
  box-shadow: 0 12px 30px rgba(15, 23, 42, 0.06);
}

header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.label {
  font-size: 0.95rem;
  color: #6b7280;
}

.value {
  font-size: 2.4rem;
  font-weight: 700;
  color: #111827;
  letter-spacing: -0.02em;
}

.subtitle {
  font-size: 0.85rem;
  color: #4b5563;
}
</style>
