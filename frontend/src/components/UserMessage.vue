<template>
  <div class="user-message">
    <div class="message-content">
      <div class="message-bubble">{{ content }}</div>
      <div class="message-time">{{ formatTime }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  content: string
  timestamp?: string
}

const props = defineProps<Props>()

const formatTime = computed(() => {
  if (!props.timestamp) return ''
  const date = new Date(props.timestamp)
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
})
</script>

<style scoped>
.user-message {
  display: flex;
  justify-content: flex-end;
  align-items: flex-start;
  max-width: 80%;
  margin-left: auto;
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  align-items: flex-end;
}

.message-bubble {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 1rem 1.25rem;
  border-radius: 1rem 1rem 0 1rem;
  color: white;
  line-height: 1.6;
  font-size: 0.9375rem;
  word-wrap: break-word;
}

.message-time {
  font-size: 0.75rem;
  color: var(--text-tertiary);
}
</style>
