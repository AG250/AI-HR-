<template>
  <div class="kb-list-page">
    <div class="page-header">
      <h1 class="page-title">知识库管理</h1>
      <button class="btn btn-primary" @click="showUploadModal = true">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
          <polyline points="17 8 12 3 7 8"></polyline>
          <line x1="12" y1="3" x2="12" y2="15"></line>
        </svg>
        上传文档
      </button>
    </div>

    <div class="filters">
      <input
        v-model="query.keyword"
        type="text"
        placeholder="搜索知识库名称或分类..."
        class="search-input"
        @input="handleSearch"
      />
      <select v-model="query.category" class="filter-select" @change="handleSearch">
        <option value="">全部分类</option>
        <option value="java_backend">Java后端</option>
        <option value="redis_backend">Redis后端</option>
        <option value="interview">面试技巧</option>
        <option value="project">项目经验</option>
      </select>
      <select v-model="query.status" class="filter-select" @change="handleSearch">
        <option value="">全部状态</option>
        <option value="PENDING">待处理</option>
        <option value="PROCESSING">处理中</option>
        <option value="COMPLETED">已完成</option>
        <option value="FAILED">失败</option>
      </select>
    </div>

    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>名称</th>
            <th>分类</th>
            <th>文件类型</th>
            <th>状态</th>
            <th>上传时间</th>
            <th>提问次数</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in list" :key="item.id">
            <td>{{ item.name }}</td>
            <td>{{ item.category }}</td>
            <td>{{ item.content_type }}</td>
            <td>
              <span :class="['status-badge', item.vector_status.toLowerCase()]">
                {{ getStatusText(item.vector_status) }}
              </span>
            </td>
            <td>{{ formatDate(item.uploaded_at) }}</td>
            <td>{{ item.question_count }}</td>
            <td class="actions">
              <button class="btn-icon" @click="viewDetail(item.id)" title="查看详情">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                  <circle cx="12" cy="12" r="3"></circle>
                </svg>
              </button>
              <button class="btn-icon" @click="reIndex(item.id)" title="重新向量化">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="23 4 23 10 17 10"></polyline>
                  <polyline points="1 20 1 14 7 14"></polyline>
                  <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"></path>
                </svg>
              </button>
              <button class="btn-icon btn-danger" @click="deleteItem(item.id)" title="删除">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="3 6 5 6 21 6"></polyline>
                  <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                </svg>
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination">
      <button
        class="btn btn-ghost"
        :disabled="query.page === 1"
        @click="query.page--"
      >
        上一页
      </button>
      <span class="page-info">{{ query.page }} / {{ totalPages }}</span>
      <button
        class="btn btn-ghost"
        :disabled="query.page >= totalPages"
        @click="query.page++"
      >
        下一页
      </button>
    </div>

    <UploadModal v-if="showUploadModal" @close="showUploadModal = false" @success="handleUploadSuccess" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { knowledgeBaseApi } from '../api'
import type { KbQueryDTO, KbSummaryVO } from '../types'
import UploadModal from '../components/KbUploadModal.vue'

const router = useRouter()
const list = ref<KbSummaryVO[]>([])
const total = ref(0)
const query = ref<KbQueryDTO>({
  keyword: '',
  category: '',
  status: '',
  page: 1,
  size: 10
})
const showUploadModal = ref(false)

const totalPages = computed(() => Math.ceil(total.value / query.value.size))

const loadList = async () => {
  try {
    const response = await knowledgeBaseApi.getList(query.value)
    list.value = response.data.list || []
    total.value = response.data.total || 0
  } catch (error) {
    console.error('Failed to load knowledge base list:', error)
  }
}

const handleSearch = () => {
  query.value.page = 1
  loadList()
}

const viewDetail = (id: number) => {
  router.push(`/knowledge-base/${id}`)
}

const reIndex = async (id: number) => {
  if (!confirm('确定要重新向量化此文档吗？')) return
  try {
    await knowledgeBaseApi.reIndex(id)
    alert('重新向量化任务已启动')
    loadList()
  } catch (error) {
    console.error('Failed to re-index:', error)
    alert('重新向量化失败')
  }
}

const deleteItem = async (id: number) => {
  if (!confirm('确定要删除此文档吗？此操作不可恢复。')) return
  try {
    await knowledgeBaseApi.delete(id)
    alert('删除成功')
    loadList()
  } catch (error) {
    console.error('Failed to delete:', error)
    alert('删除失败')
  }
}

const handleUploadSuccess = () => {
  showUploadModal.value = false
  loadList()
}

const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    PENDING: '待处理',
    PROCESSING: '处理中',
    COMPLETED: '已完成',
    FAILED: '失败'
  }
  return statusMap[status] || status
}

const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleString('zh-CN')
}

onMounted(() => {
  loadList()
})
</script>

<style scoped>
.kb-list-page {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 2rem;
  font-weight: 700;
  margin: 0;
  color: var(--text-primary);
}

.filters {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.search-input {
  flex: 1;
  min-width: 200px;
  padding: 0.75rem 1rem;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  font-size: 0.875rem;
  outline: none;
  transition: border-color 0.2s;
}

.search-input:focus {
  border-color: var(--primary-color);
}

.filter-select {
  padding: 0.75rem 1rem;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  font-size: 0.875rem;
  outline: none;
  background: var(--bg-primary);
  cursor: pointer;
}

.table-container {
  background: var(--bg-secondary);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-md);
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 1rem;
  text-align: left;
  border-bottom: 1px solid var(--border-light);
}

.data-table th {
  font-weight: 600;
  color: var(--text-secondary);
  font-size: 0.875rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.data-table tr:hover {
  background: var(--bg-tertiary);
}

.status-badge {
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
}

.status-badge.pending {
  background: rgba(251, 191, 36, 0.1);
  color: #f59e0b;
}

.status-badge.processing {
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
}

.status-badge.completed {
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

.status-badge.failed {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.actions {
  display: flex;
  gap: 0.5rem;
}

.btn-icon {
  padding: 0.5rem;
  border: none;
  background: transparent;
  color: var(--text-secondary);
  cursor: pointer;
  border-radius: var(--radius-md);
  transition: all 0.2s;
}

.btn-icon:hover {
  background: var(--bg-tertiary);
  color: var(--text-primary);
}

.btn-icon.btn-danger:hover {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.btn-icon svg {
  width: 1.25rem;
  height: 1.25rem;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
}

.page-info {
  color: var(--text-secondary);
  font-size: 0.875rem;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: var(--radius-lg);
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-primary {
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  color: white;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.btn-ghost {
  background: transparent;
  color: var(--text-secondary);
  border: 1px solid var(--border-light);
}

.btn-ghost:hover:not(:disabled) {
  background: var(--bg-tertiary);
  color: var(--text-primary);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn svg {
  width: 1.25rem;
  height: 1.25rem;
}
</style>
