<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { NCard, NButton, NSpace, NTag, NIcon, useMessage } from 'naive-ui'
import { SparklesOutline, ChatbubblesOutline, TrendingUpOutline, AlertCircleOutline, DocumentTextOutline, AnalyticsOutline, CalendarOutline, BulbOutline } from '@vicons/ionicons5'

const router = useRouter()
const message = useMessage()
const authStore = useAuthStore()

const allFeatures = [
  { title: 'AI 智能问答', desc: '校园知识问答、学习建议、课程咨询', icon: ChatbubblesOutline, color: '#2080F0', path: '/ai/chat' },
  { title: 'AI 成绩预测', desc: '基于历史数据预测成绩、挂科风险分析', icon: TrendingUpOutline, color: '#18A058', action: 'predict' },
  { title: 'AI 风险预警', desc: '智能检测成绩波动、出勤异常、挂科风险', icon: AlertCircleOutline, color: '#D03050', action: 'risk' },
  { title: 'AI 评语生成', desc: '自动生成班主任评语、学期总结评语', icon: DocumentTextOutline, color: '#F0A020', action: 'comment' },
  { title: 'AI 学习分析', desc: '个人学习画像、知识点掌握度分析', icon: AnalyticsOutline, color: '#7C3AED', action: 'analysis' },
  { title: 'AI 智能排课', desc: '智能排课算法、课表优化建议', icon: CalendarOutline, color: '#EC4899', action: 'schedule' },
]

const features = computed(() => {
  const isTeacher = authStore.roles.includes('ROLE_TEACHER')
  const isStudent = authStore.roles.includes('ROLE_STUDENT')
  return allFeatures.filter(f => {
    if (isTeacher && ['schedule', 'analysis', 'predict'].includes(f.action)) return false
    if (isStudent && f.action === 'comment') return false
    return true
  })
})

const handleAction = (feature: any) => {
  if (feature.path) {
    router.push(feature.path)
  } else if (feature.action === 'predict') {
    router.push('/score')
  } else if (feature.action === 'risk') {
    router.push('/dashboard')
  } else if (feature.action === 'comment') {
    router.push('/ai/comment')
  } else if (feature.action === 'analysis') {
    router.push('/ai/analysis')
  } else if (feature.action === 'schedule') {
    router.push('/ai/schedule')
  } else {
    message.info('功能开发中，敬请期待')
  }
}
</script>

<template>
  <div>
    <div class="mb-6">
      <div class="flex items-center gap-3">
        <n-icon size="32" color="#2080F0"><sparkles-outline /></n-icon>
        <h2 class="text-2xl font-bold">AI 智能中心</h2>
      </div>
      <p class="text-gray-500 ml-11">基于 LangChain4j + DeepSeek 的企业级 AI 能力</p>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <n-card
        v-for="feature in features"
        :key="feature.title"
        class="group cursor-pointer hover:shadow-xl transition-all duration-300 hover:-translate-y-1"
        @click="handleAction(feature)"
      >
        <div class="flex items-start gap-4">
          <n-icon size="36" :color="feature.color"><component :is="feature.icon" /></n-icon>
          <div class="flex-1">
            <h3 class="text-lg font-semibold mb-1">{{ feature.title }}</h3>
            <p class="text-sm text-gray-500">{{ feature.desc }}</p>
            <div class="mt-3">
              <n-button size="tiny" :color="feature.color" secondary>
                立即体验
              </n-button>
            </div>
          </div>
        </div>
      </n-card>
    </div>

    <n-card class="mt-6 bg-gradient-to-r from-blue-600 to-indigo-600 text-white">
      <div class="flex items-center justify-between">
        <div class="flex items-start gap-3">
          <n-icon size="28" color="#fff"><bulb-outline /></n-icon>
          <div>
            <h3 class="text-xl font-bold">AI 提示</h3>
            <p class="text-blue-100 mt-1">试试在 AI 对话中问："分析小明同学的学习情况" 或 "生成班级成绩报告"</p>
          </div>
        </div>
        <n-button type="primary" ghost @click="router.push('/ai/chat')">
          开始对话
        </n-button>
      </div>
    </n-card>
  </div>
</template>
