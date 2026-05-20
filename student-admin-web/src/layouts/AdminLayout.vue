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
  { label: '工作台', key: '/dashboard', icon: () => h(GridOutline) },
  { label: '数据大屏', key: '/dashboard/data-screen', icon: () => h(BarChartOutline) },
  { label: '学生管理', key: '/student', icon: () => h(PeopleOutline), show: authStore.hasPermission('student:list') },
  { label: '教师管理', key: '/teacher', icon: () => h(PersonOutline), show: authStore.hasPermission('teacher:list') },
  { label: '班级管理', key: '/class', icon: () => h(SchoolOutline), show: authStore.hasPermission('class:list') },
  { label: '课程管理', key: '/course', icon: () => h(BookOutline), show: authStore.hasPermission('course:list') },
  { label: '成绩管理', key: '/score', icon: () => h(DocumentTextOutline), show: authStore.hasPermission('score:list') },
  {
    label: 'AI 智能中心', key: 'ai-group', icon: () => h(SparklesOutline),
    children: [
      { label: 'AI 对话', key: '/ai/chat', icon: () => h(ChatbubblesOutline) },
      { label: 'AI 分析', key: '/ai', icon: () => h(SparklesOutline) },
    ],
  },
  { label: '消息通知', key: '/message', icon: () => h(NotificationsOutline) },
  { label: '文件管理', key: '/file', icon: () => h(FolderOutline) },
  { label: '系统设置', key: '/system', icon: () => h(SettingsOutline), show: authStore.hasPermission('system:config') },
].filter(m => m.show !== false))

const dropdownOptions = [
  { label: '个人信息', key: 'profile', icon: () => h(PersonCircleOutline) },
  { type: 'divider' as const },
  { label: '退出登录', key: 'logout', icon: () => h(LogOutOutline) },
]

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

          <n-dropdown :options="dropdownOptions" @select="handleDropdownSelect">
            <div class="flex items-center gap-2 cursor-pointer px-3 py-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors border border-transparent hover:border-gray-200 dark:hover:border-gray-600">
              <n-avatar
                :src="authStore.userInfo?.avatar"
                round
                size="small"
                :fallback-src="`https://api.dicebear.com/7.x/avataaars/svg?seed=${authStore.userInfo?.username}`"
              />
              <span class="text-sm font-medium">{{ authStore.userInfo?.realName || authStore.userInfo?.username }}</span>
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
