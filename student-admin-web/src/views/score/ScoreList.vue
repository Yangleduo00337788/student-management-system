<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import {
  NCard, NDataTable, NButton, NIcon, NSpace, NInputNumber, NSelect, NTag,
  NModal, NForm, NFormItem, NFormItemGi, NGrid, useMessage, useDialog, NPopconfirm,
} from 'naive-ui'
import { AddOutline, PencilOutline, TrashOutline, RefreshOutline, TrendingUpOutline, ListOutline, AlertCircleOutline } from '@vicons/ionicons5'
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'
import { useAuthStore } from '@/store/auth'
import request from '@/utils/request'
import { aiPredict } from '@/api/ai'
const authStore = useAuthStore()
import type { ScoreVO, PredictionVO } from '@/types/api'

const message = useMessage()
const dialog = useDialog()
const data = ref<ScoreVO[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const showModal = ref(false)
const showPredictModal = ref(false)
const prediction = ref<PredictionVO | null>(null)
const editingId = ref<number | null>(null)
const formRef = ref<FormInst | null>(null)
const studentOptions = ref<{ label: string; value: number }[]>([])
const courseOptions = ref<{ label: string; value: number }[]>([])

const form = ref({
  studentId: null as number | null,
  courseId: null as number | null,
  usualScore: null as number | null,
  midtermScore: null as number | null,
  finalScore: null as number | null,
})

const rules: FormRules = {
  studentId: { required: true, message: '请选择学生', trigger: ['change', 'blur'] },
  courseId: { required: true, message: '请选择课程', trigger: ['change', 'blur'] },
  usualScore: { required: true, type: 'number', message: '请输入平时成绩', trigger: ['input', 'blur'] },
  finalScore: { required: true, type: 'number', message: '请输入期末成绩', trigger: ['input', 'blur'] },
}

const columns: DataTableColumns<ScoreVO> = [
  { title: '学生', key: 'studentName', width: 100 },
  { title: '课程', key: 'courseName', ellipsis: true },
  { title: '平时', key: 'usualScore', width: 70 },
  { title: '期末', key: 'finalScore', width: 70 },
  { title: '总评', key: 'totalScore', width: 70 },
  { title: '绩点', key: 'gradePoint', width: 60 },
  {
    title: '等级', key: 'gradeLevel', width: 60,
    render: (row) => h(NTag, {
      type: row.gradeLevel === 'A' ? 'success' : row.gradeLevel === 'B' ? 'primary' : row.gradeLevel === 'C' ? 'warning' : 'error',
      size: 'small',
    }, { default: () => row.gradeLevel }),
  },
  {
    title: '操作', key: 'actions', width: 200,
    render: (row) => h(NSpace, null, {
      default: () => [
        ...(authStore.hasPermission('score:list') ? [h(NButton, { size: 'tiny', type: 'success', onClick: () => doPredict(row.studentId, row.courseId) },
          { default: () => 'AI预测', icon: () => h(TrendingUpOutline) })] : []),
        ...(authStore.hasPermission('score:edit') ? [h(NButton, { size: 'tiny', type: 'primary', onClick: () => openEdit(row) },
          { default: () => '编辑', icon: () => h(PencilOutline) })] : []),
        ...(authStore.hasPermission('score:delete') ? [h(NPopconfirm, { onPositiveClick: () => doDelete(row.id) },
          { default: () => '确认删除该成绩？', trigger: () => h(NButton, { size: 'tiny', type: 'error' },
            { default: () => '删除', icon: () => h(TrashOutline) }) })] : []),
      ],
    }),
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

const loadStudents = async () => {
  try {
    const list: any[] = await request.get('/user/student/list') || []
    studentOptions.value = list.map((s: any) => ({ label: `${s.realName} (${s.studentNo})`, value: s.id }))
  } catch (_) { studentOptions.value = [] }
}

const loadCourses = async () => {
  try {
    const list: any[] = await request.get('/course/list') || []
    courseOptions.value = list.map((c: any) => ({ label: c.courseName, value: c.id }))
  } catch (_) { courseOptions.value = [] }
}

const doPredict = async (studentId: number, courseId: number) => {
  try {
    prediction.value = await aiPredict(studentId, courseId)
    showPredictModal.value = true
  } catch (e: any) { message.error(e.message || '预测失败') }
}

const openAdd = () => {
  editingId.value = null
  form.value = { studentId: null, courseId: null, usualScore: null, midtermScore: null, finalScore: null }
  showModal.value = true
}

const openEdit = (row: ScoreVO) => {
  editingId.value = row.id
  form.value = {
    studentId: row.studentId,
    courseId: row.courseId,
    usualScore: row.usualScore,
    midtermScore: null,
    finalScore: row.finalScore,
  }
  showModal.value = true
}

const handleSave = async () => {
  try {
    await formRef.value?.validate()
  } catch { return }
  try {
    if (editingId.value) {
      await request.put(`/score/${editingId.value}`, form.value)
    } else {
      await request.post('/score', form.value)
    }
    message.success(editingId.value ? '编辑成功' : '新增成功')
    showModal.value = false
    await loadData()
  } catch (e: any) { message.error(e.message) }
}

const doDelete = async (id: number) => {
  try {
    await request.delete(`/score/${id}`)
    message.success('删除成功')
    await loadData()
  } catch (e: any) { message.error(e.message) }
}

onMounted(async () => {
  await Promise.all([loadData(), loadStudents(), loadCourses()])
})
</script>

<template>
  <div>
    <n-card>
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-2">
          <n-icon size="22" color="#2080F0"><list-outline /></n-icon>
          <h3 class="text-lg font-semibold">成绩列表</h3>
        </div>
        <n-space>
          <n-button v-if="authStore.hasPermission('score:add')" type="success" @click="openAdd">
            <template #icon><n-icon><add-outline /></n-icon></template>
            新增成绩
          </n-button>
          <n-button @click="loadData">
            <template #icon><n-icon><refresh-outline /></n-icon></template>
            刷新数据
          </n-button>
        </n-space>
      </div>
      <n-data-table
        :columns="columns"
        :data="data"
        :loading="loading"
        :pagination="{ page: page, pageSize: pageSize, pageSizes: [10, 20, 50, 100], showSizePicker: true, showQuickJumper: true, prefix: ({ itemCount }: any) => `共 ${itemCount} 条`, onChange: (p: number) => { page = p; loadData() }, onUpdatePageSize: (size: number) => { pageSize = size; page = 1; loadData() } }"
        :bordered="false"
        :single-line="false"
      />
    </n-card>

    <n-modal v-model:show="showModal" :title="editingId ? '编辑成绩' : '新增成绩'" preset="card" style="width: 600px">
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="top">
        <n-grid :cols="2" :x-gap="16">
          <n-form-item-gi path="studentId" label="学生">
            <n-select v-model:value="form.studentId" :options="studentOptions" filterable placeholder="请选择学生" />
          </n-form-item-gi>
          <n-form-item-gi path="courseId" label="课程">
            <n-select v-model:value="form.courseId" :options="courseOptions" filterable placeholder="请选择课程" />
          </n-form-item-gi>
          <n-form-item-gi path="usualScore" label="平时成绩">
            <n-input-number v-model:value="form.usualScore" placeholder="0-100" :min="0" :max="100" clearable />
          </n-form-item-gi>
          <n-form-item-gi path="midtermScore" label="期中成绩">
            <n-input-number v-model:value="form.midtermScore" placeholder="0-100" :min="0" :max="100" clearable />
          </n-form-item-gi>
          <n-form-item-gi path="finalScore" label="期末成绩">
            <n-input-number v-model:value="form.finalScore" placeholder="0-100" :min="0" :max="100" />
          </n-form-item-gi>
        </n-grid>
      </n-form>
      <template #footer>
        <n-space justify="end">
          <n-button @click="showModal = false">取消</n-button>
          <n-button type="success" @click="handleSave">保存</n-button>
        </n-space>
      </template>
    </n-modal>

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