<template>
  <div class="interview-list-page fade-in">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">面试记录</h1>
        <p class="page-subtitle">查看和管理您的面试记录</p>
      </div>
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
          placeholder="搜索面试记录..."
          @input="handleSearch"
        />
      </div>
    </div>

    <div class="content-card glass-card">
      <div v-if="isLoading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="filteredInterviews.length === 0" class="empty-state">
        <svg class="empty-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
          <polygon points="12 2 2 7 12 12 22 7 12 17 2 12"></polygon>
          <polyline points="2 17 12 22 22 7"></polyline>
          <polyline points="2 12 12 2 22 12"></polyline>
        </svg>
        <h3>暂无面试记录</h3>
        <p>开始您的第一次面试吧</p>
      </div>

      <table v-else class="table">
        <thead>
          <tr>
            <th>简历名称</th>
            <th>开始时间</th>
            <th>问题数</th>
            <th>回答数</th>
            <th>平均分</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="interview in filteredInterviews" :key="interview.session_id" @click="handleViewDetail(interview.session_id)">
            <td>{{ interview.resume_name }}</td>
            <td class="text-secondary">{{ formatDate(interview.start_time) }}</td>
            <td>{{ interview.question_count }}</td>
            <td>{{ interview.answer_count }}</td>
            <td>
              <div class="score-wrapper">
                <div class="progress-bar">
                  <div
                    class="progress-bar-fill"
                    :class="getScoreClass(interview.average_score || 0)"
                    :style="{ width: `${interview.average_score || 0}%` }"
                  ></div>
                </div>
                <span class="score-text" :class="getScoreClass(interview.average_score || 0)">
                  {{ interview.average_score !== null ? interview.average_score : '-' }}
                </span>
              </div>
            </td>
            <td>
              <span class="badge" :class="getStatusClass(interview.status)">
                {{ getStatusText(interview.status) }}
              </span>
            </td>
            <td>
              <div class="action-buttons" @click.stop>
                <button class="btn-icon" @click="handleViewDetail(interview.session_id)" title="查看详情">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                    <circle cx="12" cy="12" r="3"></circle>
                  </svg>
                </button>
                <button class="btn-icon" @click="handleDelete(interview.session_id)" title="删除记录">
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
  </div>
</template>


<script setup lang="ts">
import { ref, computed, onMounted, onActivated } from 'vue'
import { useRouter } from 'vue-router'
import { interviewApi } from '../api'
import type { InterviewListItemVO } from '../types'

const router = useRouter()

const interviews = ref<InterviewListItemVO[]>([])
const searchQuery = ref('')
const isLoading = ref(false)

const loadInterviews = async () => {
  console.log('InterviewList: 开始加载面试列表')
  isLoading.value = true
  try {
    const response = await interviewApi.getList()
    console.log('InterviewList: API 响应', response)
    if (response.code === 1 && response.data) {
      interviews.value = response.data
      console.log('InterviewList: 加载成功，数据量', response.data.length)
    }
  } catch (error) {
    console.error('加载面试记录失败:', error)
  } finally {
    isLoading.value = false
  }
}

const filteredInterviews = computed(() => {
  console.log('InterviewList: 计算过滤列表，搜索词:', searchQuery.value, '数据量:', interviews.value.length)
  if (!searchQuery.value) return interviews.value
  const query = searchQuery.value.toLowerCase()
  return interviews.value.filter(interview =>
    interview.session_id.toLowerCase().includes(query) ||
    interview.resume_name.toLowerCase().includes(query)
  )
})

const handleSearch = () => {
}

const handleViewDetail = (sessionId: string) => {
  router.push(`/interviews/${sessionId}`)
}

const handleDelete = async (sessionId: string) => {
  if (!confirm('确定要删除这条面试记录吗？删除后将无法恢复。')) {
    return
  }
  
  try {
    await interviewApi.deleteSession(sessionId)
    // 删除成功后重新加载列表
    await loadInterviews()
  } catch (error) {
    console.error('删除面试记录失败:', error)
    alert('删除失败，请稍后重试')
  }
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

const getScoreClass = (score: number) => {
  if (score >= 80) return 'high'
  if (score >= 60) return 'medium'
  return 'low'
}

const getStatusClass = (status: string) => {
  const statusMap: Record<string, string> = {
    'STARTED': 'badge-info',
    'IN_PROGRESS': 'badge-info',
    'FINISHED': 'badge-success',
    'COMPLETED': 'badge-success',
    'CANCELLED': 'badge-danger'
  }
  return statusMap[status] || 'badge-primary'
}

const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'STARTED': '已开始',
    'IN_PROGRESS': '进行中',
    'FINISHED': '已完成',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

onMounted(() => {
  console.log('InterviewList mounted')
  loadInterviews()
})

onActivated(() => {
  console.log('InterviewList activated')
  loadInterviews()
})


</script>

<style scoped>
.interview-list-page {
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
