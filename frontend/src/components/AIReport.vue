<template>
  <div class="ai-report">
    <div class="report-header">
      <h3 class="section-title">AI 总结</h3>
    </div>
    <div class="report-content">
      <div class="report-card summary-card">
        <div class="card-header">
          <div class="card-icon summary-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
              <polyline points="14 2 14 8 20 8"></polyline>
              <line x1="16" y1="13" x2="8" y2="13"></line>
              <line x1="16" y1="17" x2="8" y2="17"></line>
              <polyline points="10 9 9 9 8 9"></polyline>
            </svg>
          </div>
          <h4 class="card-title">总体评价</h4>
        </div>
        <div class="card-body">
          <p class="report-text">{{ report.summary || '暂无评价' }}</p>
        </div>
      </div>

      <div class="report-card strengths-card">
        <div class="card-header">
          <div class="card-icon strengths-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
              <polyline points="22 4 12 14.01 9 11.01"></polyline>
            </svg>
          </div>
          <h4 class="card-title">优势亮点</h4>
        </div>
        <div class="card-body">
          <p class="report-text">{{ report.strengths || '暂无优势分析' }}</p>
        </div>
      </div>

      <div class="report-card weaknesses-card">
        <div class="card-header">
          <div class="card-icon weaknesses-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"></circle>
              <line x1="12" y1="8" x2="12" y2="12"></line>
              <line x1="12" y1="16" x2="12.01" y2="16"></line>
            </svg>
          </div>
          <h4 class="card-title">待改进点</h4>
        </div>
        <div class="card-body">
          <p class="report-text">{{ report.weaknesses || '暂无不足分析' }}</p>
        </div>
      </div>

      <div class="report-card suggestions-card">
        <div class="card-header">
          <div class="card-icon suggestions-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"></path>
              <path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"></path>
            </svg>
          </div>
          <h4 class="card-title">改进建议</h4>
        </div>
        <div class="card-body">
          <p class="report-text">{{ report.suggestions || '暂无建议' }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { InterviewReportResponse } from '../types'

interface Props {
  report: InterviewReportResponse['report']
}

defineProps<Props>()
</script>

<style scoped>
.ai-report {
  background: var(--bg-secondary);
  border-radius: var(--radius-2xl);
  padding: 2rem;
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-light);
}

.report-header {
  margin-bottom: 2rem;
}

.section-title {
  font-size: 1.25rem;
  font-weight: 700;
  margin: 0;
  color: var(--text-primary);
}

.report-content {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
}

.report-card {
  background: var(--bg-tertiary);
  border-radius: var(--radius-xl);
  padding: 1.5rem;
  border: 1px solid var(--border-light);
  transition: all 0.3s ease;
}

.report-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 1rem;
}

.card-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.card-icon svg {
  width: 20px;
  height: 20px;
}

.summary-icon {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
}

.strengths-icon {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
}

.weaknesses-icon {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
}

.suggestions-icon {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: white;
}

.card-title {
  font-size: 1rem;
  font-weight: 600;
  margin: 0;
  color: var(--text-primary);
}

.card-body {
  padding: 0;
}

.report-text {
  margin: 0;
  color: var(--text-secondary);
  line-height: 1.8;
  font-size: 0.9375rem;
  white-space: pre-wrap;
}

@media (max-width: 768px) {
  .report-content {
    grid-template-columns: 1fr;
  }
}
</style>
