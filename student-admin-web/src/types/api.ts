export interface LoginDTO {
  username: string
  password: string
  captcha?: string
  captchaKey?: string
}

export interface LoginVO {
  token: string
  userId: number
  username: string
  realName: string
  avatar: string
  userType: number
  roles: string[]
  permissions: string[]
  menus: MenuVO[]
}

export interface UserInfoVO {
  id: number
  username: string
  realName: string
  email: string
  phone: string
  avatar: string
  gender: number
  userType: number
  roles: string[]
  permissions: string[]
}

export interface MenuVO {
  id: number
  name: string
  permission: string
  type: number
  path: string
  component: string
  icon: string
  sortOrder: number
  visible: number
  children: MenuVO[]
}

export interface PageResult<T> {
  total: number
  records: T[]
  page: number
  pageSize: number
  totalPages: number
}

export interface StudentVO {
  id: number
  userId: number
  username: string
  realName: string
  studentNo: string
  classId: number
  className: string
  grade: string
  major: string
  email: string
  phone: string
  gender: number
  avatar: string
  status: number
  createTime: string
}

export interface ScoreVO {
  id: number
  courseId: number
  courseName: string
  studentId: number
  studentName: string
  usualScore: number
  finalScore: number
  totalScore: number
  gradePoint: number
  gradeLevel: string
  createTime: string
}

export interface PredictionVO {
  studentId: number
  studentName: string
  courseId: number
  courseName: string
  predictedScore: number
  riskLevel: string
  riskReason: string
  confidence: number
  suggestion: string
  historyAvg: number
  attendanceRate: number
}

export interface RiskWarningVO {
  totalRisks: number
  highRiskCount: number
  mediumRiskCount: number
  lowRiskCount: number
  riskItems: RiskItem[]
}

export interface RiskItem {
  studentId: number
  studentName: string
  className: string
  riskType: string
  riskLevel: string
  description: string
  suggestion: string
}

export interface AnalysisVO {
  studentId: number
  studentName: string
  className: string
  avgScore: number
  courseCount: number
  attendanceRate: number
  analysis: string
  strengths: string
  weaknesses: string
  suggestion: string
}

export interface ScheduleVO {
  advice: string
  items: ScheduleItem[]
}

export interface ScheduleItem {
  courseName: string
  teacherName: string
  suggestedTime: string
  suggestedClassroom: string
  reason: string
}
