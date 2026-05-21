<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { NCard, NGrid, NGi, NStatistic, NButton, NSpace, NTag, NIcon, NTimeline, NTimelineItem, NEmpty, NSpin } from 'naive-ui'
import { useThemeStore } from '@/store/theme'
import { aiRiskWarning } from '@/api/ai'
import request from '@/utils/request'
import type { RiskWarningVO } from '@/types/api'
import { PeopleOutline, PersonOutline, BookOutline, SchoolOutline, AnalyticsOutline, AlertCircleOutline, ListOutline, CheckmarkCircleOutline } from '@vicons/ionicons5'

const router = useRouter()
const authStore = useAuthStore()
const themeStore = useThemeStore()
const riskData = ref<RiskWarningVO | null>(null)
const riskError = ref(false)
const riskLoading = ref(false)

const studentCount = ref(0)
const teacherCount = ref(0)
const courseCount = ref(0)
const classCount = ref(0)
const todayLogins = ref(0)
const activeTeachers = ref(0)
const onlineStudents = ref(0)
const activities = ref<any[]>([])

const loadStats = async () => {
  try {
    const data: any = await request.get('/user/dashboard/stats')
    studentCount.value = data.studentCount || 0
    teacherCount.value = data.teacherCount || 0
    courseCount.value = data.courseCount || 0
    classCount.value = data.classCount || 0
    todayLogins.value = data.todayLogins || 0
    activeTeachers.value = data.activeTeachers || 0
    onlineStudents.value = data.onlineStudents || 0
  } catch (_) {}
}

const loadActivities = async () => {
  try {
    activities.value = await request.get('/user/dashboard/activities') || []
  } catch (_) {}
}

onMounted(async () => {
  await Promise.all([loadStats(), loadActivities()])
  riskLoading.value = true
  aiRiskWarning().then(r => { riskData.value = r; riskError.value = false }).catch(() => { riskError.value = true }).finally(() => { riskLoading.value = false })
})
</script>

