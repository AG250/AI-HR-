<template>
  <div class="interview-chat-page">
    <!-- 面试设置表单弹窗 -->
    <div v-if="showForm" class="form-overlay">
      <div class="form-container">
        <h2 class="form-title">开始面试</h2>
        <form @submit.prevent="submitForm">
          <div class="form-group">
            <label for="position">面试岗位</label>
            <input 
              type="text" 
              id="position" 
              v-model="formPosition" 
              placeholder="请输入面试岗位"
              required
            />
          </div>
          <div class="form-group">
            <label for="difficulty">难度</label>
            <select id="difficulty" v-model="formDifficulty" required>
              <option value="低级">低级</option>
              <option value="中级">中级</option>
              <option value="高级">高级</option>
            </select>
          </div>
          <div class="form-actions">
            <button type="button" class="btn btn-ghost" @click="goBack">取消</button>
            <button type="submit" class="btn btn-primary" :disabled="isLoading">开始面试</button>
          </div>
        </form>
      </div>
    </div>

    <!-- 面试聊天界面 -->
    <div v-else class="chat-content-wrapper">
      <div class="chat-header">
        <button class="btn btn-ghost" @click="goBack">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="19" y1="12" x2="5" y2="12"></line>
            <polyline points="12 19 5 12 12 5"></polyline>
          </svg>
          返回
        </button>
        <div class="interview-info">
          <span class="info-item">面试岗位：{{ position }}</span>
          <span class="info-item">难度：{{ difficulty }}</span>
        </div>
        <button class="btn btn-danger" @click="endInterview">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M18.36 6.64a9 9 0 1 1-12.73 0"></path>
            <line x1="12" y1="2" x2="12" y2="12"></line>
          </svg>
          结束面试
        </button>
      </div>

      <div class="chat-container">
        <div v-if="isLoading" class="loading-state">
          <div class="loading-spinner"></div>
          <p>正在初始化面试...</p>
        </div>

        <div v-else class="chat-content">
          <div class="messages-container" ref="messagesContainer">
            <div v-for="(message, index) in messages" :key="index" class="message-wrapper">
              <QuestionMessage 
                v-if="message.role === 'AI' && message.type === 'question'" 
                :content="message.content" 
                :is-followup="message.isFollowup" 
              />
              <UserMessage v-if="message.role === 'USER'" :content="message.content" />
              <EvaluationCard v-if="message.role === 'AI' && message.type === 'evaluation' && message.evaluation" :evaluation="message.evaluation" />
            </div>
            
            <div v-if="isInterviewEnded" class="interview-ended-message">
              <div class="ended-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
                  <polyline points="22 4 12 14.01 9 11.01"></polyline>
                </svg>
              </div>
              <h3>面试已结束</h3>
              <p>AI 正在生成面试报告，请稍候...</p>
            </div>
          </div>

          <div class="input-container" v-if="!isInterviewEnded">
            <ChatInput
              v-model="userInput"
              :loading="isSubmitting"
              :disabled="!sessionId"
              @send="handleSend"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { interviewApi } from '../api'
import { useUserStore } from '../stores/user'
import type { ChatMessage, EvaluationCardData, InterviewDetailsVO } from '../types'
import QuestionMessage from '../components/QuestionMessage.vue'
import UserMessage from '../components/UserMessage.vue'
import EvaluationCard from '../components/EvaluationCard.vue'
import ChatInput from '../components/ChatInput.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const messages = ref<ChatMessage[]>([])
const userInput = ref('')
const sessionId = ref('')
const currentQuestionId = ref<number | null>(null)
const isLoading = ref(false)
const isSubmitting = ref(false)
const messagesContainer = ref<HTMLElement | null>(null)
const isInterviewEnded = ref(false)

// 从localStorage中读取职位和难度
const savedPosition = localStorage.getItem('interviewPosition')
const savedDifficulty = localStorage.getItem('interviewDifficulty')

