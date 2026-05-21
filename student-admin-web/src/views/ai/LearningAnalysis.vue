<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useMessage } from 'naive-ui'
import { NCard, NSelect, NButton, NSpace, NTag, NIcon, NSpin, NEmpty, NForm, NFormItem } from 'naive-ui'
import { AnalyticsOutline, SparklesOutline, AlertCircleOutline, BulbOutline, ListOutline, PeopleOutline } from '@vicons/ionicons5'
import { aiAnalysis } from '@/api/ai'
import request from '@/utils/request'
import type { AnalysisVO } from '@/types/api'

const message = useMessage()
const loading = ref(false)
const students = ref<{ label: string; value: number }[]>([])
const selectedStudent = ref<number | null>(null)
const result = ref<AnalysisVO | null>(null)

const loadStudents = async () => {
  try {
    const list: any[] = await request.get('/user/student/list') || []
    students.value = list.map((s: any) => ({ label: `${s.realName} (${s.studentNo})`, value: s.id }))
  } catch { students.value = [] }
}

const doAnalyze = async () => {
  if (!selectedStudent.value) { message.warning('请先选择学生'); return }
  loading.value = true
  result.value = null
  try {
    result.value = await aiAnalysis(selectedStudent.value)
  } catch (e: any) { message.error(e.message || '分析失败') }
  finally { loading.value = false }
}

onMounted(loadStudents)
</script>

<template>
  <div>
    <n-card>
      <div class="flex items-center gap-3 mb-4">
        <n-icon size="28" color="#7C3AED"><analytics-outline /></n-icon>
        <h3 class="text-xl font-bold">AI 学习分析</h3>
      </div>
      <div class="flex items-center gap-4 mb-4">
        <div class="w-64">
          <n-select v-model:value="selectedStudent" :options="students" filterable placeholder="请选择学生" />
        </div>
        <n-button type="success" @click="doAnalyze" :loading="loading">
          <template #icon><n-icon><sparkles-outline /></n-icon></template>
          AI 智能分析
        </n-button>
      </div>
    </n-card>

    <n-card v-if="loading" class="mt-4">
      <div class="flex justify-center py-12">
        <n-spin size="large" />
      </div>
    </n-card>

    <n-card v-else-if="!result" class="mt-4">
      <n-empty description="请选择学生并点击「AI 智能分析」" />
    </n-card>

    <n-card v-else class="mt-4">
      <div class="flex items-center gap-2 mb-4">
        <n-icon size="22" color="#7C3AED"><people-outline /></n-icon>
        <span class="text-lg font-semibold">{{ result.studentName }}</span>
        <n-tag v-if="result.className" size="small">{{ result.className }}</n-tag>
      </div>

      <div class="grid grid-cols-3 gap-4 mb-6">
        <div class="bg-purple-50 dark:bg-purple-900/20 rounded-xl p-4 text-center">
          <div class="text-sm text-gray-500">总评平均分</div>
          <div class="text-2xl font-bold text-purple-600">{{ result.avgScore?.toFixed(1) || '-' }}</div>
        </div>
        <div class="bg-blue-50 dark:bg-blue-900/20 rounded-xl p-4 text-center">
          <div class="text-sm text-gray-500">课程数</div>
          <div class="text-2xl font-bold text-blue-600">{{ result.courseCount || 0 }}</div>
        </div>
        <div class="bg-green-50 dark:bg-green-900/20 rounded-xl p-4 text-center">
          <div class="text-sm text-gray-500">出勤率</div>
          <div class="text-2xl font-bold text-green-600">{{ result.attendanceRate?.toFixed(1) || '-' }}%</div>
        </div>
      </div>

      <div v-if="result.analysis" class="mb-4">
        <div class="flex items-center gap-2 font-semibold mb-2">
          <n-icon size="18" color="#7C3AED"><list-outline /></n-icon>
          <span>综合评语</span>
        </div>
        <p class="text-gray-700 dark:text-gray-300 bg-gray-50 dark:bg-gray-800 p-3 rounded-lg">{{ result.analysis }}</p>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mb-4">
        <div v-if="result.strengths">
          <div class="flex items-center gap-2 font-semibold mb-2">
            <n-icon size="18" color="#18A058"><bulb-outline /></n-icon>
            <span>优势分析</span>
          </div>
          <p class="text-green-700 dark:text-green-300 bg-green-50 dark:bg-green-900/20 p-3 rounded-lg">{{ result.strengths }}</p>
        </div>
        <div v-if="result.weaknesses">
          <div class="flex items-center gap-2 font-semibold mb-2">
            <n-icon size="18" color="#D03050"><alert-circle-outline /></n-icon>
            <span>薄弱环节</span>
          </div>
          <p class="text-red-700 dark:text-red-300 bg-red-50 dark:bg-red-900/20 p-3 rounded-lg">{{ result.weaknesses }}</p>
        </div>
      </div>

      <div v-if="result.suggestion">
        <div class="flex items-center gap-2 font-semibold mb-2">
          <n-icon size="18" color="#2080F0"><sparkles-outline /></n-icon>
          <span>学习建议</span>
        </div>
        <p class="text-blue-700 dark:text-blue-300 bg-blue-50 dark:bg-blue-900/20 p-3 rounded-lg">{{ result.suggestion }}</p>
      </div>
    </n-card>
  </div>
</template>
