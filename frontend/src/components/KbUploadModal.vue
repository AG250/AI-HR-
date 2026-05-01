<template>
  <div class="modal-overlay" @click.self="$emit('close')">
    <div class="modal-content">
      <div class="modal-header">
        <h2 class="modal-title">上传知识库文档</h2>
        <button class="btn-close" @click="$emit('close')">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18"></line>
            <line x1="6" y1="6" x2="18" y2="18"></line>
          </svg>
        </button>
      </div>

      <div class="modal-body">
        <div class="form-group">
          <label class="form-label">文件 *</label>
          <div class="file-drop-zone" @click="triggerFileInput" @dragover.prevent @drop.prevent="handleDrop">
            <input
              ref="fileInput"
              type="file"
              accept=".pdf,.doc,.docx,.txt,.md,.ppt,.pptx"
              @change="handleFileChange"
              style="display: none"
            />
            <div v-if="!formData.file" class="drop-zone-content">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
                <polyline points="17 8 12 3 7 8"></polyline>
                <line x1="12" y1="3" x2="12" y2="15"></line>
              </svg>
              <p>点击或拖拽文件到此处</p>
              <p class="hint">支持 PDF、Word、PPT、TXT、Markdown</p>
            </div>
            <div v-else class="file-info">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                <polyline points="14 2 14 8 20 8"></polyline>
              </svg>
              <span>{{ formData.file.name }}</span>
              <button class="btn-remove" @click.stop="removeFile">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="18" y1="6" x2="6" y2="18"></line>
                  <line x1="6" y1="6" x2="18" y2="18"></line>
                </svg>
              </button>
            </div>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">名称</label>
          <input
            v-model="formData.name"
            type="text"
            class="form-input"
            placeholder="留空则使用文件名"
          />
        </div>

        <div class="form-group">
          <label class="form-label">分类 *</label>
          <select v-model="formData.category" class="form-select">
            <option value="">请选择分类</option>
            <option value="java_backend">Java后端</option>
            <option value="redis_backend">Redis后端</option>
            <option value="interview">面试技巧</option>
            <option value="project">项目经验</option>
            <option value="other">其他</option>
          </select>
        </div>

        <div v-if="uploadStatus" class="upload-status">
          <div class="status-indicator" :class="uploadStatus.type">
            <svg v-if="uploadStatus.type === 'loading'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 2v4M12 18v4M4.93 4.93l2.83 2.83M16.24 16.24l2.83 2.83M2 12h4M18 12h4M4.93 19.07l2.83-2.83M16.24 7.76l2.83-2.83"></path>
            </svg>
            <svg v-else-if="uploadStatus.type === 'success'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="20 6 9 17 4 12"></polyline>
            </svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"></circle>
              <line x1="12" y1="8" x2="12" y2="12"></line>
              <line x1="12" y1="16" x2="12.01" y2="16"></line>
            </svg>
          </div>
          <span class="status-text">{{ uploadStatus.message }}</span>
        </div>
      </div>

      <div class="modal-footer">
        <button class="btn btn-ghost" @click="$emit('close')">取消</button>
        <button
          class="btn btn-primary"
          :disabled="!formData.file || !formData.category || uploading"
          @click="handleUpload"
        >
          {{ uploading ? '上传中...' : '上传' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { knowledgeBaseApi } from '../api'
import type { KbUploadDTO } from '../types'

const emit = defineEmits(['close', 'success'])

const fileInput = ref<HTMLInputElement>()
const formData = ref<KbUploadDTO>({
  file: null as any,
  name: '',
  category: ''
})
const uploading = ref(false)
const uploadStatus = ref<{ type: 'loading' | 'success' | 'error'; message: string } | null>(null)

const triggerFileInput = () => {
  fileInput.value?.click()
}

const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files && target.files[0]) {
    formData.value.file = target.files[0]
    if (!formData.value.name) {
      formData.value.name = target.files[0].name
    }
  }
}

const handleDrop = (event: DragEvent) => {
  if (event.dataTransfer?.files && event.dataTransfer.files[0]) {
    formData.value.file = event.dataTransfer.files[0]
    if (!formData.value.name) {
      formData.value.name = event.dataTransfer.files[0].name
    }
  }
}