const position = ref(savedPosition || 'Java 后端')
const difficulty = ref(savedDifficulty || '中级')
const showForm = ref(true)
const formPosition = ref('')
const formDifficulty = ref('中级')

// 恢复面试会话
const restoreInterviewSession = async (sessionIdToRestore: string) => {
  console.log('===== 恢复面试会话 =====')
  console.log('设置 isLoading = true')
  isLoading.value = true
  console.log('sessionIdToRestore:', sessionIdToRestore)
  try {
    console.log('调用 getDetails API...')
    const response = await interviewApi.getDetails(sessionIdToRestore)
    
    console.log('恢复响应:', response)
    console.log('response.code:', response.code)
    console.log('response.data:', response.data)
    
    if (response.code === 1 && response.data) {
      sessionId.value = sessionIdToRestore
      // 保存 sessionId 到 localStorage
      localStorage.setItem('currentSessionId', sessionIdToRestore)
      
      const details = response.data as InterviewDetailsVO
      
      // 获取消息数据
      const apiMessages = details.messages || []
      
      console.log('消息数量:', apiMessages.length)
      
      // 按时间排序消息
      const sortedMessages = [...apiMessages].sort((a, b) => 
        new Date(a.created_at).getTime() - new Date(b.created_at).getTime()
      )
      
      // 映射消息格式
      const restoredMessages = sortedMessages.map(m => {
        if (m.message_type === 'QUESTION') {
          return {
            role: m.role,
            type: 'question',
            content: m.content,
            timestamp: m.created_at,
            isFollowup: false // 暂时不处理followup标志
          }
        }
        if (m.message_type === 'ANSWER') {
          return {
            role: m.role,
            type: 'answer',
            content: m.content,
            timestamp: m.created_at
          }
        }
        if (m.message_type === 'EVALUATION') {
          return {
            role: m.role,
            type: 'evaluation',
            content: '',
            evaluation: m.extra_data ? JSON.parse(m.extra_data) : null,
            timestamp: m.created_at
          }
        }
        return null
      }).filter(Boolean) as any[]
      
      console.log('--- 恢复的消息列表:')
      restoredMessages.forEach((msg, idx) => {
        console.log(`  [${idx}] ${msg.role} - ${msg.type}: ${msg.content?.substring(0, 30) || '(无内容)'}`)
      })
      
      // 先关闭加载状态，确保 DOM 能正确渲染
      isLoading.value = false
      console.log('✓ 先设置 isLoading = false')
      
      // 设置恢复的消息
      messages.value = restoredMessages
      
      console.log('✓ 设置 messages.value，长度:', messages.value.length)
      console.log('✓ messages.value:', messages.value)
      console.log('✓ 当前 isLoading 值:', isLoading.value)
      
      // 强制触发 Vue 响应式更新
      await nextTick()
      console.log('✓ nextTick 完成')
      
      // 检查 DOM 是否更新
      setTimeout(() => {
        const container = messagesContainer.value
        if (container) {
          console.log('✓ messagesContainer 存在，子元素数量:', container.children.length)
          console.log('✓ messagesContainer 的 class:', container.className)
          console.log('✓ messagesContainer 的 innerHTML:', container.innerHTML.substring(0, 200))
        } else {
          console.log('✗ messagesContainer 不存在')
        }
      }, 500)
      
      console.log('✓ 恢复了', restoredMessages.length, '条消息')
      
      // 检查面试是否已经结束
      // 查找最后一条消息是否是评估，且没有后续问题
      const lastMessage = sortedMessages[sortedMessages.length - 1]
      if (lastMessage && lastMessage.message_type === 'EVALUATION') {
        // 检查是否有未回答的问题
        const hasUnansweredQuestion = sortedMessages.some(m => m.message_type === 'QUESTION' && 
          !sortedMessages.some(answer => answer.message_type === 'ANSWER' && answer.question_id === m.question_id))
        
        if (!hasUnansweredQuestion) {
          isInterviewEnded.value = true
          // 清除 sessionId
          localStorage.removeItem('currentSessionId')
          setTimeout(() => {
            router.push(`/interviews/${sessionId.value}`)
          }, 2000)
        } else {
          // 设置当前问题 ID 为第一个未回答的问题
          const firstUnansweredQuestion = sortedMessages.find(m => m.message_type === 'QUESTION' && 
            !sortedMessages.some(answer => answer.message_type === 'ANSWER' && answer.question_id === m.question_id))
          if (firstUnansweredQuestion) {
            currentQuestionId.value = firstUnansweredQuestion.question_id
            console.log('✓ 设置当前问题 ID:', currentQuestionId.value)
          }
        }
      }
      
      await scrollToBottom()
      console.log('✓ 面试会话恢复成功，消息数量:', messages.value.length)
    } else {
      console.error('✗ 恢复面试会话失败:', response.message)
      await createNewSession()
    }
  } catch (error) {
    console.error('✗ 恢复面试会话异常:', error)
    await createNewSession()
  }
}

