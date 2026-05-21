<script setup lang="ts">
import { ref } from 'vue'
import { NCard, NForm, NFormItem, NSelect, NButton, NInput, NSpace, NTag, NSpin, useMessage } from 'naive-ui'
import { aiGenerateComment } from '@/api/ai'
import request from '@/utils/request'

const message = useMessage()
const studentOptions = ref<{ label: string; value: number }[]>([])
const commentType = ref('semester')
const selectedStudent = ref<number | null>(null)
const loading = ref(false)
const result = ref<{ studentName: string; totalScore: string; performance: string; aiComment: string } | null>(null)

const loadStudents = async () => {
  try {
    const res: any = await request.get('/user/student/list')
    studentOptions.value = (res || []).map((s: any) => ({ label: s.realName || s.real_name, value: s.id || s.studentId }))
  } catch { message.error('加载学生列表失败') }
}

loadStudents()

const generate = async () => {
  if (!selectedStudent.value) { message.warning('请选择学生'); return }
  loading.value = true
  result.value = null
  try {
    const res: any = await aiGenerateComment(selectedStudent.value, commentType.value)
    result.value = res
  } catch (e: any) { message.error(e.message || '生成失败') }
  finally { loading.value = false }
}
</script>

<template>
  <div>
    <div class="mb-6">
      <h2 class="text-2xl font-bold">AI 评语生成</h2>
      <p class="text-gray-500 mt-1">智能生成班主任评语、学期总结评语</p>
    </div>

    <n-card class="mb-6">
      <n-form :label-width="100">
        <n-space vertical>
          <n-form-item label="选择学生">
            <n-select v-model:value="selectedStudent" :options="studentOptions" filterable placeholder="搜索学生姓名" clearable />
          </n-form-item>
          <n-form-item label="评语类型">
            <n-select v-model:value="commentType" :options="[{ label: '学期评语', value: 'semester' }, { label: '日常评语', value: 'daily' }]" />
          </n-form-item>
          <n-button type="primary" :loading="loading" @click="generate" :disabled="!selectedStudent">
            {{ loading ? 'AI 生成中...' : '生成评语' }}
          </n-button>
        </n-space>
      </n-form>
    </n-card>

    <n-card v-if="loading" class="mb-6">
      <div class="flex items-center gap-3 py-8 justify-center">
        <n-spin size="medium" />
        <span class="text-gray-500">AI 正在生成评语，请稍候...</span>
      </div>
    </n-card>

    <n-card v-else-if="result" class="mb-6">
      <template #header>
        <div class="flex items-center gap-2">
          <span class="font-semibold text-lg">{{ result.studentName }}</span>
          <n-tag type="primary" size="small">总评 {{ result.totalScore }}</n-tag>
          <n-tag type="success" size="small">{{ result.performance }}</n-tag>
        </div>
      </template>
      <n-input type="textarea" :value="result.aiComment" :autosize="{ minRows: 6, maxRows: 20 }" readonly />
    </n-card>
  </div>
</template>
