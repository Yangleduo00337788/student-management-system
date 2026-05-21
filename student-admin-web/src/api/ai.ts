import request from '@/utils/request'

export const aiChat = async (message: string, sessionId?: string): Promise<any> => {
  return request.post('/ai/chat', { message, sessionId }) as any
}

export const aiPredict = async (studentId: number, courseId: number): Promise<any> => {
  return request.post('/ai/predict', { studentId, courseId }) as any
}

export const aiGenerateComment = async (studentId: number, commentType: string): Promise<any> => {
  return request.post('/ai/comment', { studentId, commentType }) as any
}

export const aiRiskWarning = async (studentId?: number, classId?: number): Promise<any> => {
  return request.post('/ai/risk-warning', { studentId, classId }) as any
}

export const getChatHistory = async (sessionId: string): Promise<any> => {
  return request.get(`/ai/history/${sessionId}`) as any
}

export const aiAnalysis = async (studentId: number): Promise<any> => {
  return request.post('/ai/analysis', { studentId }) as any
}

export const aiSchedule = async (grade?: string, semester?: string): Promise<any> => {
  return request.post('/ai/schedule', { grade, semester }) as any
}
