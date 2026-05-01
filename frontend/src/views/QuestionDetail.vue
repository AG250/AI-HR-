<template>

  <div class="question-detail-page">
    <div class="page-header">
      <button class="btn btn-ghost" @click="goBack">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="19" y1="12" x2="5" y2="12"></line>
          <polyline points="12 19 5 12 12 5"></polyline>
        </svg>
        返回
      </button>
    </div>

    <div v-if="isLoading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else-if="questionData" class="question-content">
      <div class="question-card">
        <div class="question-header">
          <div class="question-number">问题 {{ questionIndex + 1 }}</div>
          <div class="question-score" :class="getScoreClass(questionData.score)">
            {{ questionData.score }} 分
          </div>
        </div>

        <div class="question-text-section">
          <div class="section-label">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"></circle>
              <path d="M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3"></path>
              <line x1="12" y1="17" x2="12.01" y2="17"></line>
            </svg>
            面试问题
          </div>
          <div class="question-text">{{ questionData.question_text }}</div>
        </div>

        <div class="answer-section">
          <div class="section-label">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"></path>
            </svg>
            我的回答
          </div>
          <div class="answer-text">{{ questionData.answer || '未回答' }}</div>
        </div>

        <div class="evaluation-section">
          <div class="section-label">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
            </svg>
            AI 评估详情
          </div>

          <div class="evaluation-grid">
            <div class="radar-chart-container">
              <RadarChart :score-summary="radarData" />
            </div>

            <div class="feedback-container">
              <div class="feedback-card">
                <h4 class="feedback-title">反馈意见</h4>
                <p class="feedback-text">{{ questionData.feedback || '暂无点评' }}</p>
              </div>

              <div v-if="questionData.dimensions" class="dimensions-list">
                <div class="dimension-item" v-for="(score, dim) in questionData.dimensions" :key="dim">
                  <span class="dimension-name">{{ getDimensionName(dim) }}</span>
                  <div class="dimension-score-wrapper">
                    <div class="dimension-bar">
                      <div 
                        class="dimension-bar-fill" 
                        :class="getScoreClass(score || 0)"
                        :style="{ width: (score || 0) + '%' }"
                      ></div>
                    </div>
                    <span class="dimension-value" :class="getScoreClass(score || 0)">{{ (score || 0).toFixed(1) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="question-meta">
          <div v-if="questionData.question_type" class="meta-item">
            <span class="meta-label">问题类型</span>
            <span class="meta-value">{{ questionData.question_type }}</span>
          </div>
          <div v-if="questionData.knowledge_point" class="meta-item">
            <span class="meta-label">知识点</span>
            <span class="meta-value">{{ questionData.knowledge_point }}</span>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="empty-state">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="10"></circle>
        <line x1="12" y1="8" x2="12" y2="12"></line>
        <line x1="12" y1="16" x2="12.01" y2="16"></line>
      </svg>
      <p>暂无问题详情数据</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onActivated, onDeactivated } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { interviewApi } from '../api'
import type { InterviewQuestionItemVO } from '../types'
import RadarChart from '../components/RadarChart.vue'

console.log('我是 QuestionDetail')

const route = useRoute()
const router = useRouter()

const questionData = ref<InterviewQuestionItemVO | null>(null)
const questionIndex = ref(0)
const isLoading = ref(false)

const radarData = computed(() => {
  if (!questionData.value) return {
    avg_project_experience: 0,
    avg_skill_match: 0,
    avg_content_completeness: 0,
    avg_structure_clarity: 0,
    avg_expression_professional: 0,
    score_distribution: {}
  }
  
  return {
    avg_project_experience: questionData.value.dimensions?.project_experience || 0,
    avg_skill_match: questionData.value.dimensions?.skill_match || 0,
    avg_content_completeness: questionData.value.dimensions?.content_completeness || 0,
    avg_structure_clarity: questionData.value.dimensions?.structure_clarity || 0,
    avg_expression_professional: questionData.value.dimensions?.expression_professional || 0,
    score_distribution: {}
  }
})

onActivated(() => {
  console.log('页面被激活')
})

onDeactivated(() => {
  console.log('页面被缓存/离开')
})

const loadQuestionDetail = async () => {
  isLoading.value = true
  try {
    const questionId = parseInt(route.params.questionId as string)
    
    const response = await interviewApi.getQuestionDetail(questionId)
    if (response.code === 1 && response.data) {
      questionData.value = response.data
      questionIndex.value = 0 // 单个问题详情，索引设为0
    }
  } catch (error) {
    console.error('加载问题详情失败:', error)
  } finally {
    isLoading.value = false
  }
}

const goBack = () => {
  const sessionId = route.params.sessionId
  router.push(`/interviews/${sessionId}`)
}

const getScoreClass = (score: number) => {
  if (score >= 80) return 'score-high'
  if (score >= 60) return 'score-medium'
  return 'score-low'
}

const getDimensionName = (dimension: string) => {
  const dimensionMap: Record<string, string> = {
    'project_experience': '项目经验',
    'skill_match': '技能匹配',
    'content_completeness': '内容完整性',
    'structure_clarity': '结构清晰度',
    'expression_professional': '表达专业性'
  }
  return dimensionMap[dimension] || dimension
}

onMounted(() => {
   console.log('🔥 QuestionDetail mounted')
  loadQuestionDetail()
})
</script>

<style scoped>
.question-detail-page {
  display: flex;
  flex-direction: column;
  gap: 2rem;
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 1rem;
}

.page-header {
  padding: 1rem 0;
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

.question-content {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.question-card {
  background: var(--bg-secondary);
  border-radius: var(--radius-2xl);
  padding: 2rem;
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-light);
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 1.5rem;
  border-bottom: 2px solid var(--border-light);
}

.question-number {
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--primary-color);
}

.question-score {
  padding: 0.75rem 1.5rem;
  border-radius: var(--radius-lg);
  font-weight: 700;
  font-size: 1.125rem;
}

.question-score.score-high {
  background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
  color: #065f46;
}

.question-score.score-medium {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #92400e;
}

.question-score.score-low {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #991b1b;
}

.question-text-section,
.answer-section,
.evaluation-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.section-label {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-primary);
}

