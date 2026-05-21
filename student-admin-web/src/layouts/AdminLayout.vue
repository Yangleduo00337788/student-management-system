<script setup lang="ts">
import { computed, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useThemeStore } from '@/store/theme'
import { useAuthStore } from '@/store/auth'
import {
  NIcon,
  NLayout,
  NLayoutSider,
  NLayoutHeader,
  NLayoutContent,
  NMenu,
  NButton,
  NBreadcrumb,
  NDropdown,
  NSpace,
  NAvatar,
  NTooltip,
} from 'naive-ui'
import {
  GridOutline,
  BarChartOutline,
  PeopleOutline,
  PersonOutline,
  SchoolOutline,
  BookOutline,
  DocumentTextOutline,
  SparklesOutline,
  ChatbubblesOutline,
  NotificationsOutline,
  FolderOutline,
  SettingsOutline,
  MoonOutline,
  SunnyOutline,
  MenuOutline,
  LogOutOutline,
  PersonCircleOutline,
  SchoolSharp,
} from '@vicons/ionicons5'

const router = useRouter()
const route = useRoute()
const themeStore = useThemeStore()
const authStore = useAuthStore()

const menuOptions = computed(() => [
  { label: '工作台', key: '/dashboard', icon: () => h(GridOutline), show: authStore.hasPermission('dashboard') },
  { label: '数据大屏', key: '/dashboard/data-screen', icon: () => h(BarChartOutline), show: authStore.hasPermission('dashboard:screen') },
  { label: '学生管理', key: '/student', icon: () => h(PeopleOutline), show: authStore.hasPermission('student:list') },
  { label: '教师管理', key: '/teacher', icon: () => h(PersonOutline), show: authStore.hasPermission('teacher:list') },
  { label: '班级管理', key: '/class', icon: () => h(SchoolOutline), show: authStore.hasPermission('class:list') },
  { label: '课程管理', key: '/course', icon: () => h(BookOutline), show: authStore.hasPermission('course:list') },
  { label: '成绩管理', key: '/score', icon: () => h(DocumentTextOutline), show: authStore.hasPermission('score:list') },
  {
    label: 'AI 智能中心', key: 'ai-group', icon: () => h(SparklesOutline),
    show: authStore.hasPermission('ai'),
    children: [
      { label: 'AI 对话', key: '/ai/chat', icon: () => h(ChatbubblesOutline), show: authStore.hasPermission('ai:chat') },
      { label: 'AI 分析', key: '/ai', icon: () => h(SparklesOutline) },
    ],
  },
  { label: '公告管理', key: '/notice', icon: () => h(NotificationsOutline), show: authStore.hasPermission('notice:list') },
  { label: '操作日志', key: '/oper-log', icon: () => h(DocumentTextOutline), show: authStore.hasPermission('operlog:list') },
  { label: '消息通知', key: '/message', icon: () => h(NotificationsOutline), show: authStore.hasPermission('message:list') },
  { label: '文件管理', key: '/file', icon: () => h(FolderOutline), show: authStore.hasPermission('file:list') },
  { label: '系统设置', key: '/system', icon: () => h(SettingsOutline), show: authStore.hasPermission('system:config') },
].filter(m => m.show !== false))

const userRole = computed(() => {
  const roles = authStore.userInfo?.roles
  if (!roles || roles.length === 0) return '用户'
  if (roles.includes('ROLE_ADMIN')) return '管理员'
  if (roles.includes('ROLE_TEACHER')) return '教师'
  if (roles.includes('ROLE_STUDENT')) return '学生'
  return roles[0]
})

const isDark = () => themeStore.darkMode

const itemStyle = (color: string) => ({
  display: 'flex', alignItems: 'center', gap: '10px',
  padding: '8px 12px', borderRadius: '8px',
  cursor: 'pointer', color, fontWeight: 500, fontSize: '14px',
  transition: 'all 0.15s',
})

const renderItem = (label: string, key: string, icon: any, color: string) => ({
  key,
  type: 'render' as const,
  render: () => h('div', {
    style: itemStyle(color),
    onClick: () => handleDropdownSelect(key),
    onMouseenter: (e: any) => { e.currentTarget.style.background = isDark() ? '#2a2a3e' : '#f0f0f0' },
    onMouseleave: (e: any) => { e.currentTarget.style.background = 'transparent' },
  }, [
    h('div', {
      style: {
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        width: '28px', height: '28px', borderRadius: '8px',
        background: isDark() ? '#2a2a3e' : (color === '#d03050' ? '#fff1f0' : '#f0f5ff'),
        fontSize: '16px', color,
      },
    }, [h(icon)]),
    h('span', null, label),
  ]),
})

const dropdownOptions = computed(() => [
  {
    key: 'header',
    type: 'render' as const,
    render: () => h('div', {
      style: {
        display: 'flex', alignItems: 'center', gap: '12px',
        padding: '12px 14px 14px', borderBottom: `1px solid ${isDark() ? '#333' : '#efefef'}`,
        minWidth: '200px',
      },
    }, [
      h(NAvatar, {
        round: true,
        size: 44,
        src: authStore.userInfo?.avatar,
        'fallback-src': `https://api.dicebear.com/7.x/avataaars/svg?seed=${authStore.userInfo?.username}`,
      }),
      h('div', { style: { lineHeight: 1.4 } }, [
        h('div', {
          style: { fontWeight: 600, fontSize: '15px', color: isDark() ? '#e0e0e0' : '#333' },
        }, authStore.userInfo?.realName || authStore.userInfo?.username),
        h('div', {
          style: { fontSize: '12px', opacity: 0.5, marginTop: '1px', color: isDark() ? '#aaa' : '#666' },
        }, userRole.value),
      ]),
    ]),
  },
  { type: 'divider' as const, key: 'd1', style: { margin: '4px 0' } },
  renderItem('个人信息', 'profile', PersonCircleOutline, '#2080f0'),
  { type: 'divider' as const, key: 'd2', style: { margin: '4px 0' } },
  renderItem('退出登录', 'logout', LogOutOutline, '#d03050'),
])

