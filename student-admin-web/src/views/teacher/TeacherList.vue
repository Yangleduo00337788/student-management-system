<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { NCard, NDataTable, NButton, NIcon, NSpace, NInput, NTag, NModal, NForm, NFormItem, NFormItemGi, NGrid, NSelect, useMessage, useDialog, NPopconfirm } from 'naive-ui'
import { AddOutline, PencilOutline, TrashOutline, SearchOutline } from '@vicons/ionicons5'
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'
import { useAuthStore } from '@/store/auth'
import request from '@/utils/request'
const authStore = useAuthStore()

interface TeacherVO {
  id: number; teacherNo: string; realName: string; department: string
  title: string; degree: string; phone: string; email: string; status: number
}

const message = useMessage()
const data = ref<TeacherVO[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const searchName = ref('')
const showModal = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInst | null>(null)

const form = ref({
  username: '', password: '', realName: '', teacherNo: '',
  department: '', title: '', degree: '', email: '', phone: '', gender: null,
})

const rules: FormRules = {
  username: { required: true, message: '请输入用户名', trigger: ['input', 'blur'] },
  password: { required: true, message: '请输入密码', trigger: ['input', 'blur'] },
  realName: [
    { required: true, message: '请输入真实姓名', trigger: ['input', 'blur'] },
    { min: 2, max: 20, message: '真实姓名长度 2-20 个字符', trigger: ['input', 'blur'] },
  ],
  teacherNo: [
    { required: true, message: '请输入工号', trigger: ['input', 'blur'] },
    { pattern: /^T\d{4,10}$/, message: '工号格式为 T + 4-10 位数字', trigger: ['input', 'blur'] },
  ],
  department: { required: true, message: '请输入院系', trigger: ['input', 'blur'] },
  title: { required: true, message: '请选择职称', trigger: ['blur', 'change'] },
  degree: { required: true, message: '请选择学历', trigger: ['blur', 'change'] },
  phone: { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: ['input', 'blur'] },
  email: { type: 'email', message: '请输入正确的邮箱格式', trigger: ['input', 'blur'] },
}

const columns: DataTableColumns<TeacherVO> = [
  { title: '工号', key: 'teacherNo', width: 100 },
  { title: '姓名', key: 'realName', width: 100 },
  { title: '院系', key: 'department', width: 120 },
  { title: '职称', key: 'title', width: 100 },
  { title: '学历', key: 'degree', width: 80 },
  { title: '手机号', key: 'phone', width: 130 },
  { title: '邮箱', key: 'email', ellipsis: true },
  { title: '状态', key: 'status', width: 80, render: (row) => h(NTag, { type: row.status === 1 ? 'success' : 'error', size: 'small' }, () => row.status === 1 ? '启用' : '禁用') },
  {
    title: '操作', key: 'actions', width: 150,
    render: (row) => h(NSpace, {}, () => [
      ...(authStore.hasPermission('teacher:edit') ? [h(NButton, { size: 'tiny', type: 'success', onClick: () => edit(row) }, { default: () => '编辑', icon: () => h(PencilOutline) })] : []),
      ...(authStore.hasPermission('teacher:delete') ? [h(NPopconfirm, { onPositiveClick: () => remove(row.id) }, { default: () => '确认删除?', trigger: () => h(NButton, { size: 'tiny', type: 'error', onClick: () => {} }, { default: () => '删除', icon: () => h(TrashOutline) }) })] : []),
    ]),
  },
]

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/user/teacher/page', { params: { page: page.value, pageSize: pageSize.value, realName: searchName.value } })
    data.value = res.records || []
    total.value = res.total || 0
  } catch (e: any) { message.error(e.message || '请求失败，请检查后端服务是否已启动') } finally { loading.value = false }
}

const edit = (row: TeacherVO) => {
  editingId.value = row.id
  form.value = { ...form.value, ...row, password: '' }
  showModal.value = true
}

const remove = async (id: number) => {
  try {
    await request.delete(`/user/teacher/${id}`)
    message.success('删除成功')
    await loadData()
  } catch (e: any) { message.error(e.message) }
}

const save = async () => {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  try {
    if (editingId.value) {
      await request.put(`/user/teacher/${editingId.value}`, form.value)
      message.success('更新成功')
    } else {
      await request.post('/user/teacher', form.value)
      message.success('新增成功')
    }
    page.value = 1
    await loadData()
    showModal.value = false
  } catch (e: any) { message.error(e.message) }
}

const openAdd = () => {
  editingId.value = null
  form.value = { username: '', password: '', realName: '', teacherNo: '', department: '', title: '', degree: '', email: '', phone: '', gender: null }
  showModal.value = true
}

onMounted(loadData)
</script>

<template>
  <div>
    <n-card>
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-3">
          <n-input v-model:value="searchName" placeholder="搜索教师姓名" clearable style="width: 200px" @keydown.enter="loadData" />
          <n-button type="success" @click="loadData">
            <template #icon><n-icon><search-outline /></n-icon></template>
            搜索
          </n-button>
          <n-button @click="searchName = ''; loadData()">重置</n-button>
        </div>
        <n-button v-if="authStore.hasPermission('teacher:add')" type="success" @click="openAdd">
          <template #icon><n-icon><add-outline /></n-icon></template>
          新增教师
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

    <n-modal v-model:show="showModal" :title="editingId ? '编辑教师' : '新增教师'" preset="card" style="width: 700px">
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
          <n-form-item-gi label="工号" path="teacherNo">
            <n-input v-model:value="form.teacherNo" />
          </n-form-item-gi>
          <n-form-item-gi label="院系" path="department">
            <n-input v-model:value="form.department" />
          </n-form-item-gi>
          <n-form-item-gi label="职称" path="title">
            <n-select v-model:value="form.title" :options="[
              { label: '教授', value: '教授' }, { label: '副教授', value: '副教授' },
              { label: '讲师', value: '讲师' }, { label: '助教', value: '助教' },
            ]" />
          </n-form-item-gi>
          <n-form-item-gi label="学历" path="degree">
            <n-select v-model:value="form.degree" :options="[
              { label: '博士', value: '博士' }, { label: '硕士', value: '硕士' },
              { label: '本科', value: '本科' },
            ]" />
          </n-form-item-gi>
          <n-form-item-gi label="手机号" path="phone">
            <n-input v-model:value="form.phone" />
          </n-form-item-gi>
          <n-form-item-gi label="邮箱" path="email">
            <n-input v-model:value="form.email" />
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
