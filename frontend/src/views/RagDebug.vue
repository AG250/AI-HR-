<template>
  <div class="rag-debug-page">
    <div class="page-header">
      <h1 class="page-title">RAG 调试</h1>
      <p class="page-subtitle">测试知识库检索效果</p>
    </div>

    <div class="debug-container">
      <div class="query-section">
        <h2 class="section-title">查询</h2>
        <div class="form-group">
          <label class="form-label">分类</label>
          <select v-model="query.category" class="form-select">
            <option value="java_backend">Java后端</option>
            <option value="redis_backend">Redis后端</option>
            <option value="interview">面试技巧</option>
            <option value="project">项目经验</option>
            <option value="other">其他</option>
          </select>
        </div>
        <div class="form-group">
          <label class="form-label">问题</label>
          <textarea
            v-model="query.text"
            class="form-textarea"
            placeholder="输入你想问的问题，例如：Redis为什么快？"
            rows="4"
          ></textarea>
        </div>
        <button
          class="btn btn-primary"
          :disabled="!query.text || searching"
          @click="handleSearch"
        >
          <svg v-if="searching" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 2v4M12 18v4M4.93 4.93l2.83 2.83M16.24 16.24l2.83 2.83M2 12h4M18 12h4M4.93 19.07l2.83-2.83M16.24 7.76l2.83-2.83"></path>
          </svg>
          <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"></circle>
            <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
          </svg>
          {{ searching ? '检索中...' : '检索' }}
        </button>
      </div>

      <div v-if="result" class="result-section">
        <h2 class="section-title">检索结果</h2>
        <div class="result-content">
          <div class="result-meta">
            <span class="meta-item">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                <polyline points="14 2 14 8 20 8"></polyline>
              </svg>
              分类: {{ query.category }}
            </span>
            <span class="meta-item">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"></circle>
                <polyline points="12 6 12 12 16 14"></polyline>
              </svg>
              耗时: {{ result.duration }}ms
            </span>
          </div>
          <div class="context-box">
            <h3 class="context-title">上下文</h3>
            <div class="context-text">{{ result.context }}</div>
          </div>
          <div v-if="result.docs && result.docs.length > 0" class="docs-list">
            <h3 class="docs-title">相关文档片段</h3>
            <div
              v-for="(doc, index) in result.docs"
              :key="index"
              class="doc-item"
            >
              <div class="doc-header">
                <span class="doc-index">#{{ index + 1 }}</span>
                <span class="doc-score">相似度: {{ (doc.score * 100).toFixed(2) }}%</span>
              </div>
              <div class="doc-content">{{ doc.content }}</div>
              <div v-if="doc.metadata" class="doc-meta">
                <span v-if="doc.metadata.source_path" class="meta-tag">
                  来源: {{ doc.metadata.source_path }}
                </span>
                <span v-if="doc.metadata.heading_path" class="meta-tag">
                  章节: {{ doc.metadata.heading_path }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="error" class="error-section">
        <div class="error-content">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"></circle>
            <line x1="12" y1="8" x2="12" y2="12"></line>
            <line x1="12" y1="16" x2="12.01" y2="16"></line>
          </svg>
          <div>
            <h3 class="error-title">检索失败</h3>
            <p class="error-message">{{ error }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ragApi } from '../api'

const query = ref({
  category: 'java_backend',
  text: ''
})
const searching = ref(false)
const result = ref<any>(null)
const error = ref<string | null>(null)

const handleSearch = async () => {
  if (!query.value.text) {
    alert('请输入问题')
    return
  }

  searching.value = true
  error.value = null
  result.value = null

  const startTime = Date.now()

  try {
    const contextResponse = await ragApi.getContext(query.value.text, query.value.category)

    result.value = {
      context: contextResponse.data.context,
      docs: null,
      duration: Date.now() - startTime
    }

    const searchResponse = await ragApi.search(query.value.text, query.value.category, 5)

    result.value.docs = searchResponse.data.docs
  } catch (err: any) {
    error.value = err.response?.data?.message || err.message || '未知错误'
  } finally {
    searching.value = false
  }
}
</script>

<style scoped>
.rag-debug-page {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.page-header {
  text-align: center;
}

.page-title {
  font-size: 2.5rem;
  font-weight: 700;
  margin: 0 0 0.5rem 0;
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  color: var(--text-secondary);
  font-size: 1rem;
  margin: 0;
}

.debug-container {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 2rem;
  align-items: start;
}

@media (max-width: 1024px) {
  .debug-container {
    grid-template-columns: 1fr;
  }
}

.query-section,
.result-section,
.error-section {
  background: var(--bg-secondary);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-md);
  padding: 1.5rem;
  border: 1px solid var(--border-light);
}

.section-title {
  font-size: 1.25rem;
  font-weight: 700;
  margin: 0 0 1.5rem 0;
  color: var(--text-primary);
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

.form-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--text-primary);
}

