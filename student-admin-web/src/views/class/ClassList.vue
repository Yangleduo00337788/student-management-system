<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { NCard, NDataTable, NButton, NIcon, NSpace, NInput, NTag, NModal, NForm, NFormItemGi, NGrid, NInputNumber, NSelect, useMessage, NPopconfirm } from 'naive-ui'
import { AddOutline, PencilOutline, TrashOutline, SearchOutline } from '@vicons/ionicons5'
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'
import { useAuthStore } from '@/store/auth'
import request from '@/utils/request'
const authStore = useAuthStore()

interface ClassVO { id: number; className: string; grade: string; major: string; department: string; headTeacherId: number; headTeacherName: string; studentCount: number; maxStudent: number; status: number }

const message = useMessage()
const data = ref<ClassVO[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const searchName = ref('')
const showModal = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInst | null>(null)
const teacherOptions = ref<{ label: string; value: number }[]>([])

const form = ref({ className: '', grade: '', major: '', department: '', headTeacherId: null as number | null, maxStudent: 50, status: 1, enrollmentYear: null as number | null })

const rules: FormRules = {
  className: [
    { required: true, message: '请输入班级名称', trigger: ['input', 'blur'] },
    { min: 2, max: 30, message: '班级名称长度 2-30 个字符', trigger: ['input', 'blur'] },
  ],
  grade: { required: true, message: '请输入年级', trigger: ['input', 'blur'] },
  major: { required: true, message: '请输入专业', trigger: ['input', 'blur'] },
  department: { required: true, message: '请输入院系', trigger: ['input', 'blur'] },
  headTeacherId: { validator: (_rule: any, value: any) => value !== null && value !== undefined, message: '请选择班主任', trigger: ['blur', 'change'] },
}

const loadTeachers = async () => {
  try {
    const res: any = await request.get('/user/teacher/page', { params: { page: 1, pageSize: 999 } })
    teacherOptions.value = (res.records || []).map((t: any) => ({ label: t.realName, value: t.userId }))
  } catch (_) {}
}

const columns: DataTableColumns<ClassVO> = [
  { title: '班级名称', key: 'className' },
  { title: '年级', key: 'grade', width: 80 },
  { title: '专业', key: 'major' },
  { title: '院系', key: 'department' },
  { title: '班主任', key: 'headTeacherName' },
  { title: '人数', key: 'studentCount', width: 70 },
  { title: '上限', key: 'maxStudent', width: 70 },
  {
    title: '状态', key: 'status', width: 80,
    render: (row) => h(NTag, { type: row.status === 1 ? 'success' : 'info', size: 'small' }, () => row.status === 1 ? '在读' : '毕业'),
  },
  {
    title: '操作', key: 'actions', width: 150,
    render: (row) => h(NSpace, {}, () => [
      ...(authStore.hasPermission('class:edit') ? [h(NButton, { size: 'tiny', type: 'success', onClick: () => edit(row) }, { default: () => '编辑', icon: () => h(PencilOutline) })] : []),
      ...(authStore.hasPermission('class:delete') ? [h(NPopconfirm, { onPositiveClick: () => remove(row.id) }, { default: () => '确认删除?', trigger: () => h(NButton, { size: 'tiny', type: 'error', onClick: () => {} }, { default: () => '删除', icon: () => h(TrashOutline) }) })] : []),
    ]),
  },
]

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/class/page', { params: { page: page.value, pageSize: pageSize.value, className: searchName.value } })
    data.value = res.records || []
    total.value = res.total || 0
  } catch (e: any) { message.error(e.message || '请求失败，请检查后端服务是否已启动') } finally { loading.value = false }
}

const edit = (row: ClassVO) => {
  editingId.value = row.id
  form.value = { className: row.className, grade: row.grade, major: row.major, department: row.department, headTeacherId: (row as any).headTeacherId, maxStudent: row.maxStudent, status: row.status, enrollmentYear: (row as any).enrollmentYear }
  showModal.value = true
}

const remove = async (id: number) => {
  try { await request.delete(`/class/${id}`); message.success('删除成功'); await loadData() }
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
      await request.put(`/class/${editingId.value}`, form.value)
      message.success('更新成功')
    } else {
      await request.post('/class', form.value)
      message.success('新增成功')
    }
    page.value = 1
    await loadData()
    showModal.value = false
  } catch (e: any) { message.error(e.message) }
}

const openAdd = () => {
  editingId.value = null
  form.value = { className: '', grade: '', major: '', department: '', headTeacherId: null, maxStudent: 50, status: 1, enrollmentYear: null }
  showModal.value = true
}

onMounted(() => { loadData(); loadTeachers() })
</script>

<template>
  <div>
    <n-card>
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-3">
          <n-input v-model:value="searchName" placeholder="搜索班级名称" clearable style="width: 200px" @keydown.enter="loadData" />
          <n-button type="success" @click="loadData">
            <template #icon><n-icon><search-outline /></n-icon></template>
            搜索
          </n-button>
          <n-button @click="searchName = ''; loadData()">重置</n-button>
        </div>
        <n-button v-if="authStore.hasPermission('class:add')" type="success" @click="openAdd">
          <template #icon><n-icon><add-outline /></n-icon></template>
          新增班级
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

    <n-modal v-model:show="showModal" :title="editingId ? '编辑班级' : '新增班级'" preset="card" style="width: 600px">
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="100">
        <n-grid :cols="2" :x-gap="16">
          <n-form-item-gi label="班级名称" path="className">
            <n-input v-model:value="form.className" />
          </n-form-item-gi>
          <n-form-item-gi label="年级" path="grade">
            <n-input v-model:value="form.grade" />
          </n-form-item-gi>
          <n-form-item-gi label="专业" path="major">
            <n-input v-model:value="form.major" />
          </n-form-item-gi>
          <n-form-item-gi label="院系" path="department">
            <n-input v-model:value="form.department" />
          </n-form-item-gi>
          <n-form-item-gi label="班主任" path="headTeacherId">
            <n-select v-model:value="form.headTeacherId" :options="teacherOptions" placeholder="请选择班主任" filterable clearable />
          </n-form-item-gi>
          <n-form-item-gi label="入学年份" path="enrollmentYear">
            <n-input-number v-model:value="form.enrollmentYear" :min="2000" :max="2099" :step="1" placeholder="如 2024" />
          </n-form-item-gi>
          <n-form-item-gi label="人数上限" path="maxStudent">
            <n-input-number v-model:value="form.maxStudent" :min="1" :max="200" />
          </n-form-item-gi>
          <n-form-item-gi label="状态" path="status">
            <n-select v-model:value="form.status" :options="[
              { label: '在读', value: 1 },
              { label: '毕业', value: 0 },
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