.section-label svg {
  width: 1.25rem;
  height: 1.25rem;
  color: var(--primary-color);
}

.question-text,
.answer-text {
  font-size: 1rem;
  line-height: 1.8;
  color: var(--text-primary);
  padding: 1.25rem;
  background: var(--bg-tertiary);
  border-radius: var(--radius-lg);
  border-left: 4px solid var(--primary-color);
}

.evaluation-section {
  background: var(--bg-tertiary);
  padding: 1.5rem;
  border-radius: var(--radius-xl);
}

.evaluation-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
  margin-top: 1.5rem;
}

.radar-chart-container {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 1rem;
}

.feedback-container {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.feedback-card {
  background: var(--bg-secondary);
  padding: 1.5rem;
  border-radius: var(--radius-lg);
  border-left: 4px solid var(--primary-color);
}

.feedback-title {
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 1rem 0;
}

.feedback-text {
  font-size: 0.9375rem;
  line-height: 1.8;
  color: var(--text-secondary);
  margin: 0;
}

.dimensions-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.dimension-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
}

.dimension-name {
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--text-secondary);
  min-width: 100px;
}

.dimension-score-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.dimension-bar {
  flex: 1;
  height: 12px;
  background: var(--border-color);
  border-radius: 6px;
  overflow: hidden;
}

.dimension-bar-fill {
  height: 100%;
  border-radius: 6px;
  transition: width 0.3s ease;
}

.dimension-bar-fill.score-high {
  background: linear-gradient(90deg, #10b981 0%, #34d399 100%);
}

.dimension-bar-fill.score-medium {
  background: linear-gradient(90deg, #f59e0b 0%, #fbbf24 100%);
}

.dimension-bar-fill.score-low {
  background: linear-gradient(90deg, #ef4444 0%, #f87171 100%);
}

.dimension-value {
  font-size: 0.875rem;
  font-weight: 700;
  min-width: 45px;
  text-align: right;
}

.dimension-value.score-high {
  color: #10b981;
}

.dimension-value.score-medium {
  color: #f59e0b;
}

.dimension-value.score-low {
  color: #ef4444;
}

.question-meta {
  display: flex;
  gap: 2rem;
  padding-top: 1.5rem;
  border-top: 1px solid var(--border-light);
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.meta-label {
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--text-tertiary);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.meta-value {
  font-size: 0.9375rem;
  font-weight: 500;
  color: var(--text-primary);
  padding: 0.5rem 1rem;
  background: var(--bg-tertiary);
  border-radius: var(--radius-md);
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
  .evaluation-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .question-detail-page {
    padding: 0 0.5rem;
  }

  .question-card {
    padding: 1.5rem;
  }

  .question-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }

  .question-meta {
    flex-direction: column;
    gap: 1rem;
  }
}
</style>
