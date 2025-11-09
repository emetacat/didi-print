<template>
  <div class="table-shell">
    <table>
      <thead>
        <tr>
          <th v-for="col in columns" :key="col.key" :style="columnStyle(col)">
            {{ col.label }}
          </th>
        </tr>
      </thead>
      <tbody v-if="!loading && rows.length">
        <tr v-for="row in rows" :key="rowKey(row)">
          <td v-for="col in columns" :key="col.key" :data-label="col.label">
            <slot :name="`cell-${col.key}`" :value="row[col.key]" :row="row">
              {{ formatValue(row[col.key]) }}
            </slot>
          </td>
        </tr>
      </tbody>
      <tbody v-else-if="loading">
        <tr>
          <td :colspan="columns.length" class="table-empty">数据加载中...</td>
        </tr>
      </tbody>
      <tbody v-else>
        <tr>
          <td :colspan="columns.length" class="table-empty">{{ emptyText }}</td>
        </tr>
      </tbody>
    </table>
  </div>
  <div v-if="loading" class="loading-progress">
    <div class="bar"></div>
  </div>
</template>

<script setup>
const props = defineProps({
  columns: {
    type: Array,
    required: true
  },
  rows: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  },
  emptyText: {
    type: String,
    default: '暂无数据'
  },
  rowKeyField: {
    type: String,
    default: 'id'
  }
});

function rowKey(row) {
  if (typeof row === 'object' && row !== null) {
    return row[props.rowKeyField] ?? JSON.stringify(row);
  }
  return row;
}

function formatValue(value) {
  if (value === null || value === undefined) {
    return '—';
  }
  if (typeof value === 'boolean') {
    return value ? '是' : '否';
  }
  return value;
}

function columnStyle(col) {
  if (!col.width) return undefined;
  return {
    width: typeof col.width === 'number' ? `${col.width}px` : col.width
  };
}
</script>

<style scoped>
.table-shell {
  overflow-x: auto;
  border-radius: 18px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  background: #fff;
  box-shadow: 0 12px 30px rgba(15, 23, 42, 0.05);
}

table {
  width: 100%;
  border-collapse: collapse;
  min-width: 720px;
}

th {
  text-align: left;
  font-size: 0.85rem;
  letter-spacing: 0.02em;
  text-transform: uppercase;
  color: #6b7280;
  padding: 16px 18px;
  border-bottom: 1px solid rgba(15, 23, 42, 0.08);
  background-color: #f9fafb;
}

td {
  padding: 18px;
  font-size: 0.95rem;
  color: #1f2937;
  border-bottom: 1px solid rgba(15, 23, 42, 0.06);
}

tbody tr:hover td {
  background-color: rgba(59, 130, 246, 0.08);
}

.table-empty {
  text-align: center;
  color: #9ca3af;
  padding: 36px 0;
  font-size: 0.95rem;
}

.loading-progress {
  margin-top: 8px;
  height: 4px;
  width: 100%;
  background-color: rgba(59, 130, 246, 0.2);
  border-radius: 999px;
  overflow: hidden;
}

.loading-progress .bar {
  width: 40%;
  height: 100%;
  background-color: #2563eb;
  animation: indeterminate 1.4s infinite;
}

@keyframes indeterminate {
  0% {
    transform: translateX(-100%);
  }
  50% {
    transform: translateX(20%);
  }
  100% {
    transform: translateX(120%);
  }
}

@media (max-width: 768px) {
  table {
    min-width: 100%;
  }
  th {
    font-size: 0.75rem;
    padding: 14px;
  }
  td {
    padding: 12px 14px;
  }
}
</style>
