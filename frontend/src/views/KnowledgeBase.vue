<template>
  <div class="knowledge-base-page fade-in">
    <div class="page-header">
      <h1 class="page-title">知识库</h1>
      <p class="page-subtitle">面试技巧与经验分享</p>
    </div>

    <div class="content-grid">
      <div class="card category-card">
        <div class="category-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"></path>
            <path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"></path>
          </svg>
        </div>
        <h3 class="category-title">面试技巧</h3>
        <p class="category-desc">掌握面试核心技巧，提升通过率</p>
        <div class="category-stats">
          <span class="stat">12 篇文章</span>
          <span class="stat">5 个视频</span>
        </div>
      </div>

      <div class="card category-card">
        <div class="category-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="2" y="3" width="20" height="14" rx="2" ry="2"></rect>
            <line x1="8" y1="21" x2="16" y2="21"></line>
            <line x1="12" y1="17" x2="12" y2="21"></line>
          </svg>
        </div>
        <h3 class="category-title">技术面试</h3>
        <p class="category-desc">常见技术问题与解答思路</p>
        <div class="category-stats">
          <span class="stat">25 篇文章</span>
          <span class="stat">8 个视频</span>
        </div>
      </div>

      <div class="card category-card">
        <div class="category-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
            <circle cx="9" cy="7" r="4"></circle>
            <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
            <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
          </svg>
        </div>
        <h3 class="category-title">行为面试</h3>
        <p class="category-desc">STAR法则与软技能展示</p>
        <div class="category-stats">
          <span class="stat">18 篇文章</span>
          <span class="stat">6 个视频</span>
        </div>
      </div>

      <div class="card category-card">
        <div class="category-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
            <polyline points="14 2 14 8 20 8"></polyline>
            <line x1="16" y1="13" x2="8" y2="13"></line>
            <line x1="16" y1="17" x2="8" y2="17"></line>
            <polyline points="10 9 9 9 8 9"></polyline>
          </svg>
        </div>
        <h3 class="category-title">简历优化</h3>
        <p class="category-desc">打造专业简历，突出个人优势</p>
        <div class="category-stats">
          <span class="stat">15 篇文章</span>
          <span class="stat">4 个视频</span>
        </div>
      </div>
    </div>

    <div class="recent-articles">
      <h3 class="section-title">最新文章</h3>
      <div class="articles-list">
        <article class="article-card" v-for="i in 5" :key="i">
          <div class="article-content">
            <div class="article-category">面试技巧</div>
            <h4 class="article-title">如何在面试中展示你的项目经验</h4>
            <p class="article-excerpt">项目经验是面试官最关注的部分之一，本文将教你如何有效地展示你的项目经历...</p>
            <div class="article-meta">
              <span class="article-date">2024-03-10</span>
              <span class="article-views">1.2k 阅读</span>
            </div>
          </div>
          <div class="article-action">
            <button class="btn btn-ghost">阅读更多</button>
          </div>
        </article>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.knowledge-base-page {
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

.content-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1.5rem;
}

.category-card {
  padding: 2rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
  transition: all 0.3s ease;
  cursor: pointer;
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.category-icon {
  width: 3.5rem;
  height: 3.5rem;
  border-radius: var(--radius-xl);
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.1), rgba(139, 92, 246, 0.1));
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary-color);
}

.category-icon svg {
  width: 2rem;
  height: 2rem;
}

.category-title {
  font-size: 1.25rem;
  font-weight: 600;
  margin: 0;
  color: var(--text-primary);
}

.category-desc {
  color: var(--text-secondary);
  font-size: 0.875rem;
  line-height: 1.6;
  margin: 0;
  flex: 1;
}

.category-stats {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.stat {
  font-size: 0.75rem;
  color: var(--text-tertiary);
  background: var(--bg-tertiary);
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
}

.recent-articles {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.section-title {
  font-size: 1.5rem;
  font-weight: 700;
  margin: 0;
  color: var(--text-primary);
}

.articles-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.article-card {
  background: var(--bg-secondary);
  border-radius: var(--radius-2xl);
  box-shadow: var(--shadow-md);
  padding: 1.5rem;
  border: 1px solid var(--border-light);
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 2rem;
  transition: all 0.3s ease;
}

.article-card:hover {
  box-shadow: var(--shadow-lg);
  transform: translateY(-2px);
}

.article-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.article-category {
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--primary-color);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.article-title {
  font-size: 1.125rem;
  font-weight: 600;
  margin: 0;
  color: var(--text-primary);
}

.article-excerpt {
  color: var(--text-secondary);
  font-size: 0.875rem;
  line-height: 1.6;
  margin: 0;
}

.article-meta {
  display: flex;
  gap: 1.5rem;
  font-size: 0.75rem;
  color: var(--text-tertiary);
}

.article-action {
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .article-card {
    flex-direction: column;
    gap: 1rem;
  }

  .article-action {
    width: 100%;
  }

  .article-action button {
    width: 100%;
  }
}
</style>
