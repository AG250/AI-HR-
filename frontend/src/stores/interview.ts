import { defineStore } from 'pinia'
import { ref } from 'vue'
import { interviewApi } from '../api'
import type { StartInterviewRequest, InterviewQuestionVO, AnswerRequest, AnswerResponseVO, InterviewDetailsVO } from '../types'

export const useInterviewStore = defineStore('interview', () => {
  const currentSessionId = ref<string | null>(localStorage.getItem('currentSessionId'))
  const currentQuestion = ref<InterviewQuestionVO | null>(null)
  const currentEvaluation = ref<AnswerResponseVO | null>(null)
  const interviewDetails = ref<InterviewDetailsVO | null>(null)
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  const setSessionId = (sessionId: string) => {
    currentSessionId.value = sessionId
    localStorage.setItem('currentSessionId', sessionId)
  }

  const clearSession = () => {
    currentSessionId.value = null
    currentQuestion.value = null
    currentEvaluation.value = null
    interviewDetails.value = null
    localStorage.removeItem('currentSessionId')
  }

  const startSession = async (data: StartInterviewRequest) => {
    isLoading.value = true
    error.value = null
    try {
      const response = await interviewApi.startSession(data)
      if (response.code === 1 && response.data) {
        setSessionId(response.data.session_id)
        currentQuestion.value = response.data.first_question
        return { success: true, data: response.data }
      }
      return { success: false, message: response.message }
    } catch (err: any) {
      error.value = err.message || '创建面试会话失败'
      return { success: false, message: error.value }
    } finally {
      isLoading.value = false
    }
  }

  const getNextQuestion = async () => {
    if (!currentSessionId.value) {
      return { success: false, message: '没有活动的面试会话' }
    }

    isLoading.value = true
    error.value = null
    try {
      const response = await interviewApi.getQuestion(currentSessionId.value)
      if (response.code === 1 && response.data) {
        currentQuestion.value = response.data
        return { success: true, data: response.data }
      }
      return { success: false, message: response.message }
    } catch (err: any) {
      error.value = err.message || '获取问题失败'
      return { success: false, message: error.value }
    } finally {
      isLoading.value = false
    }
  }

  const submitAnswer = async (data: AnswerRequest) => {
    if (!currentSessionId.value) {
      return { success: false, message: '没有活动的面试会话' }
    }

    isLoading.value = true
    error.value = null
    try {
      const response = await interviewApi.submitAnswer(currentSessionId.value, data)
      if (response.code === 1 && response.data) {
        currentEvaluation.value = response.data
        currentQuestion.value = response.data.next_question
        return { success: true, data: response.data }
      }
      return { success: false, message: response.message }
    } catch (err: any) {
      error.value = err.message || '提交答案失败'
      return { success: false, message: error.value }
    } finally {
      isLoading.value = false
    }
  }

  const finishSession = () => {
    clearSession()
  }

  const getInterviewDetails = async (sessionId: string) => {
    isLoading.value = true
    error.value = null
    try {
      const response = await interviewApi.getDetails(sessionId)
      if (response.code === 1 && response.data) {
        interviewDetails.value = response.data
        return { success: true, data: response.data }
      }
      return { success: false, message: response.message }
    } catch (err: any) {
      error.value = err.message || '获取面试详情失败'
      return { success: false, message: error.value }
    } finally {
      isLoading.value = false
    }
  }

  const getReport = async (sessionId: string) => {
    isLoading.value = true
    error.value = null
    try {
      const response = await interviewApi.getReport(sessionId)
      if (response.code === 1 && response.data) {
        return { success: true, data: response.data }
      }
      return { success: false, message: response.message }
    } catch (err: any) {
      error.value = err.message || '获取面试报告失败'
      return { success: false, message: error.value }
    } finally {
      isLoading.value = false
    }
  }

  return {
    currentSessionId,
    currentQuestion,
    currentEvaluation,
    interviewDetails,
    isLoading,
    error,
    startSession,
    getNextQuestion,
    submitAnswer,
    getInterviewDetails,
    getReport,
    finishSession,
    clearSession
  }
})
