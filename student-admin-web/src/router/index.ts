import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginPage.vue'),
    meta: { title: '登录', noAuth: true },
  },
  {
    path: '/',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Workbench.vue'),
        meta: { title: '工作台', icon: 'grid-outline' },
      },
      {
        path: 'dashboard/data-screen',
        name: 'DataScreen',
        component: () => import('@/views/dashboard/DataScreen.vue'),
        meta: { title: '数据大屏', icon: 'bar-chart-outline' },
      },
      {
        path: 'student',
        name: 'Student',
        component: () => import('@/views/student/StudentList.vue'),
        meta: { title: '学生管理', icon: 'people-outline', permission: 'student:list' },
      },
      {
        path: 'teacher',
        name: 'Teacher',
        component: () => import('@/views/teacher/TeacherList.vue'),
        meta: { title: '教师管理', icon: 'person-outline', permission: 'teacher:list' },
      },
      {
        path: 'class',
        name: 'Class',
        component: () => import('@/views/class/ClassList.vue'),
        meta: { title: '班级管理', icon: 'school-outline', permission: 'class:list' },
      },
      {
        path: 'course',
        name: 'Course',
        component: () => import('@/views/course/CourseList.vue'),
        meta: { title: '课程管理', icon: 'book-outline', permission: 'course:list' },
      },
      {
        path: 'score',
        name: 'Score',
        component: () => import('@/views/score/ScoreList.vue'),
        meta: { title: '成绩管理', icon: 'document-text-outline', permission: 'score:list' },
      },
      {
        path: 'ai',
        name: 'AICenter',
        component: () => import('@/views/ai/AICenter.vue'),
        meta: { title: 'AI 智能中心', icon: 'sparkles-outline' },
      },
      {
        path: 'ai/chat',
        name: 'AIChat',
        component: () => import('@/views/ai/AIChat.vue'),
        meta: { title: 'AI 对话', icon: 'chatbubbles-outline' },
      },
      {
        path: 'message',
        name: 'Message',
        component: () => import('@/views/message/MessageList.vue'),
        meta: { title: '消息通知', icon: 'notifications-outline' },
      },
      {
        path: 'file',
        name: 'File',
        component: () => import('@/views/file/FileManager.vue'),
        meta: { title: '文件管理', icon: 'folder-outline' },
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/ProfilePage.vue'),
        meta: { title: '个人中心', icon: 'person-outline' },
      },
      {
        path: 'system',
        name: 'System',
        component: () => import('@/views/system/SystemConfig.vue'),
        meta: { title: '系统设置', icon: 'settings-outline', permission: 'system:config' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.noAuth) {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router