const removeFile = () => {
  formData.value.file = null as any
  formData.value.name = ''
  if (fileInput.value) {
    fileInput.value.value = ''
  }
}

const handleUpload = async () => {
  if (!formData.value.file || !formData.value.category) {
    alert('请选择文件和分类')
    return
  }

  uploading.value = true
  uploadStatus.value = { type: 'loading', message: '正在上传...' }

  try {
    await knowledgeBaseApi.upload(formData.value)
    uploadStatus.value = { type: 'success', message: '上传成功，正在向量化...' }
    
    setTimeout(() => {
      emit('success')
    }, 1500)
  } catch (error: any) {
    uploadStatus.value = { type: 'error', message: error.response?.data?.message || '上传失败' }
  } finally {
    uploading.value = false
  }
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.modal-content {
  background: var(--bg-primary);
  border-radius: var(--radius-2xl);
  box-shadow: var(--shadow-xl);
  width: 100%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid var(--border-light);
}

.modal-title {
  font-size: 1.25rem;
  font-weight: 700;
  margin: 0;
  color: var(--text-primary);
}

.btn-close {
  padding: 0.5rem;
  border: none;
  background: transparent;
  color: var(--text-secondary);
  cursor: pointer;
  border-radius: var(--radius-md);
  transition: all 0.2s;
}

.btn-close:hover {
  background: var(--bg-tertiary);
  color: var(--text-primary);
}

.btn-close svg {
  width: 1.25rem;
  height: 1.25rem;
}

.modal-body {
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--text-primary);
}

.form-input,
.form-select {
  padding: 0.75rem 1rem;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  font-size: 0.875rem;
  outline: none;
  background: var(--bg-primary);
  transition: border-color 0.2s;
}

.form-input:focus,
.form-select:focus {
  border-color: var(--primary-color);
}

.file-drop-zone {
  border: 2px dashed var(--border-light);
  border-radius: var(--radius-xl);
  padding: 2rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  background: var(--bg-secondary);
}

.file-drop-zone:hover {
  border-color: var(--primary-color);
  background: var(--bg-tertiary);
}

.drop-zone-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.75rem;
  color: var(--text-secondary);
}

.drop-zone-content svg {
  width: 3rem;
  height: 3rem;
  color: var(--primary-color);
}

.drop-zone-content p {
  margin: 0;
  font-size: 0.875rem;
}

.hint {
  font-size: 0.75rem;
  color: var(--text-tertiary);
}

.file-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem;
  background: var(--bg-tertiary);
  border-radius: var(--radius-lg);
}

.file-info svg {
  width: 1.5rem;
  height: 1.5rem;
  color: var(--primary-color);
  flex-shrink: 0;
}

.file-info span {
  flex: 1;
  font-size: 0.875rem;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.btn-remove {
  padding: 0.25rem;
  border: none;
  background: transparent;
  color: var(--text-secondary);
  cursor: pointer;
  border-radius: var(--radius-md);
  transition: all 0.2s;
}

.btn-remove:hover {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.btn-remove svg {
  width: 1rem;
  height: 1rem;
}

.upload-status {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem;
  border-radius: var(--radius-lg);
  background: var(--bg-tertiary);
}

.status-indicator {
  width: 1.5rem;
  height: 1.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-indicator.loading {
  color: var(--primary-color);
  animation: spin 1s linear infinite;
}

.status-indicator.success {
  color: #10b981;
}

.status-indicator.error {
  color: #ef4444;
}

.status-indicator svg {
  width: 1.25rem;
  height: 1.25rem;
}

.status-text {
  font-size: 0.875rem;
  color: var(--text-secondary);
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  padding: 1.5rem;
  border-top: 1px solid var(--border-light);
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: var(--radius-lg);
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-ghost {
  background: transparent;
  color: var(--text-secondary);
  border: 1px solid var(--border-light);
}

.btn-ghost:hover {
  background: var(--bg-tertiary);
  color: var(--text-primary);
}

.btn-primary {
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  color: white;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
