<template>
  <div class="pagination">
    <button
      class="nav"
      :disabled="page <= 1"
      @click="$emit('update:page', page - 1)"
    >
      上一页
    </button>
    <div class="info">
      第
      <input
        type="number"
        :value="page"
        min="1"
        @change="onPageChange($event.target.value)"
      />
      页 / 共 {{ pageCount }} 页
    </div>
    <button
      class="nav"
      :disabled="page >= pageCount"
      @click="$emit('update:page', page + 1)"
    >
      下一页
    </button>
  </div>
</template>

<script setup>
import { computed } from 'vue';

const props = defineProps({
  page: {
    type: Number,
    required: true
  },
  size: {
    type: Number,
    required: true
  },
  total: {
    type: Number,
    required: true
  }
});

const emit = defineEmits(['update:page']);

const pageCount = computed(() => {
  if (!props.total) return 1;
  return Math.max(1, Math.ceil(props.total / props.size));
});

function onPageChange(value) {
  const next = Number(value);
  if (!Number.isInteger(next) || next < 1 || next > pageCount.value) {
    return;
  }
  emit('update:page', next);
}
</script>

<style scoped>
.pagination {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 16px;
  margin-top: 16px;
  font-size: 0.9rem;
  color: #4b5563;
}

.nav {
  border: none;
  background-color: #1d4ed8;
  color: #fff;
  padding: 8px 16px;
  border-radius: 999px;
  cursor: pointer;
  font-weight: 600;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.nav:disabled {
  background-color: rgba(59, 130, 246, 0.3);
  cursor: not-allowed;
  box-shadow: none;
  transform: none;
}

.nav:not(:disabled):hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 24px rgba(59, 130, 246, 0.2);
}

.info input {
  width: 60px;
  margin: 0 8px;
  padding: 6px 8px;
  border-radius: 8px;
  border: 1px solid rgba(59, 130, 246, 0.3);
  text-align: center;
}
</style>