const handleMenuSelect = (key: string) => {
  router.push(key)
}

const handleDropdownSelect = (key: string) => {
  if (key === 'profile') {
    router.push('/profile')
  } else if (key === 'logout') {
    authStore.logout()
    router.push('/login')
  }
}

const breadcrumbItems = computed(() => {
  const path = route.path
  const items = [{ label: '首页', key: '/dashboard' }]
  if (path.includes('student')) items.push({ label: '学生管理', key: 'student' })
  else if (path.includes('teacher')) items.push({ label: '教师管理', key: 'teacher' })
  else if (path.includes('class')) items.push({ label: '班级管理', key: 'class' })
  else if (path.includes('course')) items.push({ label: '课程管理', key: 'course' })
  else if (path.includes('score')) items.push({ label: '成绩管理', key: 'score' })
  else if (path.includes('ai/chat')) items.push({ label: 'AI 对话', key: 'ai-chat' })
  else if (path.includes('ai')) items.push({ label: 'AI 智能中心', key: 'ai' })
  else if (path.includes('notice')) items.push({ label: '公告管理', key: 'notice' })
  else if (path.includes('oper-log')) items.push({ label: '操作日志', key: 'oper-log' })
  else if (path.includes('message')) items.push({ label: '消息通知', key: 'message' })
  else if (path.includes('file')) items.push({ label: '文件管理', key: 'file' })
  else if (path.includes('profile')) items.push({ label: '个人中心', key: 'profile' })
  else if (path.includes('system')) items.push({ label: '系统设置', key: 'system' })
  else if (path.includes('data-screen')) items.push({ label: '数据大屏', key: 'data-screen' })
  return items
})
</script>

<template>
  <n-layout position="absolute" has-sider>
    <n-layout-sider
      :collapsed="themeStore.collapsed"
      collapse-mode="width"
      :collapsed-width="64"
      :width="240"
      :native-scrollbar="false"
      bordered
      :style="{ background: 'var(--n-color)' }"
    >
      <div class="flex items-center justify-center h-16 border-b border-gray-200/20">
        <n-icon size="28" color="#2080F0" v-if="!themeStore.collapsed">
          <school-sharp />
        </n-icon>
        <span v-if="!themeStore.collapsed" class="text-xl font-bold ml-2" style="color:#2080F0">智慧学生管理</span>
        <n-icon size="24" color="#2080F0" v-else>
          <school-sharp />
        </n-icon>
      </div>
      <n-menu
        :options="menuOptions"
        :collapsed="themeStore.collapsed"
        :collapsed-width="64"
        :collapsed-icon-size="22"
        :value="route.path"
        @update:value="handleMenuSelect"
      />
    </n-layout-sider>

    <n-layout>
      <n-layout-header bordered class="h-16 flex items-center justify-between px-4">
        <div class="flex items-center gap-3">
          <n-button tertiary circle @click="themeStore.toggleCollapsed">
            <template #icon><n-icon><menu-outline /></n-icon></template>
          </n-button>
          <n-breadcrumb>
            <n-breadcrumb-item v-for="item in breadcrumbItems" :key="item.key">
              {{ item.label }}
            </n-breadcrumb-item>
          </n-breadcrumb>
        </div>

        <n-space align="center" size="large">
          <n-tooltip trigger="hover">
            <template #trigger>
              <n-button tertiary circle @click="themeStore.toggleDark">
                <template #icon>
                  <n-icon><moon-outline v-if="!themeStore.darkMode" /><sunny-outline v-else /></n-icon>
                </template>
              </n-button>
            </template>
            {{ themeStore.darkMode ? '浅色模式' : '深色模式' }}
          </n-tooltip>

          <n-dropdown :options="dropdownOptions" @select="handleDropdownSelect" placement="bottom-end" trigger="click">
            <div class="flex items-center gap-2.5 cursor-pointer px-3 py-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-700 transition-all duration-200 border border-transparent hover:border-gray-200 dark:hover:border-gray-600 group">
              <n-avatar
                :src="authStore.userInfo?.avatar"
                round
                size="small"
                :fallback-src="`https://api.dicebear.com/7.x/avataaars/svg?seed=${authStore.userInfo?.username}`"
                class="ring-2 ring-transparent group-hover:ring-blue-400 transition-all duration-200"
              />
              <div class="flex flex-col leading-tight">
                <span class="text-sm font-semibold">{{ authStore.userInfo?.realName || authStore.userInfo?.username }}</span>
                <span class="text-xs text-gray-400">{{ userRole }}</span>
              </div>
              <n-icon size="14" color="#999" class="ml-0.5 transition-transform duration-200 group-hover:rotate-180">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="6 9 12 15 18 9" /></svg>
              </n-icon>
            </div>
          </n-dropdown>
        </n-space>
      </n-layout-header>

      <n-layout-content
        :native-scrollbar="false"
        class="p-6"
        :style="{ minHeight: 'calc(100vh - 64px)', background: themeStore.darkMode ? '#1a1a2e' : '#f5f7fa' }"
      >
        <router-view />
      </n-layout-content>
    </n-layout>
  </n-layout>
</template>
