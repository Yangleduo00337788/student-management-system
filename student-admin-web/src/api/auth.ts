import request from '@/utils/request'
import type { LoginDTO, LoginVO, UserInfoVO } from '@/types/api'

export const login = (data: LoginDTO): Promise<LoginVO> => {
  return request.post('/auth/login', data)
}

export const register = (data: any) => {
  return request.post('/auth/register', data)
}

export const logout = () => {
  return request.post('/auth/logout')
}

export const refreshToken = () => {
  return request.post('/auth/refresh')
}

export const getUserInfo = (): Promise<UserInfoVO> => {
  return request.get('/auth/me')
}
