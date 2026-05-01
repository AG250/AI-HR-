<template>
  <div class="score-overview">
    <div class="score-header">
      <h3 class="section-title">综合评分</h3>
    </div>
    <div class="score-content">
      <div class="main-score">
        <div class="score-circle">
          <div class="score-value" :class="getScoreClass(averageScore)">
            {{ averageScore.toFixed(1) }}
          </div>
          <div class="score-label">平均得分</div>
        </div>
      </div>
      <div class="dimensions">
        <div class="dimension-item">
          <div class="dimension-label">项目经验</div>
          <div class="dimension-bar">
            <div 
              class="bar-fill" 
              :style="{ width: `${scoreSummary.avg_project_experience}%` }"
              :class="getScoreClass(scoreSummary.avg_project_experience)"
            ></div>
          </div>
          <div class="dimension-value">{{ scoreSummary.avg_project_experience.toFixed(1) }}</div>
        </div>
        <div class="dimension-item">
          <div class="dimension-label">技能匹配</div>
          <div class="dimension-bar">
            <div 
              class="bar-fill" 
              :style="{ width: `${scoreSummary.avg_skill_match}%` }"
              :class="getScoreClass(scoreSummary.avg_skill_match)"
            ></div>
          </div>
          <div class="dimension-value">{{ scoreSummary.avg_skill_match.toFixed(1) }}</div>
        </div>
        <div class="dimension-item">
          <div class="dimension-label">内容完整</div>
          <div class="dimension-bar">
            <div 
              class="bar-fill" 
              :style="{ width: `${scoreSummary.avg_content_completeness}%` }"
              :class="getScoreClass(scoreSummary.avg_content_completeness)"
            ></div>
          </div>
          <div class="dimension-value">{{ scoreSummary.avg_content_completeness.toFixed(1) }}</div>
        </div>
        <div class="dimension-item">
          <div class="dimension-label">结构清晰</div>
          <div class="dimension-bar">
            <div 
              class="bar-fill" 
              :style="{ width: `${scoreSummary.avg_structure_clarity}%` }"
              :class="getScoreClass(scoreSummary.avg_structure_clarity)"
            ></div>
          </div>
          <div class="dimension-value">{{ scoreSummary.avg_structure_clarity.toFixed(1) }}</div>
        </div>
        <div class="dimension-item">
          <div class="dimension-label">表达专业</div>
          <div class="dimension-bar">
            <div 
              class="bar-fill" 
              :style="{ width: `${scoreSummary.avg_expression_professional}%` }"
              :class="getScoreClass(scoreSummary.avg_expression_professional)"
            ></div>
          </div>
          <div class="dimension-value">{{ scoreSummary.avg_expression_professional.toFixed(1) }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { InterviewReportResponse } from '../types'

interface Props {
  averageScore: number
  scoreSummary: InterviewReportResponse['score_summary']
}

defineProps<Props>()

const getScoreClass = (score: number) => {
  if (score >= 80) return 'score-high'
  if (score >= 60) return 'score-medium'
  return 'score-low'
}
</script>

<style scoped>
.score-overview {
  background: var(--bg-secondary);
  border-radius: var(--radius-2xl);
  padding: 2rem;
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-light);
}

.score-header {
  margin-bottom: 2rem;
}

.section-title {
  font-size: 1.25rem;
  font-weight: 700;
  margin: 0;
  color: var(--text-primary);
}

.score-content {
  display: flex;
  gap: 3rem;
  align-items: center;
}

.main-score {
  flex-shrink: 0;
}

.score-circle {
  width: 180px;
  height: 180px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--bg-tertiary) 0%, var(--bg-secondary) 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-lg);
  border: 3px solid var(--border-light);
}

.score-value {
  font-size: 3.5rem;
  font-weight: 800;
  line-height: 1;
  margin-bottom: 0.5rem;
}

.score-value.score-high {
  color: #10b981;
}

.score-value.score-medium {
  color: #f59e0b;
}

.score-value.score-low {
  color: #ef4444;
}

.score-label {
  font-size: 0.875rem;
  color: var(--text-secondary);
  font-weight: 500;
}

.dimensions {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.dimension-item {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.dimension-label {
  width: 80px;
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--text-secondary);
  flex-shrink: 0;
}

.dimension-bar {
  flex: 1;
  height: 8px;
  background: var(--bg-tertiary);
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.6s ease;
}

.bar-fill.score-high {
  background: linear-gradient(90deg, #10b981 0%, #34d399 100%);
}

.bar-fill.score-medium {
  background: linear-gradient(90deg, #f59e0b 0%, #fbbf24 100%);
}

.bar-fill.score-low {
  background: linear-gradient(90deg, #ef4444 0%, #f87171 100%);
}

.dimension-value {
  width: 50px;
  text-align: right;
  font-size: 0.9375rem;
  font-weight: 600;
  color: var(--text-primary);
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .score-content {
    flex-direction: column;
    gap: 2rem;
  }

  .score-circle {
    width: 150px;
    height: 150px;
  }

  .score-value {
    font-size: 2.75rem;
  }

  .dimension-item {
    flex-wrap: wrap;
  }

  .dimension-label {
    width: 100%;
  }
}
</style>
