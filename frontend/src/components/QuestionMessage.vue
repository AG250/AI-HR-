<template>
  <div class="question-message">
    <div class="message-avatar">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <path d="M12 2a2 2 0 0 1 2 2v2a2 2 0 0 1-2 2 2 2 0 0 1-2-2V4a2 2 0 0 1 2-2z"></path>
        <path d="M12 8c-2.21 0-4 1.79-4 4v8h8v-8c0-2.21-1.79-4-4-4z"></path>
        <path d="M12 8v8"></path>
      </svg>
    </div>
    <div class="message-content">
      <div class="message-sender">
        AI 面试官
        <span v-if="isFollowup" class="followup-badge">追问</span>
      </div>
      <div class="message-bubble">{{ content }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  content: string
  isFollowup?: boolean
}

defineProps<Props>()
</script>

<style scoped>
.question-message {
  display: flex;
  gap: 0.75rem;
  align-items: flex-start;
  max-width: 80%;
}

.message-avatar {
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: white;
}

.message-avatar svg {
  width: 1.25rem;
  height: 1.25rem;
}

.message-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.message-sender {
  font-size: 0.75rem;
  color: var(--text-tertiary);
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.followup-badge {
  display: inline-flex;
  align-items: center;
  padding: 0.125rem 0.5rem;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  font-size: 0.6875rem;
  font-weight: 600;
  border-radius: 9999px;
  text-transform: uppercase;
  letter-spacing: 0.025em;
}

.message-bubble {
  background: var(--bg-tertiary);
  padding: 1rem 1.25rem;
  border-radius: 1rem 1rem 1rem 0;
  color: var(--text-primary);
  line-height: 1.6;
  font-size: 0.9375rem;
  word-wrap: break-word;
}
</style>
