import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, getUserInfo } from '@/api/auth'
import type { LoginDTO, LoginVO, UserInfoVO } from '@/types/api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref('')
  const userInfo = ref<UserInfoVO | null>(null)
  const permissions = ref<string[]>([])
  const roles = ref<string[]>([])
  const menus = ref<any[]>([])

  const doLogin = async (dto: LoginDTO) => {
    const res = await login(dto)
    token.value = res.token
    localStorage.setItem('token', res.token)
    userInfo.value = { id: res.userId, username: res.username, realName: res.realName, avatar: res.avatar, userType: res.userType, email: '', phone: '', gender: 0, roles: res.roles || [], permissions: res.permissions || [] } as any
    permissions.value = res.permissions || []
    roles.value = res.roles || []
    menus.value = res.menus || []
    return res
  }

  const fetchUserInfo = async () => {
    const res = await getUserInfo()
    userInfo.value = res
    return res
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    permissions.value = []
    roles.value = []
    menus.value = []
    localStorage.removeItem('token')
  }

  const hasPermission = (perm: string) => {
    if (roles.value.includes('ROLE_ADMIN')) return true
    return permissions.value.includes(perm)
  }

  return { token, userInfo, permissions, roles, menus, doLogin, fetchUserInfo, logout, hasPermission }
}, {
  persist: true,
})
