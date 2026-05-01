<template>
  <div class="chat-input">
    <div class="input-wrapper">
      <textarea
        v-model="inputValue"
        class="input-field"
        :placeholder="placeholder"
        :disabled="disabled"
        :readonly="loading"
        rows="1"
        @keydown="handleKeyDown"
        @input="autoResize"
      ></textarea>
      <button
        class="send-button"
        :class="{ 'loading': loading, 'disabled': !canSend }"
        :disabled="!canSend || loading"
        @click="handleSend"
      >
        <svg v-if="!loading" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="22" y1="2" x2="11" y2="13"></line>
          <polygon points="22 2 15 22 11 13 2 9 22 2"></polygon>
        </svg>
        <svg v-else class="spinner" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="10" stroke-opacity="0.25"></circle>
          <path d="M12 2a10 10 0 0 1 10 10" stroke-opacity="1"></path>
        </svg>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, watch } from 'vue'

interface Props {
  modelValue: string
  loading?: boolean
  disabled?: boolean
  placeholder?: string
}

interface Emits {
  (e: 'update:modelValue', value: string): void
  (e: 'send'): void
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  disabled: false,
  placeholder: '输入回答...'
})

const emit = defineEmits<Emits>()

const inputValue = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const canSend = computed(() => {
  return inputValue.value.trim().length > 0 && !props.disabled
})

const handleSend = () => {
  console.log('ChatInput handleSend 被调用')
  console.log('canSend:', canSend.value)
  if (canSend.value) {
    console.log('触发 send 事件')
    emit('send')
  } else {
    console.log('canSend 为 false，不触发事件')
  }
}

const handleKeyDown = (event: KeyboardEvent) => {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    handleSend()
  }
}

const autoResize = (event: Event) => {
  const target = event.target as HTMLTextAreaElement
  target.style.height = 'auto'
  target.style.height = Math.min(target.scrollHeight, 150) + 'px'
}

watch(() => props.modelValue, () => {
  const textarea = document.querySelector('.input-field') as HTMLTextAreaElement
  if (textarea) {
    textarea.style.height = 'auto'
    textarea.style.height = Math.min(textarea.scrollHeight, 150) + 'px'
  }
})
</script>

<style scoped>
.chat-input {
  width: 100%;
}

.input-wrapper {
  display: flex;
  gap: 0.75rem;
  align-items: flex-end;
  background: var(--bg-primary);
  border: 2px solid var(--border-color);
  border-radius: 1rem;
  padding: 0.75rem;
  transition: border-color 0.2s;
}

.input-wrapper:focus-within {
  border-color: var(--primary-color);
}

.input-field {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  resize: none;
  font-size: 0.9375rem;
  line-height: 1.6;
  color: var(--text-primary);
  font-family: inherit;
  min-height: 2.5rem;
  max-height: 150px;
  overflow-y: auto;
}

.input-field::placeholder {
  color: var(--text-tertiary);
}

.input-field:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.input-field:read-only {
  cursor: wait;
}

.send-button {
  width: 2.75rem;
  height: 2.75rem;
  border: none;
  border-radius: 0.75rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  flex-shrink: 0;
}

.send-button:hover:not(.disabled):not(.loading) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.send-button:active:not(.disabled):not(.loading) {
  transform: translateY(0);
}

.send-button.disabled {
  background: var(--bg-tertiary);
  color: var(--text-tertiary);
  cursor: not-allowed;
}

.send-button.loading {
  background: var(--bg-tertiary);
  cursor: wait;
}

.send-button svg {
  width: 1.25rem;
  height: 1.25rem;
}

.spinner {
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .input-wrapper {
    padding: 0.625rem;
    gap: 0.625rem;
  }

  .send-button {
    width: 2.5rem;
    height: 2.5rem;
  }

  .input-field {
    font-size: 0.875rem;
  }
}
</style>
