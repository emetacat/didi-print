<template>
  <Teleport to="body">
    <transition name="fade">
      <div v-if="open" class="modal-overlay" @click.self="$emit('close')">
        <div class="modal">
          <header class="modal-header">
            <h2>{{ title }}</h2>
            <button class="close" @click="$emit('close')">×</button>
          </header>
          <section class="modal-body">
            <slot></slot>
          </section>
          <footer v-if="$slots.footer" class="modal-footer">
            <slot name="footer"></slot>
          </footer>
        </div>
      </div>
    </transition>
  </Teleport>
</template>

<script setup>
defineProps({
  open: {
    type: Boolean,
    default: false
  },
  title: {
    type: String,
    default: ''
  }
});

defineEmits(['close']);
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(6px);
  z-index: 1000;
  padding: 24px;
}

.modal {
  width: min(680px, 100%);
  background: #fff;
  border-radius: 22px;
  box-shadow: 0 32px 80px rgba(15, 23, 42, 0.35);
  display: flex;
  flex-direction: column;
  max-height: calc(100vh - 80px);
}

.modal-header,
.modal-footer {
  padding: 22px 28px;
  border-bottom: 1px solid rgba(15, 23, 42, 0.08);
}

.modal-footer {
  border-top: 1px solid rgba(15, 23, 42, 0.08);
  border-bottom: none;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.modal-body {
  padding: 24px 28px 32px;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.modal-header h2 {
  margin: 0;
  font-size: 1.3rem;
  color: #111827;
}

.close {
  border: none;
  background: none;
  font-size: 1.8rem;
  cursor: pointer;
  color: #6b7280;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
