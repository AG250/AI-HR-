<template>
  <div class="interview-report-page">
    <div class="page-header">
      <button class="btn btn-ghost" @click="goBack">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="19" y1="12" x2="5" y2="12"></line>
          <polyline points="12 19 5 12 12 5"></polyline>
        </svg>
        返回
      </button>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="handleExportReport">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
            <polyline points="7 10 12 15 17 10"></polyline>
            <line x1="12" y1="15" x2="12" y2="3"></line>
          </svg>
          导出报告
        </button>
      </div>
    </div>

    <div v-if="isLoading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else-if="reportData" class="report-content">
      <div class="top-section">
        <ScoreOverview
          :average-score="reportData.average_score"
          :score-summary="reportData.score_summary"
        />
      </div>

      <div class="charts-section">
        <RadarChart :score-summary="reportData.score_summary" />
        <ScoreDistribution :score-summary="reportData.score_summary" />
      </div>

      <div class="report-section">
        <AIReport :report="reportData.report" />
      </div>

      <div class="questions-section">
        <QuestionList :questions="reportData.questions" :session-id="route.params.sessionId as string" />
      </div>
    </div>

    <div v-else class="empty-state">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="10"></circle>
        <line x1="12" y1="8" x2="12" y2="12"></line>
        <line x1="12" y1="16" x2="12.01" y2="16"></line>
      </svg>
      <p>暂无面试报告数据</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, onActivated, onDeactivated } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { interviewApi } from '../api'
import type { InterviewReportResponse } from '../types'
import ScoreOverview from '../components/ScoreOverview.vue'
import RadarChart from '../components/RadarChart.vue'
import ScoreDistribution from '../components/ScoreDistribution.vue'
import AIReport from '../components/AIReport.vue'
import QuestionList from '../components/QuestionList.vue'

const route = useRoute()
const router = useRouter()
console.log('我是 InterviewDetail')
const reportData = ref<InterviewReportResponse | null>(null)
const isLoading = ref(false)

const loadReportData = async () => {
  isLoading.value = true
  try {
    const sessionId = route.params.sessionId as string
    const response = await interviewApi.getDetail(sessionId)
    if (response.code === 1 && response.data) {
      reportData.value = {
        session_id: response.data.session_id,
        average_score: response.data.average_score,
        score_summary: response.data.score_summary,
        report: response.data.report,
        questions: response.data.questions.map(q => ({
          question_id: q.question_id,
          question_text: q.question_text,
          answer: q.answer,
          score: q.score,
          feedback: q.feedback,
          question_type: q.question_type,
          knowledge_point: q.knowledge_point,
          dimensions: q.dimensions
        }))
      }
    }
  } catch (error) {
    console.error('加载面试报告失败:', error)
  } finally {
    isLoading.value = false
  }
}

const goBack = () => {
  // window.location.href = '/interviews'
  router.push('/interviews')
}

onActivated(() => {
  console.log('页面被激活')
})

onDeactivated(() => {
  console.log('页面被缓存/离开')
})


const handleExportReport = async () => {
  const sessionId = route.params.sessionId as string
  try {
    const blob = await interviewApi.exportReport(sessionId)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `面试报告_${sessionId}.pdf`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
  } catch (error) {
    console.error('导出报告失败:', error)
  }
}

onMounted(() => {
  loadReportData()
})

watch(
  () => route.params.sessionId,
  (newVal, oldVal) => {
    console.log('route change:', oldVal, '->', newVal)
    loadReportData()
  }
)
</script>

<style scoped>
.interview-report-page {
  display: flex;
  flex-direction: column;
  gap: 2rem;
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 1rem;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 0;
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
  padding: 6rem 2rem;
  gap: 1.5rem;
  color: var(--text-secondary);
}

.loading-spinner {
  width: 3.5rem;
  height: 3.5rem;
  border: 3px solid var(--border-color);
  border-top-color: var(--primary-color);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.report-content {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.top-section {
  width: 100%;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
}

.report-section {
  width: 100%;
}

.questions-section {
  width: 100%;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 6rem 2rem;
  color: var(--text-tertiary);
  gap: 1.5rem;
}

.empty-state svg {
  width: 80px;
  height: 80px;
  opacity: 0.4;
}

.empty-state p {
  font-size: 1.125rem;
  margin: 0;
}

@media (max-width: 1024px) {
  .charts-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .interview-report-page {
    padding: 0 0.5rem;
    gap: 1.5rem;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }

  .header-actions {
    width: 100%;
  }

  .header-actions .btn {
    flex: 1;
  }
}
</style>