<template>
  <div>
    <div class="mb-6">
      <h2 class="text-2xl font-bold">{{ authStore.userInfo?.realName }}，欢迎回来！</h2>
      <p class="text-gray-500 mt-1">今天是 {{ new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }) }}</p>
    </div>

    <n-grid :cols="4" :x-gap="16" :y-gap="16" class="mb-6">
      <n-gi>
        <n-card :bordered="true" class="hover:shadow-lg transition-shadow cursor-pointer" @click="router.push('/student/list')">
          <div class="flex items-center justify-between">
            <div><n-statistic title="学生总数" :value="studentCount.toLocaleString()" /></div>
            <n-icon size="36" color="#2080F0"><people-outline /></n-icon>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card :bordered="true" class="hover:shadow-lg transition-shadow cursor-pointer" @click="router.push('/teacher/list')">
          <div class="flex items-center justify-between">
            <div><n-statistic title="教师总数" :value="teacherCount.toLocaleString()" /></div>
            <n-icon size="36" color="#18A058"><person-outline /></n-icon>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card :bordered="true" class="hover:shadow-lg transition-shadow cursor-pointer" @click="router.push('/course/list')">
          <div class="flex items-center justify-between">
            <div><n-statistic title="课程数量" :value="courseCount.toLocaleString()" /></div>
            <n-icon size="36" color="#F0A020"><book-outline /></n-icon>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card :bordered="true" class="hover:shadow-lg transition-shadow cursor-pointer" @click="router.push('/class/list')">
          <div class="flex items-center justify-between">
            <div><n-statistic title="班级数量" :value="classCount.toLocaleString()" /></div>
            <n-icon size="36" color="#D03050"><school-outline /></n-icon>
          </div>
        </n-card>
      </n-gi>
    </n-grid>

    <n-grid :cols="2" :x-gap="16">
      <n-gi>
        <n-card class="mb-4">
          <template #header>
            <div class="flex items-center gap-2">
              <n-icon size="20" color="#2080F0"><analytics-outline /></n-icon>
              <span class="font-semibold">数据概览</span>
            </div>
          </template>
          <div class="grid grid-cols-2 gap-4">
            <div class="bg-blue-50 dark:bg-blue-900/20 rounded-xl p-4">
              <div class="text-sm text-gray-500">今日登录</div>
              <div class="text-2xl font-bold text-blue-600">{{ todayLogins.toLocaleString() }}</div>
            </div>
            <div class="bg-green-50 dark:bg-green-900/20 rounded-xl p-4">
              <div class="text-sm text-gray-500">活跃教师</div>
              <div class="text-2xl font-bold text-green-600">{{ activeTeachers.toLocaleString() }}</div>
            </div>
            <div class="bg-orange-50 dark:bg-orange-900/20 rounded-xl p-4">
              <div class="text-sm text-gray-500">在线学生</div>
              <div class="text-2xl font-bold text-orange-600">{{ onlineStudents.toLocaleString() }}</div>
            </div>
            <div class="bg-red-50 dark:bg-red-900/20 rounded-xl p-4">
              <div class="text-sm text-gray-500">风险预警</div>
              <div class="text-2xl font-bold text-red-600">{{ riskData?.totalRisks || 0 }}</div>
            </div>
          </div>
        </n-card>

        <n-card v-if="riskLoading" class="mb-4">
          <template #header>
            <div class="flex items-center gap-2">
              <n-icon size="20" color="#D03050"><alert-circle-outline /></n-icon>
              <span class="font-semibold">AI 风险预警</span>
            </div>
          </template>
          <div class="flex items-center gap-3 py-4">
            <n-spin size="small" />
            <span class="text-gray-500">AI 正在分析全体学生数据，请稍候...</span>
          </div>
        </n-card>
        <n-card v-else-if="riskError" class="mb-4">
          <template #header>
            <div class="flex items-center gap-2">
              <n-icon size="20" color="#D03050"><alert-circle-outline /></n-icon>
              <span class="font-semibold">AI 风险预警</span>
            </div>
          </template>
          <n-empty description="AI 服务暂不可用，请检查 ai-service 是否已启动" />
        </n-card>
        <n-card v-else-if="riskData && riskData.totalRisks > 0">
          <template #header>
            <div class="flex items-center gap-2">
              <n-icon size="20" color="#D03050"><alert-circle-outline /></n-icon>
              <span class="font-semibold">AI 风险预警</span>
            </div>
          </template>
          <div v-for="item in riskData.riskItems.slice(0, 3)" :key="item.studentId" class="flex items-center justify-between py-2 border-b border-gray-100 dark:border-gray-700 last:border-0">
            <div>
              <span class="font-medium">{{ item.studentName }}</span>
              <span class="text-sm text-gray-500 ml-2">{{ item.className }}</span>
            </div>
            <div class="flex items-center gap-2">
              <n-tag :type="item.riskLevel === 'high' ? 'error' : item.riskLevel === 'medium' ? 'warning' : 'info'" size="small">
                {{ item.riskType }}
              </n-tag>
            </div>
          </div>
        </n-card>
        <n-card v-else-if="riskData && riskData.totalRisks === 0" class="mb-4">
          <template #header>
            <div class="flex items-center gap-2">
              <n-icon size="20" color="#18A058"><checkmark-circle-outline /></n-icon>
              <span class="font-semibold">AI 风险预警</span>
            </div>
          </template>
          <n-empty description="暂无风险预警，所有学生学习情况良好" />
        </n-card>
      </n-gi>

      <n-gi>
        <n-card>
          <template #header>
            <div class="flex items-center gap-2">
              <n-icon size="20" color="#18A058"><list-outline /></n-icon>
              <span class="font-semibold">最近动态</span>
            </div>
          </template>
          <n-timeline v-if="activities.length">
            <n-timeline-item v-for="act in activities" :key="act.content + act.time" :time="act.time" :type="act.type as any">
              {{ act.content }}
            </n-timeline-item>
          </n-timeline>
          <n-empty v-else description="暂无动态" />
        </n-card>
      </n-gi>
    </n-grid>
  </div>
</template>
