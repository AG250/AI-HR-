<template>
  <div class="question-list">
    <div class="list-header">
      <h3 class="section-title">逐题分析</h3>
    </div>
    <div class="questions-container">
      <div
        v-for="(question, index) in questions"
        :key="index"
        class="question-card"
        @click="handleQuestionClick(question.question_id)"
        style="cursor: pointer;"
      >
        <div class="question-header">
          <div class="question-number">Q{{ index + 1 }}</div>
          <div class="question-score" :class="getScoreClass(question.score)">
            {{ question.score }} 分
          </div>
        </div>

        <div class="question-content">
          <div class="question-text">
            <div class="content-label">问题</div>
            <div class="content-text">{{ question.question_text }}</div>
          </div>

          <div class="answer-section">
            <div class="content-label">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"></path>
              </svg>
              我的回答
            </div>
            <div class="content-text answer-text">{{ question.answer || '未回答' }}</div>
          </div>

          <div class="feedback-section">
            <div class="content-label">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
              </svg>
              AI 点评
            </div>
            <div class="content-text feedback-text">{{ question.feedback || '暂无点评' }}</div>
          </div>
        </div>
      </div>

      <div v-if="questions.length === 0" class="empty-state">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="10"></circle>
          <line x1="12" y1="8" x2="12" y2="12"></line>
          <line x1="12" y1="16" x2="12.01" y2="16"></line>
        </svg>
        <p>暂无题目数据</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import type { InterviewReportResponse } from '../types'

interface Props {
  questions: InterviewReportResponse['questions']
  sessionId: string
}

const props = defineProps<Props>()

const router = useRouter()

const handleQuestionClick = (questionId: number) => {
  router.push(`/interviews/${props.sessionId}/questions/${questionId}`)
}

const getScoreClass = (score: number) => {
  if (score >= 80) return 'score-high'
  if (score >= 60) return 'score-medium'
  return 'score-low'
}
</script>

<style scoped>
.question-list {
  background: var(--bg-secondary);
  border-radius: var(--radius-2xl);
  padding: 2rem;
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-light);
}

.list-header {
  margin-bottom: 2rem;
}

.section-title {
  font-size: 1.25rem;
  font-weight: 700;
  margin: 0;
  color: var(--text-primary);
}

.questions-container {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.question-card {
  background: var(--bg-tertiary);
  border-radius: var(--radius-xl);
  padding: 1.5rem;
  border: 1px solid var(--border-light);
  transition: all 0.3s ease;
}

.question-card:hover {
  box-shadow: var(--shadow-lg);
  transform: translateY(-4px);
  border-color: var(--primary-color);
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid var(--border-light);
}

.question-number {
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--primary-color);
}

.question-score {
  padding: 0.5rem 1rem;
  border-radius: var(--radius-lg);
  font-weight: 700;
  font-size: 1rem;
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

.question-content {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.question-text {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.content-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.content-label svg {
  width: 16px;
  height: 16px;
}

.content-text {
  color: var(--text-primary);
  line-height: 1.8;
  font-size: 0.9375rem;
  padding-left: 1.5rem;
}

.answer-section,
.feedback-section {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 1.25rem;
}

.answer-text {
  color: var(--text-primary);
}

.feedback-text {
  color: var(--text-secondary);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 2rem;
  color: var(--text-tertiary);
  gap: 1rem;
}

.empty-state svg {
  width: 64px;
  height: 64px;
  opacity: 0.5;
}

.empty-state p {
  font-size: 1rem;
  margin: 0;
}

@media (max-width: 768px) {
  .question-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.75rem;
  }

  .content-text {
    padding-left: 0;
  }
}
</style>