.form-select,
.form-textarea {
  padding: 0.75rem 1rem;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  font-size: 0.875rem;
  outline: none;
  background: var(--bg-primary);
  transition: border-color 0.2s;
  font-family: inherit;
}

.form-select:focus,
.form-textarea:focus {
  border-color: var(--primary-color);
}

.form-textarea {
  resize: vertical;
  min-height: 100px;
}

.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 0.75rem 2rem;
  border: none;
  border-radius: var(--radius-lg);
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  width: 100%;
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

.btn svg {
  width: 1.25rem;
  height: 1.25rem;
}

.btn svg:first-child {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.result-content {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.result-meta {
  display: flex;
  gap: 1.5rem;
  flex-wrap: wrap;
  padding: 0.75rem;
  background: var(--bg-tertiary);
  border-radius: var(--radius-lg);
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.875rem;
  color: var(--text-secondary);
}

.meta-item svg {
  width: 1rem;
  height: 1rem;
}

.context-box {
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.context-title {
  font-size: 0.875rem;
  font-weight: 600;
  padding: 0.75rem 1rem;
  margin: 0;
  background: var(--bg-tertiary);
  color: var(--text-primary);
  border-bottom: 1px solid var(--border-light);
}

.context-text {
  padding: 1rem;
  font-size: 0.875rem;
  line-height: 1.8;
  color: var(--text-primary);
  white-space: pre-wrap;
  word-break: break-word;
}

.docs-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.docs-title {
  font-size: 1rem;
  font-weight: 600;
  margin: 0;
  color: var(--text-primary);
}

.doc-item {
  padding: 1rem;
  background: var(--bg-tertiary);
  border-radius: var(--radius-lg);
  border-left: 3px solid var(--primary-color);
}

.doc-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.75rem;
}

.doc-index {
  font-size: 0.75rem;
  font-weight: 700;
  color: var(--primary-color);
  background: rgba(99, 102, 241, 0.1);
  padding: 0.25rem 0.5rem;
  border-radius: 9999px;
}

.doc-score {
  font-size: 0.75rem;
  color: var(--text-tertiary);
}

.doc-content {
  font-size: 0.875rem;
  line-height: 1.6;
  color: var(--text-primary);
  margin-bottom: 0.75rem;
}

.doc-meta {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.meta-tag {
  font-size: 0.75rem;
  color: var(--text-tertiary);
  background: var(--bg-secondary);
  padding: 0.25rem 0.5rem;
  border-radius: 9999px;
}

.error-section {
  border-left: 3px solid #ef4444;
}

.error-content {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
}

.error-content svg {
  width: 2rem;
  height: 2rem;
  color: #ef4444;
  flex-shrink: 0;
}

.error-title {
  font-size: 1.125rem;
  font-weight: 700;
  margin: 0 0 0.5rem 0;
  color: #ef4444;
}

.error-message {
  margin: 0;
  font-size: 0.875rem;
  color: var(--text-primary);
  line-height: 1.6;
}
</style>