// 提交面试设置表单
const submitForm = async () => {
  isLoading.value = true
  
  // 验证表单
  if (!formPosition.value.trim()) {
    alert('请输入面试岗位')
    isLoading.value = false
    return
  }
  
  // 设置职位和难度
  position.value = formPosition.value.trim()
  difficulty.value = formDifficulty.value
  
  // 保存到localStorage
  localStorage.setItem('interviewPosition', position.value)
  localStorage.setItem('interviewDifficulty', difficulty.value)
  
  // 隐藏表单
  showForm.value = false
  
  // 创建新的面试会话
  await createNewSession()
}

// 创建新的面试会话
const createNewSession = async () => {
  isLoading.value = true
  const resumeId = Number(route.query.resumeId)
  console.log('===== 创建新面试 =====')
  console.log('resumeId:', resumeId)
  console.log('route.query:', route.query)
  console.log('position:', position.value)
  console.log('difficulty:', difficulty.value)
  
  if (!resumeId) {
    console.error('缺少简历 ID')
    router.push('/resumes')
    isLoading.value = false
    return
  }

  const requestData = {
    user_id: userStore.userId || 1,
    resume_id: resumeId,
    position: position.value,
    difficulty: difficulty.value
  }
  console.log('请求数据:', requestData)
  
  try {
    const response = await interviewApi.startSession(requestData)
    
    console.log('===== API 响应 =====')
    console.log('完整响应:', response)
    console.log('response.code:', response.code)
    console.log('response.data:', response.data)
    console.log('response.data?.session_id:', response.data?.session_id)
    console.log('response.data?.first_question:', response.data?.first_question)
    console.log('response.data?.first_question?.question_id:', response.data?.first_question?.question_id)
    console.log('response.data?.first_question?.question_text:', response.data?.first_question?.question_text)

    if (response.code === 1 && response.data) {
      sessionId.value = response.data.session_id
      console.log('✓ 设置 sessionId:', sessionId.value)
      // 保存 sessionId 到 localStorage
      localStorage.setItem('currentSessionId', sessionId.value)
      
      if (response.data.first_question) {
        currentQuestionId.value = response.data.first_question.question_id
        console.log('✓ 设置 currentQuestionId:', currentQuestionId.value)
      } else {
        console.error('✗ first_question 不存在或为空')
        console.error('完整的 response.data:', JSON.stringify(response.data, null, 2))
      }
      
      const questionText = response.data.first_question?.question_text || '问题加载失败'
      console.log('✓ 准备添加消息，questionText:', questionText)
      
      messages.value.push({
        role: 'AI',
        type: 'question',
        content: questionText,
        timestamp: new Date().toISOString(),
        isFollowup: response.data.first_question?.is_followup || false
      })
      
      console.log('✓ 消息已添加，当前消息数量:', messages.value.length)
      await scrollToBottom()
      console.log('===== 面试创建完成 =====')
    } else {
      console.error('✗ 创建面试会话失败:', response.message)
    }
  } catch (error) {
    console.error('✗ API 调用异常:', error)
  } finally {
    isLoading.value = false
    console.log('✓ isLoading 已设置为 false')
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

const initializeInterview = async () => {
  console.log('===== 初始化面试 =====')
  // 检查是否存在进行中的面试会话
  const savedSessionId = localStorage.getItem('currentSessionId')
  const resumeId = Number(route.query.resumeId)
  
  console.log('savedSessionId:', savedSessionId)
  console.log('route.query.resumeId:', route.query.resumeId)
  console.log('resumeId:', resumeId)
  
  // 从localStorage中读取职位和难度
  const savedPosition = localStorage.getItem('interviewPosition')
  const savedDifficulty = localStorage.getItem('interviewDifficulty')
  
  if (savedPosition) {
    position.value = savedPosition
  }
  if (savedDifficulty) {
    difficulty.value = savedDifficulty
  }
  
  // 如果有保存的 sessionId，尝试恢复会话
  if (savedSessionId) {
    console.log('检测到进行中的面试，尝试恢复会话...')
    showForm.value = false
    await restoreInterviewSession(savedSessionId)
  } else if (!resumeId) {
    console.error('缺少简历 ID')
    router.push('/resumes')
  }
  // 否则显示表单，不自动创建会话
}

const handleSend = async () => {
  console.log('handleSend 被调用')
  console.log('userInput:', userInput.value)
  console.log('sessionId:', sessionId.value)
  console.log('currentQuestionId:', currentQuestionId.value)
  
  if (!userInput.value.trim() || !sessionId.value || currentQuestionId.value === null) {
    console.log('发送条件不满足，返回')
    return
  }

  const answer = userInput.value.trim()
  userInput.value = ''
  isSubmitting.value = true

  messages.value.push({
    role: 'USER',
    type: 'answer',
    content: answer,
    timestamp: new Date().toISOString()
  })

  await scrollToBottom()

  try {
    const response = await interviewApi.submitAnswer(sessionId.value, {
      interview_id: sessionId.value,
      question_id: currentQuestionId.value,
      answer
    })

    console.log('提交答案响应:', response)

    if (response.code === 1 && response.data) {
      const evaluation: EvaluationCardData = {
        total_score: response.data.evaluation.total_score,
        dimensions: response.data.evaluation.dimensions,
        feedback: response.data.evaluation.feedback,
        strengths: response.data.evaluation.strengths,
        weaknesses: response.data.evaluation.weaknesses
      }

      messages.value.push({
        role: 'AI',
        type: 'evaluation',
        content: '',
        evaluation,
        timestamp: new Date().toISOString()
      })

      await scrollToBottom()

      if (response.data.next_question) {
        currentQuestionId.value = response.data.next_question.question_id || 1
        console.log('更新 currentQuestionId:', currentQuestionId.value)
        
        messages.value.push({
          role: 'AI',
          type: 'question',
          content: response.data.next_question.question_text,
          timestamp: new Date().toISOString(),
          isFollowup: response.data.next_question.is_followup || false
        })

        await scrollToBottom()
      } else {
        console.log('没有下一个问题，面试结束')
        await handleInterviewEnd()
      }
    } else {
      console.error('提交答案失败:', response.message)
    }
  } catch (error) {
    console.error('提交答案失败:', error)
  } finally {
    isSubmitting.value = false
  }
}

const goBack = () => {
  router.push(`/resumes/${route.query.resumeId}`)
}

// 结束面试
const endInterview = () => {
  if (confirm('确定要结束当前面试吗？未完成的面试将无法恢复。')) {
    // 清除 localStorage 中的 sessionId 和面试设置
    localStorage.removeItem('currentSessionId')
    localStorage.removeItem('interviewPosition')
    localStorage.removeItem('interviewDifficulty')
    // 跳转到简历详情页
    router.push(`/resumes/${route.query.resumeId}`)
  }
}

const handleInterviewEnd = async () => {
  isInterviewEnded.value = true
  await scrollToBottom()
  
  try {
    console.log('生成面试报告，sessionId:', sessionId.value)
    const response = await interviewApi.getReport(sessionId.value)
    console.log('生成面试报告响应:', response)
    
    if (response.code === 1) {
      console.log('面试报告生成成功')
      // 清除 sessionId 和面试设置，因为面试已经结束
      localStorage.removeItem('currentSessionId')
      localStorage.removeItem('interviewPosition')
      localStorage.removeItem('interviewDifficulty')
      setTimeout(() => {
        router.push(`/interviews/${sessionId.value}`)
      }, 2000)
    } else {
      console.error('生成面试报告失败:', response.message)
    }
  } catch (error) {
    console.error('生成面试报告失败:', error)
  }
}

watch(messages, () => {
  scrollToBottom()
}, { deep: true })

onMounted(() => {
  initializeInterview()
})
</script>

<style scoped>
.interview-chat-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg-primary);
}

