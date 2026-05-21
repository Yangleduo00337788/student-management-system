<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { useRouter } from 'vue-router'
import {
  NCard, NDataTable, NButton, NIcon, NSpace, NInput, NTag,
  NModal, NForm, NFormItem, NSelect, NDatePicker, NInputNumber,
  useMessage, useDialog, NPopconfirm,
} from 'naive-ui'
import { AddOutline, PencilOutline, TrashOutline, SearchOutline, DownloadOutline } from '@vicons/ionicons5'
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'
import { useAuthStore } from '@/store/auth'
import request from '@/utils/request'
import type { StudentVO } from '@/types/api'
const authStore = useAuthStore()

const router = useRouter()
const message = useMessage()
const dialog = useDialog()
const data = ref<StudentVO[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const searchName = ref('')
const showModal = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInst | null>(null)

const form = ref({
  username: '', password: '', realName: '', studentNo: '',
  classId: null, grade: '', major: '', email: '', phone: '',
  gender: null, enrollmentYear: null,
})

const rules: FormRules = {
  username: { required: true, message: '请输入用户名', trigger: ['input', 'blur'] },
  password: { required: true, message: '请输入密码', trigger: ['input', 'blur'] },
  realName: [
    { required: true, message: '请输入真实姓名', trigger: ['input', 'blur'] },
    { min: 2, max: 20, message: '真实姓名长度 2-20 个字符', trigger: ['input', 'blur'] },
  ],
  studentNo: [
    { required: true, message: '请输入学号', trigger: ['input', 'blur'] },
    { pattern: /^\d{8,12}$/, message: '学号格式为 8-12 位数字', trigger: ['input', 'blur'] },
  ],
  grade: { required: true, message: '请输入年级', trigger: ['input', 'blur'] },
  major: { required: true, message: '请输入专业', trigger: ['input', 'blur'] },
  phone: { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: ['input', 'blur'] },
  email: { type: 'email', message: '请输入正确的邮箱格式', trigger: ['input', 'blur'] },
  gender: { validator: (_rule: any, value: any) => value !== null && value !== undefined, message: '请选择性别', trigger: ['blur', 'change'] },
  enrollmentYear: { type: 'number', required: true, message: '请输入入学年份', trigger: ['input', 'blur'] },
}

const columns: DataTableColumns<StudentVO> = [
  { title: '学号', key: 'studentNo', width: 120 },
  { title: '姓名', key: 'realName', width: 100 },
  { title: '班级', key: 'className', width: 120 },
  { title: '年级', key: 'grade', width: 80 },
  { title: '专业', key: 'major', ellipsis: true },
  { title: '手机号', key: 'phone', width: 130 },
  { title: '邮箱', key: 'email', ellipsis: true },
  { title: '状态', key: 'status', width: 80, render: (row) => h(NTag, { type: row.status === 1 ? 'success' : 'error', size: 'small' }, { default: () => row.status === 1 ? '启用' : '禁用' }) },
  { title: '操作', key: 'actions', width: 150,     render: (row) => h(NSpace, {}, { default: () => [
    ...(authStore.hasPermission('student:edit') ? [h(NButton, { size: 'tiny', type: 'success', onClick: () => edit(row) }, { default: () => '编辑', icon: () => h(PencilOutline) })] : []),
    ...(authStore.hasPermission('student:delete') ? [h(NPopconfirm, { onPositiveClick: () => remove(row.id) }, { default: () => '确认删除?', trigger: () => h(NButton, { size: 'tiny', type: 'error', onClick: () => {} }, { default: () => '删除', icon: () => h(TrashOutline) }) })] : []),
  ]})},
]

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/user/student/page', { params: { page: page.value, pageSize: pageSize.value, realName: searchName.value } })
    data.value = res.records || []
    total.value = res.total || 0
  } catch (e: any) {
    message.error(e.message || '请求失败，请检查后端服务是否已启动')
  } finally {
    loading.value = false
  }
}

const edit = (row: any) => {
  editingId.value = row.id
  form.value = { username: row.username, password: '', realName: row.realName, studentNo: row.studentNo, classId: row.classId, grade: row.grade, major: row.major, email: row.email, phone: row.phone, gender: row.gender, enrollmentYear: row.enrollmentYear }
  showModal.value = true
}

const remove = async (id: number) => {
  try {
    await request.delete(`/user/student/${id}`)
    message.success('删除成功')
    await loadData()
  } catch (e: any) {
    message.error(e.message || '删除失败')
  }
}

const save = async () => {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  try {
    if (editingId.value) {
      await request.put(`/user/student/${editingId.value}`, form.value)
      message.success('更新成功')
    } else {
      await request.post('/user/student', form.value)
      message.success('新增成功')
    }
    page.value = 1
    await loadData()
    showModal.value = false
  } catch (e: any) {
    message.error(e.message || '保存失败')
  }
}

const openAdd = () => {
  editingId.value = null
  form.value = { username: '', password: '', realName: '', studentNo: '', classId: null, grade: '', major: '', email: '', phone: '', gender: null, enrollmentYear: null }
  showModal.value = true
}

onMounted(loadData)
</script>

<template>
  <div>
    <n-card>
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-3">
          <n-input v-model:value="searchName" placeholder="搜索学生姓名" clearable style="width: 200px" @keydown.enter="loadData" />
          <n-button type="success" @click="loadData">
            <template #icon><n-icon><search-outline /></n-icon></template>
            搜索
          </n-button>
          <n-button @click="searchName = ''; loadData()">重置</n-button>
        </div>
        <n-button v-if="authStore.hasPermission('student:add')" type="success" @click="openAdd">
          <template #icon><n-icon><add-outline /></n-icon></template>
          新增学生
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

    <n-modal v-model:show="showModal" :title="editingId ? '编辑学生' : '新增学生'" preset="card" style="width: 700px">
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="100">
        <n-grid :cols="2" :x-gap="16">
          <n-form-item-gi label="用户名" path="username">
            <n-input v-model:value="form.username" :disabled="!!editingId" />
          </n-form-item-gi>
          <n-form-item-gi label="密码" path="password" v-if="!editingId">
            <n-input v-model:value="form.password" type="password" />
          </n-form-item-gi>
          <n-form-item-gi label="真实姓名" path="realName">
            <n-input v-model:value="form.realName" />
          </n-form-item-gi>
          <n-form-item-gi label="学号" path="studentNo">
            <n-input v-model:value="form.studentNo" />
          </n-form-item-gi>
          <n-form-item-gi label="年级" path="grade">
            <n-input v-model:value="form.grade" />
          </n-form-item-gi>
          <n-form-item-gi label="专业" path="major">
            <n-input v-model:value="form.major" />
          </n-form-item-gi>
          <n-form-item-gi label="手机号" path="phone">
            <n-input v-model:value="form.phone" />
          </n-form-item-gi>
          <n-form-item-gi label="邮箱" path="email">
            <n-input v-model:value="form.email" />
          </n-form-item-gi>
          <n-form-item-gi label="性别" path="gender">
            <n-select v-model:value="form.gender" :options="[{ label: '男', value: 1 }, { label: '女', value: 2 }, { label: '未知', value: 0 }]" />
          </n-form-item-gi>
          <n-form-item-gi label="入学年份" path="enrollmentYear">
            <n-input-number v-model:value="form.enrollmentYear" :min="2000" :max="2030" />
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
