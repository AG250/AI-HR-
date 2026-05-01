export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface ApiResponseVoid {
  code: number
  message: string
  data: null
}

export interface RegisterRequest {
  username: string
  password: string
  email: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface ChangePasswordRequest {
  old_password: string
  new_password: string
  username: string
}

export interface ResumeListItemVO {
  id: number
  file_name: string
  created_at: string
  analysis_count: number
  last_analysis_time: string
  status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED'
}

export interface ResumeDetailVO {
  id: number
  file_name: string
  file_url: string
  parsed_text: string
  created_at: string
  retry_count: number
  error_message: string
  status: string
  last_analysis: ResumeAnalysisResponse | null
  analysis_history: ResumeAnalysisHistoryVO[]
}

export interface ResumeAnalysisResponse {
  skills: string[]
  experience: Experience[]
  projects: Project[]
  strengths: string[]
  weaknesses: string[]
}

export interface ResumeAnalysisHistoryVO {
  id: number
  session_id: string
  created_at: string
  analysis: ResumeAnalysisResponse
}

export interface Experience {
  company: string
  position: string
  duration: string
  description: string
}

export interface Project {
  name: string
  role: string
  duration: string
  description: string
  technologies: string[]
}

export interface InterviewQuestionVO {
  question_id: number
  question_text: string
  is_followup?: boolean
}

export interface InterviewSessionVO {
  session_id: string
  first_question: InterviewQuestionVO
}

export interface StartInterviewRequest {
  user_id: number
  resume_id: number
  position: string
  difficulty: string
}

export interface EvaluationResponse {
  total_score: number
  dimensions: {
    [key: string]: number
  }
  feedback: string
  strengths: string[]
  weaknesses: string[]
}

export interface AnswerResponseVO {
  next_question: InterviewQuestionVO
  evaluation: EvaluationResponse
}

export interface AnswerRequest {
  interview_id: string
  question_id: number
  answer: string
}

export interface InterviewReportVO {
  report_file_url: string
  summary: string
  strengths: string[]
  weaknesses: string[]
  suggestions: string[]
}

export interface InterviewQuestion {
  session_id: string
  question_text: string
  question_type: string
  knowledge_point: string
  parent_question_id: number
  created_at: string
  question_order: number
  is_followup: number
  id: number
}

export interface InterviewMessage {
  session_id: string
  question_id: number
  created_at: string
  message_type: string
  id: number
  role: string
  content: string
  extra_data?: string
}

export interface InterviewEvaluation {
  session_id: string
  question_id: number
  created_at: string
  project_experience: number
  skill_match: number
  content_completeness: number
  structure_clarity: number
  expression_professional: number
  message_id: number
  id: number
  question: string
  answer: string
  score: number
  feedback: string
}

export interface InterviewDetailsVO {
  messages: InterviewMessage[]
}

export interface InterviewListItemVO {
  session_id: string
  resume_id: number
  resume_name: string
  question_count: number
  answer_count: number
  average_score: number
  start_time: string
  end_time: string
  status: string
}

export interface InterviewDetailVO {
  session_id: string
  resume_id: number
  resume_name: string
  resume_file_url: string
  start_time: string
  end_time: string
  created_at: string
  question_count: number
  answer_count: number
  average_score: number
  score_summary: {
    average_score: number
    total_score: number
    evaluation_count: number
    avg_project_experience: number
    avg_skill_match: number
    avg_content_completeness: number
    avg_structure_clarity: number
    avg_expression_professional: number
    score_distribution: Record<string, number>
  }
  status: string
  questions: InterviewQuestionItemVO[]
  messages: InterviewMessageVO[]
  report: {
    report_file_url: string
    created_at: string
    summary: string
    strengths: string
    weaknesses: string
    suggestions: string
  }
}

export interface InterviewQuestionItemVO {
  question_id: number
  question_text: string
  question_type: string
  knowledge_point: string
  question_order: number
  is_followup: boolean
  parent_question_id: number
  created_at: string
  answer: string
  score: number
  feedback: string
  dimensions?: {
    project_experience?: number
    skill_match?: number
    content_completeness?: number
    structure_clarity?: number
    expression_professional?: number
  }
}

export interface InterviewMessageVO {
  session_id: string
  question_id: number
  message_type: string
  created_at: string
  id: number
  role: string
  content: string
}

export type ChatMessageRole = 'AI' | 'USER'
export type ChatMessageType = 'question' | 'answer' | 'evaluation'

export interface ChatMessage {
  role: ChatMessageRole
  type: ChatMessageType
  content: string
  evaluation?: EvaluationCardData
  timestamp?: string
  isFollowup?: boolean
}

export interface EvaluationCardData {
  total_score: number
  dimensions: Record<string, number>
  feedback: string
  strengths: string[]
  weaknesses: string[]
}

export interface InterviewReportResponse {
  session_id: string
  average_score: number
  score_summary: {
    avg_project_experience: number
    avg_skill_match: number
    avg_content_completeness: number
    avg_structure_clarity: number
    avg_expression_professional: number
    score_distribution: Record<string, number>
  }
  report: {
    summary: string
    strengths: string
    weaknesses: string
    suggestions: string
  }
  questions: {
    question_id: number
    question_text: string
    answer: string
    score: number
    feedback: string
    question_type?: string
    knowledge_point?: string
    dimensions?: {
      project_experience?: number
      skill_match?: number
      content_completeness?: number
      structure_clarity?: number
      expression_professional?: number
    }
  }[]
}

export interface KbUploadDTO {
  file: File
  name?: string
  category?: string
}

export interface KbQueryDTO {
  keyword?: string
  category?: string
  status?: string
  page?: number
  size?: number
}

export interface KbUpdateDTO {
  id: number
  name?: string
  category?: string
}

export interface KbSummaryVO {
  id: number
  name: string
  category: string
  content_type: string
  vector_status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED'
  uploaded_at: string
  question_count: number
}

export interface KbDetailVO extends KbSummaryVO {
  file_size: number
  storage_url: string
  chunk_count: number
  vector_error: string
  last_accessed_at: string
}
