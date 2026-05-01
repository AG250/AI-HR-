<template>
  <div class="evaluation-card">
    <div class="card-header">
      <div class="header-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
        </svg>
      </div>
      <h3 class="header-title">AI 评分</h3>
    </div>

    <div class="score-section">
      <div class="total-score">
        <div class="score-value">{{ evaluation.total_score.toFixed(1) }}</div>
        <div class="score-label">总分</div>
      </div>
    </div>

    <div v-if="Object.keys(evaluation.dimensions).length > 0" class="dimensions-section">
      <h4 class="section-title">各维度评分</h4>
      <div class="dimensions-grid">
        <div v-for="(score, dimension) in evaluation.dimensions" :key="dimension" class="dimension-item">
          <div class="dimension-name">{{ getDimensionName(dimension) }}</div>
          <div class="dimension-score">{{ score.toFixed(1) }}</div>
        </div>
      </div>
    </div>

    <div v-if="evaluation.feedback" class="feedback-section">
      <h4 class="section-title">反馈意见</h4>
      <p class="feedback-text">{{ evaluation.feedback }}</p>
    </div>

    <div v-if="evaluation.strengths && evaluation.strengths.length > 0" class="strengths-section">
      <h4 class="section-title">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
          <polyline points="22 4 12 14.01 9 11.01"></polyline>
        </svg>
        优点
      </h4>
      <ul class="strengths-list">
        <li v-for="(strength, index) in evaluation.strengths" :key="index" class="strength-item">
          {{ strength }}
        </li>
      </ul>
    </div>

    <div v-if="evaluation.weaknesses && evaluation.weaknesses.length > 0" class="weaknesses-section">
      <h4 class="section-title">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="10"></circle>
          <line x1="12" y1="8" x2="12" y2="12"></line>
          <line x1="12" y1="16" x2="12.01" y2="16"></line>
        </svg>
        不足
      </h4>
      <ul class="weaknesses-list">
        <li v-for="(weakness, index) in evaluation.weaknesses" :key="index" class="weakness-item">
          {{ weakness }}
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { EvaluationCardData } from '../types'

interface Props {
  evaluation: EvaluationCardData
}

defineProps<Props>()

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
</script>

<style scoped>
.evaluation-card {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 1rem;
  padding: 1.5rem;
  margin: 0.5rem 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 1.5rem;
}

.header-icon {
  width: 2rem;
  height: 2rem;
  border-radius: 50%;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.header-icon svg {
  width: 1rem;
  height: 1rem;
}

.header-title {
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.score-section {
  display: flex;
  justify-content: center;
  margin-bottom: 1.5rem;
}

.total-score {
  text-align: center;
}

.score-value {
  font-size: 3rem;
  font-weight: 700;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1;
}

.score-label {
  font-size: 0.875rem;
  color: var(--text-secondary);
  margin-top: 0.5rem;
}

.dimensions-section,
.feedback-section,
.strengths-section,
.weaknesses-section {
  margin-bottom: 1.5rem;
}

.section-title {
  font-size: 0.9375rem;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 0.75rem 0;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.section-title svg {
  width: 1rem;
  height: 1rem;
  color: var(--primary-color);
}

.dimensions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 0.75rem;
}

.dimension-item {
  background: var(--bg-tertiary);
  padding: 0.75rem;
  border-radius: 0.5rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dimension-name {
  font-size: 0.875rem;
  color: var(--text-secondary);
}

.dimension-score {
  font-size: 1rem;
  font-weight: 600;
  color: var(--primary-color);
}

.feedback-text {
  font-size: 0.9375rem;
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0;
}

.strengths-list,
.weaknesses-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.strength-item {
  padding: 0.5rem 0.75rem;
  background: rgba(34, 197, 94, 0.1);
  border-left: 3px solid #22c55e;
  border-radius: 0 0.5rem 0.5rem 0;
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

.weakness-item {
  padding: 0.5rem 0.75rem;
  background: rgba(239, 68, 68, 0.1);
  border-left: 3px solid #ef4444;
  border-radius: 0 0.5rem 0.5rem 0;
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

@media (max-width: 768px) {
  .evaluation-card {
    padding: 1rem;
  }

  .score-value {
    font-size: 2.5rem;
  }

  .dimensions-grid {
    grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  }
}
</style>
