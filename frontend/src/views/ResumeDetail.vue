<template>
  <div class="resume-detail-page fade-in">
    <div class="page-header">
      <button class="btn btn-ghost" @click="goBack">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="19" y1="12" x2="5" y2="12"></line>
          <polyline points="12 19 5 12 12 5"></polyline>
        </svg>
        返回
      </button>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="handleExport">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
            <polyline points="7 10 12 15 17 10"></polyline>
            <line x1="12" y1="15" x2="12" y2="3"></line>
          </svg>
          导出报告
        </button>
        <button class="btn btn-primary" @click="handleStartInterview">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polygon points="5 3 19 12 5 21 5 3"></polygon>
          </svg>
          开始面试
        </button>
      </div>
    </div>

    <div v-if="isLoading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else-if="resumeDetail" class="detail-content">
      <div class="detail-header">
        <div class="resume-info">
          <h1 class="resume-title">{{ resumeDetail.file_name }}</h1>
          <p class="upload-date">上传于 {{ formatDate(resumeDetail.created_at) }}</p>
          <div class="status-badge">
            <span class="badge" :class="getStatusClass(resumeDetail.status)">
              {{ getStatusText(resumeDetail.status) }}
            </span>
          </div>
        </div>
      </div>

      <div v-if="resumeDetail.error_message" class="card error-card">
        <h3 class="card-title">错误信息</h3>
        <p class="error-text">{{ resumeDetail.error_message }}</p>
        <button class="btn btn-secondary" @click="handleReanalyze">重新分析</button>
      </div>

      <div v-if="resumeDetail.last_analysis" class="grid grid-cols-2 gap-6">
        <div class="card">
          <h3 class="card-title">技能</h3>
          <div class="tags-container">
            <span v-for="skill in resumeDetail.last_analysis.skills" :key="skill" class="tag">
              {{ skill }}
            </span>
          </div>
        </div>

        <div class="card">
          <h3 class="card-title">优势</h3>
          <ul class="list-items">
            <li v-for="strength in resumeDetail.last_analysis.strengths" :key="strength">
              {{ strength }}
            </li>
          </ul>
        </div>
      </div>

      <div v-if="resumeDetail.last_analysis" class="grid grid-cols-2 gap-6">
        <div class="card">
          <h3 class="card-title">工作经历</h3>
          <div class="experience-list">
            <div v-for="exp in resumeDetail.last_analysis.experience" :key="exp.company" class="experience-item">
              <h4>{{ exp.position }} - {{ exp.company }}</h4>
              <p class="duration">{{ exp.duration }}</p>
              <p class="description">{{ exp.description }}</p>
            </div>
          </div>
        </div>

        <div class="card">
          <h3 class="card-title">项目经验</h3>
          <div class="project-list">
            <div v-for="project in resumeDetail.last_analysis.projects" :key="project.name" class="project-item">
              <h4>{{ project.name }}</h4>
              <p class="role">{{ project.role }} | {{ project.duration }}</p>
              <p class="description">{{ project.description }}</p>
              <div class="technologies">
                <span v-for="tech in project.technologies" :key="tech" class="tag">
                  {{ tech }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="resumeDetail.last_analysis" class="card">
        <h3 class="card-title">待改进</h3>
        <ul class="list-items">
          <li v-for="weakness in resumeDetail.last_analysis.weaknesses" :key="weakness">
            {{ weakness }}
          </li>
        </ul>
      </div>

      <div v-if="resumeDetail.analysis_history && resumeDetail.analysis_history.length > 0" class="card">
        <h3 class="card-title">分析历史</h3>
        <div class="history-list">
          <div v-for="history in resumeDetail.analysis_history" :key="history.id" class="history-item">
            <div class="history-header">
              <span class="session-id">会话ID: {{ history.session_id }}</span>
              <span class="date">{{ formatDate(history.created_at) }}</span>
            </div>
            <div class="history-summary">
              <span>{{ history.analysis.skills.length }} 个技能</span>
              <span>{{ history.analysis.experience.length }} 段经历</span>
              <span>{{ history.analysis.projects.length }} 个项目</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { resumeApi } from '../api'
import type { ResumeDetailVO } from '../types'

const route = useRoute()
const router = useRouter()

const resumeDetail = ref<ResumeDetailVO | null>(null)
const isLoading = ref(false)

const loadResumeDetail = async () => {
  isLoading.value = true
  try {
    const id = Number(route.params.id)
    const response = await resumeApi.getDetail(id)
    if (response.code === 1 && response.data) {
      resumeDetail.value = response.data
    }
  } catch (error) {
    console.error('加载简历详情失败:', error)
  } finally {
    isLoading.value = false
  }
}

const goBack = () => {
  router.push('/resumes')
}

const handleExport = async () => {
  if (!resumeDetail.value) return
  try {
    const blob = await resumeApi.export(resumeDetail.value.id)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${resumeDetail.value.file_name}_分析报告.pdf`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
  } catch (error) {
    console.error('导出报告失败:', error)
  }
}

const handleReanalyze = async () => {
  if (!resumeDetail.value) return
  try {
    const response = await resumeApi.reanalyze(resumeDetail.value.id)
    if (response.code === 1) {
      await loadResumeDetail()
    }
  } catch (error) {
    console.error('重新分析失败:', error)
  }
}

const handleStartInterview = () => {
  if (!resumeDetail.value) return
  router.push(`/interview/new?resumeId=${resumeDetail.value.id}`)
}

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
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
  loadResumeDetail()
})
</script>

<style scoped>
.resume-detail-page {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 0.75rem;
}

.loading-state {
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

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 2rem;
}

.resume-info {
  flex: 1;
}

.resume-title {
  font-size: 1.75rem;
  font-weight: 700;
  margin: 0 0 0.5rem 0;
  color: var(--text-primary);
}

.upload-date {
  color: var(--text-secondary);
  font-size: 0.875rem;
  margin: 0;
}

.status-badge {
  margin-top: 0.75rem;
}

.error-card {
  background: rgba(239, 68, 68, 0.1);
  border: 1px solid rgba(239, 68, 68, 0.2);
}

.error-text {
  color: var(--danger-color);
  margin: 0 0 1rem 0;
}

.card {
  padding: 1.5rem;
}

.card-title {
  font-size: 1.125rem;
  font-weight: 600;
  margin: 0 0 1rem 0;
  color: var(--text-primary);
}

.tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.tag {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  background: var(--bg-tertiary);
  border-radius: 9999px;
  font-size: 0.875rem;
  color: var(--text-primary);
}

.list-items {
  list-style: none;
  padding: 0;
  margin: 0;
}

.list-items li {
  padding: 0.5rem 0;
  color: var(--text-secondary);
  position: relative;
  padding-left: 1.5rem;
}

.list-items li::before {
  content: '•';
  position: absolute;
  left: 0;
  color: var(--primary-color);
  font-weight: bold;
}

.experience-list,
.project-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.experience-item h4,
.project-item h4 {
  font-size: 1rem;
  font-weight: 600;
  margin: 0 0 0.25rem 0;
  color: var(--text-primary);
}

.experience-item .duration,
.project-item .role {
  font-size: 0.875rem;
  color: var(--text-tertiary);
  margin: 0 0 0.5rem 0;
}

.experience-item .description,
.project-item .description {
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0 0 0.5rem 0;
}

.project-item .technologies {
  display: flex;
  flex-wrap: wrap;
  gap: 0.25rem;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.history-item {
  background: var(--bg-tertiary);
  border-radius: var(--radius-md);
  padding: 1rem;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.session-id {
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--text-primary);
}

.date {
  font-size: 0.75rem;
  color: var(--text-tertiary);
}

.history-summary {
  display: flex;
  gap: 1rem;
  font-size: 0.875rem;
  color: var(--text-secondary);
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .detail-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-actions {
    width: 100%;
    flex-direction: column;
  }

  .grid-cols-2 {
    grid-template-columns: 1fr;
  }
}
</style>
