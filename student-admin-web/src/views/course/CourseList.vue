<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { NCard, NDataTable, NButton, NIcon, NSpace, NInput, NTag, NModal, NForm, NFormItemGi, NGrid, NInputNumber, NSelect, useMessage, NPopconfirm } from 'naive-ui'
import { AddOutline, PencilOutline, TrashOutline, SearchOutline } from '@vicons/ionicons5'
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'
import { useAuthStore } from '@/store/auth'
import request from '@/utils/request'
const authStore = useAuthStore()

interface CourseVO { id: number; courseName: string; courseCode: string; teacherId: number; teacherName: string; credit: number; semester: string; selectedCount: number; maxStudent: number; status: number }

const message = useMessage()
const data = ref<CourseVO[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const searchName = ref('')
const showModal = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInst | null>(null)
const teacherOptions = ref<{ label: string; value: number }[]>([])

const form = ref({ courseName: '', courseCode: '', teacherId: null as number | null, teacherName: '', credit: 3, semester: '', maxStudent: 100, status: 0 })

const rules: FormRules = {
  courseName: [
    { required: true, message: '请输入课程名称', trigger: ['input', 'blur'] },
    { min: 2, max: 50, message: '课程名称长度 2-50 个字符', trigger: ['input', 'blur'] },
  ],
  courseCode: [
    { required: true, message: '请输入课程编号', trigger: ['input', 'blur'] },
    { pattern: /^[A-Za-z0-9]{2,20}$/, message: '课程编号为 2-20 位字母数字组合', trigger: ['input', 'blur'] },
  ],
  teacherId: { validator: (_rule: any, value: any) => value !== null && value !== undefined, message: '请选择授课教师', trigger: ['blur', 'change'] },
  semester: { required: true, message: '请选择学期', trigger: ['blur', 'change'] },
}

const statusMap = ['未发布', '选课中', '授课中', '已结课']

const columns: DataTableColumns<CourseVO> = [
  { title: '课程编号', key: 'courseCode', width: 100 },
  { title: '课程名称', key: 'courseName' },
  { title: '授课教师', key: 'teacherName', width: 100 },
  { title: '学分', key: 'credit', width: 60 },
  { title: '学期', key: 'semester', width: 120 },
  { title: '选课/上限', key: 'maxStudent', width: 90, render: (row) => `${row.selectedCount || 0}/${row.maxStudent}` },
  {
    title: '状态', key: 'status', width: 80,
    render: (row) => h(NTag, { type: row.status === 2 ? 'success' : row.status === 1 ? 'warning' : 'info', size: 'small' }, () => statusMap[row.status] || '未知'),
  },
  {
    title: '操作', key: 'actions', width: 150,
    render: (row) => h(NSpace, {}, () => [
      ...(authStore.hasPermission('course:edit') ? [h(NButton, { size: 'tiny', type: 'success', onClick: () => edit(row) }, { default: () => '编辑', icon: () => h(PencilOutline) })] : []),
      ...(authStore.hasPermission('course:delete') ? [h(NPopconfirm, { onPositiveClick: () => remove(row.id) }, { default: () => '确认删除?', trigger: () => h(NButton, { size: 'tiny', type: 'error', onClick: () => {} }, { default: () => '删除', icon: () => h(TrashOutline) }) })] : []),
    ]),
  },
]

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/course/page', { params: { page: page.value, pageSize: pageSize.value, courseName: searchName.value } })
    data.value = res.records || []
    total.value = res.total || 0
  } catch (e: any) { message.error(e.message || '请求失败，请检查后端服务是否已启动') } finally { loading.value = false }
}

const edit = (row: CourseVO) => {
  editingId.value = row.id
  form.value = { courseName: row.courseName, courseCode: row.courseCode, teacherId: (row as any).teacherId, teacherName: row.teacherName, credit: row.credit, semester: row.semester, maxStudent: row.maxStudent, status: row.status }
  showModal.value = true
}

const loadTeachers = async () => {
  try {
    const res: any = await request.get('/user/teacher/page', { params: { page: 1, pageSize: 999 } })
    teacherOptions.value = (res.records || []).map((t: any) => ({ label: t.realName, value: t.userId }))
  } catch (_) {}
}

const remove = async (id: number) => {
  try { await request.delete(`/course/${id}`); message.success('删除成功'); await loadData() }
  catch (e: any) { message.error(e.message) }
}

const save = async () => {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  try {
    if (editingId.value) {
      await request.put(`/course/${editingId.value}`, form.value)
      message.success('更新成功')
    } else {
      await request.post('/course', form.value)
      message.success('新增成功')
    }
    page.value = 1
    await loadData()
    showModal.value = false
  } catch (e: any) { message.error(e.message) }
}

const openAdd = () => {
  editingId.value = null
  form.value = { courseName: '', courseCode: '', teacherId: null, teacherName: '', credit: 3, semester: '', maxStudent: 100, status: 0 }
  showModal.value = true
}

onMounted(() => { loadData(); loadTeachers() })
</script>

<template>
  <div>
    <n-card>
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-3">
          <n-input v-model:value="searchName" placeholder="搜索课程名称" clearable style="width: 200px" @keydown.enter="loadData" />
          <n-button type="success" @click="loadData">
            <template #icon><n-icon><search-outline /></n-icon></template>
            搜索
          </n-button>
          <n-button @click="searchName = ''; loadData()">重置</n-button>
        </div>
        <n-button v-if="authStore.hasPermission('course:add')" type="success" @click="openAdd">
          <template #icon><n-icon><add-outline /></n-icon></template>
          新增课程
        </n-button>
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

    <n-modal v-model:show="showModal" :title="editingId ? '编辑课程' : '新增课程'" preset="card" style="width: 600px">
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="100">
        <n-grid :cols="2" :x-gap="16">
          <n-form-item-gi label="课程名称" path="courseName">
            <n-input v-model:value="form.courseName" />
          </n-form-item-gi>
          <n-form-item-gi label="课程编号" path="courseCode">
            <n-input v-model:value="form.courseCode" />
          </n-form-item-gi>
          <n-form-item-gi label="授课教师" path="teacherId">
            <n-select v-model:value="form.teacherId" :options="teacherOptions" placeholder="请选择授课教师" filterable />
          </n-form-item-gi>
          <n-form-item-gi label="学分" path="credit">
            <n-input-number v-model:value="form.credit" :min="0.5" :max="20" :step="0.5" />
          </n-form-item-gi>
          <n-form-item-gi label="学期" path="semester">
            <n-select v-model:value="form.semester" :options="[
              { label: '2024-2025-1', value: '2024-2025-1' }, { label: '2024-2025-2', value: '2024-2025-2' },
              { label: '2025-2026-1', value: '2025-2026-1' }, { label: '2025-2026-2', value: '2025-2026-2' },
            ]" />
          </n-form-item-gi>
          <n-form-item-gi label="人数上限" path="maxStudent">
            <n-input-number v-model:value="form.maxStudent" :min="1" :max="500" />
          </n-form-item-gi>
          <n-form-item-gi label="状态" path="status">
            <n-select v-model:value="form.status" :options="[
              { label: '未发布', value: 0 }, { label: '选课中', value: 1 },
              { label: '授课中', value: 2 }, { label: '已结课', value: 3 },
            ]" />
          </n-form-item-gi>
        </n-grid>
      </n-form>
      <template #footer>
        <div class="flex justify-end gap-3">
          <n-button @click="showModal = false">取消</n-button>
          <n-button type="success" @click="save">保存</n-button>
        </div>
      </template>
    </n-modal>
  </div>
</template>
