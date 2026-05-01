import { get, post, del, put } from '../utils/request'
import type {
  ApiResponse,
  ApiResponseVoid,
  RegisterRequest,
  LoginRequest,
  ChangePasswordRequest,
  ResumeListItemVO,
  ResumeDetailVO,
  InterviewSessionVO,
  StartInterviewRequest,
  InterviewQuestionVO,
  InterviewQuestionItemVO,
  AnswerRequest,
  AnswerResponseVO,
  InterviewReportVO,
  InterviewDetailsVO,
  InterviewListItemVO,
  InterviewDetailVO,
  KbUploadDTO,
  KbQueryDTO,
  KbUpdateDTO,
  KbSummaryVO,
  KbDetailVO
} from '../types'

export const authApi = {
  register: (data: RegisterRequest) => post<ApiResponseVoid>('/api/auth/register', data),
  login: (data: LoginRequest) => post<ApiResponse<{ token: string }>>('/api/auth/login', data),
  logout: () => post<ApiResponseVoid>('/api/auth/logout'),
  changePassword: (data: ChangePasswordRequest) => post<ApiResponseVoid>('/api/auth/change-password', data)
}

export const resumeApi = {
  upload: (file: File, userId: number) => {
    const formData = new FormData()
    formData.append('file', file)
    return post<ApiResponse<Record<string, any>>>(`/api/resumes/upload?userId=${userId}`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  getList: () => get<ApiResponse<ResumeListItemVO[]>>('/api/resumes'),
  getDetail: (id: number) => get<ApiResponse<ResumeDetailVO>>(`/api/resumes/${id}/detail`),
  export: (id: number) => get(`/api/resumes/${id}/export`, { responseType: 'blob' }),
  delete: (id: number) => del<ApiResponseVoid>(`/api/resumes/${id}`),
  reanalyze: (id: number) => post<ApiResponseVoid>(`/api/resumes/${id}/reanalyze`),
  health: () => get<ApiResponse<Record<string, string>>>('/api/resumes/health')
}

export const interviewApi = {
  startSession: (data: StartInterviewRequest) => post<ApiResponse<InterviewSessionVO>>('/api/interview/sessions', data),
  getQuestion: (sessionId: string) => get<ApiResponse<InterviewQuestionVO>>(`/api/interview/sessions/${sessionId}/question`),
  submitAnswer: (sessionId: string, data: AnswerRequest) => post<ApiResponse<AnswerResponseVO>>(`/api/interview/sessions/${sessionId}/answers`, data),
  getReport: (sessionId: string) => get<ApiResponse<InterviewReportVO>>(`/api/interview/sessions/${sessionId}/report`),
  getDetails: (sessionId: string) => get<ApiResponse<InterviewDetailsVO>>(`/api/interview/sessions/${sessionId}/details`),
  getList: (params?: { userId?: number; status?: string; resumeId?: number }) => get<ApiResponse<InterviewListItemVO[]>>('/api/interview/sessions', { params }),
  getDetail: (sessionId: string) => get<ApiResponse<InterviewDetailVO>>(`/api/interview/sessions/${sessionId}/detail`),
  exportReport: (sessionId: string) => get(`/api/interview/sessions/${sessionId}/export`, { responseType: 'blob' }),
  deleteSession: (sessionId: string) => del<ApiResponseVoid>(`/api/interview/sessions/${sessionId}`),
  getQuestionDetail: (questionId: number) => get<ApiResponse<InterviewQuestionItemVO>>(`/api/interview/questions/${questionId}`)
}

export const knowledgeBaseApi = {
  upload: (data: KbUploadDTO) => {
    const formData = new FormData()
    formData.append('file', data.file)
    if (data.name) formData.append('name', data.name)
    if (data.category) formData.append('category', data.category)
    return post<ApiResponse<Record<string, any>>>('/api/knowledge-base/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  getList: (params: KbQueryDTO) => get<ApiResponse<Record<string, any>>>('/api/knowledge-base/list', { params }),
  getDetail: (id: number) => get<ApiResponse<KbDetailVO>>(`/api/knowledge-base/${id}`),
  update: (id: number, data: KbUpdateDTO) => put<ApiResponseVoid>(`/api/knowledge-base/${id}`, data),
  delete: (id: number) => del<ApiResponseVoid>(`/api/knowledge-base/${id}`),
  reIndex: (id: number) => post<ApiResponseVoid>(`/api/knowledge-base/${id}/re-index`)
}

export const ragApi = {
  getContext: (query: string, category: string) => {
    return post<ApiResponse<Record<string, any>>>('/api/rag/context', { query, category })
  },
  search: (query: string, category: string, topK?: number) => {
    return post<ApiResponse<Record<string, any>>>('/api/rag/search', { query, category, top_k: topK || 8 })
  }
}
