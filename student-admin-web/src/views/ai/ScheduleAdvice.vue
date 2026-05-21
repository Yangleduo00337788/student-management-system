<script setup lang="ts">
import { ref } from 'vue'
import { useMessage } from 'naive-ui'
import { NCard, NButton, NIcon, NSpin, NEmpty, NTag, NDataTable, NSpace } from 'naive-ui'
import { CalendarOutline, SparklesOutline, RefreshOutline } from '@vicons/ionicons5'
import { aiSchedule } from '@/api/ai'
import type { ScheduleVO } from '@/types/api'
import type { DataTableColumns } from 'naive-ui'

const message = useMessage()
const loading = ref(false)
const result = ref<ScheduleVO | null>(null)

const columns: DataTableColumns<any> = [
  { title: '课程名称', key: 'courseName' },
  { title: '授课教师', key: 'teacherName' },
  { title: '建议时间', key: 'suggestedTime' },
  { title: '建议教室', key: 'suggestedClassroom' },
  { title: '理由', key: 'reason', ellipsis: true },
]

const doGenerate = async () => {
  loading.value = true
  result.value = null
  try {
    result.value = await aiSchedule()
  } catch (e: any) { message.error(e.message || '生成失败') }
  finally { loading.value = false }
}
</script>

<template>
  <div>
    <n-card>
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-3">
          <n-icon size="28" color="#EC4899"><calendar-outline /></n-icon>
          <h3 class="text-xl font-bold">AI 智能排课</h3>
        </div>
        <n-button type="success" @click="doGenerate" :loading="loading">
          <template #icon><n-icon><sparkles-outline /></n-icon></template>
          AI 生成排课建议
        </n-button>
      </div>
    </n-card>

    <n-card v-if="loading" class="mt-4">
      <div class="flex justify-center py-12">
        <n-spin size="large" />
      </div>
    </n-card>

    <n-card v-else-if="!result" class="mt-4">
      <n-empty description="点击「AI 生成排课建议」获取排课方案" />
    </n-card>

    <template v-else>
      <n-card class="mt-4">
        <div class="flex items-center gap-2 mb-2">
          <n-icon size="20" color="#EC4899"><sparkles-outline /></n-icon>
          <span class="font-semibold">排课总建议</span>
        </div>
        <p class="text-gray-700 dark:text-gray-300 bg-pink-50 dark:bg-pink-900/20 p-3 rounded-lg">{{ result.advice }}</p>
      </n-card>

      <n-card v-if="result.items && result.items.length > 0" class="mt-4">
        <div class="flex items-center gap-2 mb-4">
          <n-icon size="20" color="#EC4899"><calendar-outline /></n-icon>
          <span class="font-semibold">详细课程安排</span>
        </div>
        <n-data-table :columns="columns" :data="result.items" :bordered="false" :single-line="false" />
      </n-card>
    </template>
  </div>
</template>
