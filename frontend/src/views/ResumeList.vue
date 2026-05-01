<template>
  <div class="resume-list-page fade-in">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">简历库</h1>
        <p class="page-subtitle">管理和分析您的简历</p>
      </div>
      <button class="btn btn-primary" @click="handleUpload">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
          <polyline points="17 8 12 3 7 8"></polyline>
          <line x1="12" y1="3" x2="12" y2="15"></line>
        </svg>
        上传简历
      </button>
    </div>

    <div class="search-bar">
      <div class="search-input-wrapper">
        <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"></circle>
          <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
        </svg>
        <input
          v-model="searchQuery"
          type="text"
          class="search-input"
          placeholder="搜索简历名称..."
          @input="handleSearch"
        />
      </div>
    </div>

    <div class="content-card glass-card">
      <div v-if="isLoading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="filteredResumes.length === 0" class="empty-state">
        <svg class="empty-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
          <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
          <polyline points="14 2 14 8 20 8"></polyline>
          <line x1="16" y1="13" x2="8" y2="13"></line>
          <line x1="16" y1="17" x2="8" y2="17"></line>
          <polyline points="10 9 9 9 8 9"></polyline>
        </svg>
        <h3>暂无简历</h3>
        <p>点击上方按钮上传您的第一份简历</p>
      </div>

      <table v-else class="table">
        <thead>
          <tr>
            <th>简历名称</th>
            <th>上传日期</th>
            <th>分析次数</th>
            <th>最后分析时间</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="resume in filteredResumes" :key="resume.id" @click="handleViewDetail(resume.id)">
            <td>
              <div class="resume-name">
                <svg class="file-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                  <polyline points="14 2 14 8 20 8"></polyline>
                </svg>
                {{ resume.file_name }}
              </div>
            </td>
            <td class="text-secondary">{{ formatDate(resume.created_at) }}</td>
            <td>{{ resume.analysis_count }}</td>
            <td class="text-secondary">{{ resume.last_analysis_time ? formatDate(resume.last_analysis_time) : '-' }}</td>
            <td>
              <span class="badge" :class="getStatusClass(resume.status)">
                {{ getStatusText(resume.status) }}
              </span>
            </td>
            <td>
              <div class="action-buttons" @click.stop>
                <button class="btn-icon" @click="handleViewDetail(resume.id)" title="查看详情">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                    <circle cx="12" cy="12" r="3"></circle>
                  </svg>
                </button>
                <button class="btn-icon btn-icon-danger" @click="handleDelete(resume.id)" title="删除">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="3 6 5 6 21 6"></polyline>
                    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                  </svg>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <input ref="fileInput" type="file" class="hidden" accept=".pdf,.doc,.docx,.txt,.md" @change="handleFileChange" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { resumeApi } from '../api'
import type { ResumeListItemVO } from '../types'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const resumes = ref<ResumeListItemVO[]>([])
const searchQuery = ref('')
const isLoading = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)

const filteredResumes = computed(() => {
  if (!searchQuery.value) return resumes.value
  const query = searchQuery.value.toLowerCase()
  return resumes.value.filter(resume =>
    resume.file_name.toLowerCase().includes(query)
  )
})

const loadResumes = async () => {
  isLoading.value = true
  try {
    const response = await resumeApi.getList()
    if (response.code === 1 && response.data) {
      resumes.value = response.data
    }
  } catch (error) {
    console.error('加载简历列表失败:', error)
  } finally {
    isLoading.value = false
  }
}

const handleSearch = () => {
}

const handleUpload = () => {
  fileInput.value?.click()
}

const handleFileChange = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return

  try {
    const userId = userStore.userId || 0
    const response = await resumeApi.upload(file, userId)
    if (response.code === 1) {
      await loadResumes()
    }
  } catch (error) {
    console.error('上传简历失败:', error)
  } finally {
    target.value = ''
  }
}

const handleViewDetail = (id: number) => {
  router.push(`/resumes/${id}`)
}

const handleDelete = async (id: number) => {
  if (!confirm('确定要删除这份简历吗？')) return

  try {
    const response = await resumeApi.delete(id)
    if (response.code === 1) {
      await loadResumes()
    }
  } catch (error) {
    console.error('删除简历失败:', error)
  }
}

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

const getStatusClass = (status: string) => {
  const statusMap: Record<string, string> = {
    'PENDING': 'badge-warning',
    'PROCESSING': 'badge-info',
    'COMPLETED': 'badge-success',
    'FAILED': 'badge-danger'
  }
  return statusMap[status] || 'badge-primary'
}

const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'COMPLETED': '已完成',
    'FAILED': '失败'
  }
  return statusMap[status] || status
}

onMounted(() => {
  loadResumes()
})
</script>

<style scoped>
.resume-list-page {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.page-title {
  font-size: 2rem;
  font-weight: 700;
  margin: 0;
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  color: var(--text-secondary);
  font-size: 0.875rem;
  margin: 0;
}

.search-bar {
  display: flex;
  justify-content: center;
}

.search-input-wrapper {
  position: relative;
  width: 100%;
  max-width: 500px;
}

.search-icon {
  position: absolute;
  left: 1rem;
  top: 50%;
  transform: translateY(-50%);
  width: 1.25rem;
  height: 1.25rem;
  color: var(--text-tertiary);
  pointer-events: none;
}

.search-input {
  width: 100%;
  padding: 0.75rem 1rem 0.75rem 3rem;
  border: 1px solid var(--border-color);
  border-radius: 9999px;
  background: var(--bg-secondary);
  color: var(--text-primary);
  font-size: 0.875rem;
  transition: all 0.2s ease;
}

.search-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.content-card {
  min-height: 400px;
}

.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 2rem;
  gap: 1rem;
  color: var(--text-secondary);
}

.loading-spinner {
  width: 3rem;
  height: 3rem;
  border: 3px solid var(--border-color);
  border-top-color: var(--primary-color);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.empty-icon {
  width: 4rem;
  height: 4rem;
  color: var(--text-tertiary);
}

.empty-state h3 {
  font-size: 1.25rem;
  color: var(--text-primary);
  margin: 0;
}

.empty-state p {
  font-size: 0.875rem;
  margin: 0;
}

.table tbody tr {
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.resume-name {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-weight: 500;
  color: var(--text-primary);
}

.file-icon {
  width: 1.25rem;
  height: 1.25rem;
  color: var(--primary-color);
  flex-shrink: 0;
}

.score-wrapper {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.score-wrapper .progress-bar {
  width: 100px;
  height: 0.5rem;
}

.score-text {
  font-size: 0.875rem;
  font-weight: 600;
  min-width: 2.5rem;
  text-align: right;
}

.score-text.high {
  color: var(--success-color);
}

.score-text.medium {
  color: var(--warning-color);
}

.score-text.low {
  color: var(--danger-color);
}

.action-buttons {
  display: flex;
  gap: 0.5rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
