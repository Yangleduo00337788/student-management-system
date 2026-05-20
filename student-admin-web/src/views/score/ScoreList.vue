<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { NCard, NDataTable, NButton, NIcon, NSpace, NInput, NInputNumber, NSelect, NTag, NModal, NForm, NFormItem, useMessage } from 'naive-ui'
import { RefreshOutline, TrendingUpOutline, ListOutline, AlertCircleOutline } from '@vicons/ionicons5'
import type { DataTableColumns } from 'naive-ui'
import request from '@/utils/request'
import { aiPredict } from '@/api/ai'
import type { ScoreVO, PredictionVO } from '@/types/api'

const message = useMessage()
const data = ref<ScoreVO[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const showPredictModal = ref(false)
const prediction = ref<PredictionVO | null>(null)

const columns: DataTableColumns<ScoreVO> = [
  { title: '学生', key: 'studentName', width: 100 },
  { title: '课程', key: 'courseName', ellipsis: true },
  { title: '平时成绩', key: 'usualScore', width: 100 },
  { title: '期末成绩', key: 'finalScore', width: 100 },
  { title: '总评', key: 'totalScore', width: 80 },
  { title: '绩点', key: 'gradePoint', width: 70 },
  {
    title: '等级', key: 'gradeLevel', width: 70,
    render: (row) => h(NTag, {
      type: row.gradeLevel === 'A' ? 'success' : row.gradeLevel === 'B' ? 'primary' : row.gradeLevel === 'C' ? 'warning' : 'error',
      size: 'small',
    }, { default: () => row.gradeLevel }),
  },
  {
    title: '操作', key: 'actions', width: 120,
    render: (row) => h(NButton, { size: 'tiny', type: 'success', onClick: () => doPredict(row.studentId, row.courseId) },
      { default: () => 'AI预测', icon: () => h(TrendingUpOutline) }),
  },
]

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/score/page', { params: { page: page.value, pageSize: pageSize.value } })
    data.value = res.records || []
    total.value = res.total || 0
  } catch (e: any) { message.error(e.message) } finally { loading.value = false }
}

const doPredict = async (studentId: number, courseId: number) => {
  try {
    prediction.value = await aiPredict(studentId, courseId)
    showPredictModal.value = true
  } catch (e: any) { message.error(e.message || '预测失败') }
}

onMounted(loadData)
</script>

<template>
  <div>
    <n-card>
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-2">
          <n-icon size="22" color="#2080F0"><list-outline /></n-icon>
          <h3 class="text-lg font-semibold">成绩列表</h3>
        </div>
        <n-button type="success" @click="loadData">
          <template #icon><n-icon><refresh-outline /></n-icon></template>
          刷新数据
        </n-button>
      </div>
      <n-data-table
        :columns="columns"
        :data="data"
        :loading="loading"
        :pagination="{ page: page, pageSize: pageSize, itemCount: total, onChange: (p: number) => { page = p; loadData() } }"
        :bordered="false"
        :single-line="false"
      />
    </n-card>

    <n-modal v-model:show="showPredictModal" title="AI 成绩预测" preset="card" style="width: 500px">
      <div v-if="prediction" class="space-y-4">
        <div class="bg-blue-50 dark:bg-blue-900/20 rounded-xl p-4">
          <div class="flex items-center justify-between mb-2">
            <span class="text-gray-500">预测成绩</span>
            <span class="text-3xl font-bold text-blue-600">{{ prediction.predictedScore }}</span>
          </div>
          <div class="flex items-center justify-between mb-2">
            <span class="text-gray-500">风险等级</span>
            <n-tag :type="prediction.riskLevel === 'high' ? 'error' : prediction.riskLevel === 'medium' ? 'warning' : 'success'" round>
              {{ prediction.riskLevel === 'high' ? '高风险' : prediction.riskLevel === 'medium' ? '中风险' : '低风险' }}
            </n-tag>
          </div>
          <div class="flex items-center justify-between">
            <span class="text-gray-500">置信度</span>
            <span class="font-semibold">{{ prediction.confidence }}%</span>
          </div>
        </div>
        <div>
          <div class="flex items-center gap-2 font-semibold mb-1">
            <n-icon size="18" color="#18A058"><list-outline /></n-icon>
            <span>学习建议</span>
          </div>
          <p class="text-sm text-gray-600 dark:text-gray-400">{{ prediction.suggestion || '暂无建议' }}</p>
        </div>
        <div v-if="prediction.riskReason">
          <div class="flex items-center gap-2 font-semibold mb-1">
            <n-icon size="18" color="#D03050"><alert-circle-outline /></n-icon>
            <span>风险原因</span>
          </div>
          <p class="text-sm text-red-500">{{ prediction.riskReason }}</p>
        </div>
      </div>
      <template #footer>
        <n-button @click="showPredictModal = false">关闭</n-button>
      </template>
    </n-modal>
  </div>
</template>