.chat-content-wrapper {
  display: flex;
  flex-direction: column;
  height: 100vh;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid var(--border-color);
  background: var(--bg-secondary);
}

.btn-danger {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border: none;
  border-radius: 0.5rem;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-danger:hover {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 6px rgba(239, 68, 68, 0.3);
}

.btn-danger svg {
  width: 1.25rem;
  height: 1.25rem;
}

.interview-info {
  display: flex;
  gap: 2rem;
}

.info-item {
  font-size: 0.875rem;
  color: var(--text-secondary);
  font-weight: 500;
}

.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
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

.chat-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.message-wrapper {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.input-container {
  padding: 1rem 1.5rem;
  border-top: 1px solid var(--border-color);
  background: var(--bg-secondary);
}

.interview-ended-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  padding: 3rem 2rem;
  text-align: center;
  animation: fadeIn 0.5s ease;
}

.ended-icon {
  width: 4rem;
  height: 4rem;
  border-radius: 50%;
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-bottom: 0.5rem;
}

.ended-icon svg {
  width: 2rem;
  height: 2rem;
}

.interview-ended-message h3 {
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
}

.interview-ended-message p {
  font-size: 1rem;
  color: var(--text-secondary);
  margin: 0;
}

/* 表单样式 */
.form-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.3s ease;
}

.form-container {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 2rem;
  width: 90%;
  max-width: 400px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
  animation: slideIn 0.3s ease;
}

.form-title {
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 1.5rem 0;
  text-align: center;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 0.5rem;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  background: var(--bg-primary);
  color: var(--text-primary);
  font-size: 0.875rem;
  transition: all 0.2s ease;
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.form-actions {
  display: flex;
  gap: 0.75rem;
  margin-top: 1.5rem;
}

.form-actions .btn {
  flex: 1;
  padding: 0.75rem 1rem;
  border-radius: var(--radius-md);
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.form-actions .btn-ghost {
  background: transparent;
  color: var(--text-primary);
  border: 1px solid var(--border-color);
}

.form-actions .btn-ghost:hover {
  background: var(--bg-tertiary);
}

.form-actions .btn-primary {
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  color: white;
  border: none;
}

.form-actions .btn-primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 6px rgba(99, 102, 241, 0.3);
}

.form-actions .btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  .chat-header {
    padding: 0.75rem 1rem;
  }

  .interview-info {
    gap: 1rem;
  }

  .messages-container {
    padding: 1rem;
  }

  .input-container {
    padding: 0.75rem 1rem;
  }

  .form-container {
    padding: 1.5rem;
    width: 95%;
  }

  .form-actions {
    flex-direction: column;
  }
}
</style>
