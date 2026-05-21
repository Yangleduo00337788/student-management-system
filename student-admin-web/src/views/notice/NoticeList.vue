<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import {
  NCard, NDataTable, NButton, NIcon, NSpace, NInput, NSelect, NTag,
  NModal, NForm, NFormItem, NFormItemGi, NGrid, NInputNumber,
  useMessage, useDialog, NPopconfirm,
} from 'naive-ui'
import { AddOutline, PencilOutline, TrashOutline, RefreshOutline, ListOutline } from '@vicons/ionicons5'
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'
import request from '@/utils/request'

const message = useMessage()
const dialog = useDialog()
const data = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const showModal = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInst | null>(null)
const searchTitle = ref('')

const form = ref({
  title: '',
  content: '',
  type: 'notice',
  priority: 0,
  status: 0,
  targetType: 'all',
  publisherId: null as number | null,
})

const rules: FormRules = {
  title: { required: true, message: '请输入公告标题', trigger: ['input', 'blur'] },
  content: { required: true, message: '请输入公告内容', trigger: ['input', 'blur'] },
}

const priorityMap: Record<number, string> = { 0: '普通', 1: '重要', 2: '紧急' }

const columns: DataTableColumns<any> = [
  { title: '标题', key: 'title', ellipsis: true },
  { title: '类型', key: 'type', width: 80,
    render: (row) => h(NTag, { size: 'small', type: row.type === 'emergency' ? 'error' : 'primary' },
      { default: () => row.type === 'emergency' ? '紧急' : '公告' }) },
  { title: '优先级', key: 'priority', width: 70,
    render: (row) => h(NTag, { size: 'small', type: row.priority === 2 ? 'error' : row.priority === 1 ? 'warning' : 'default' },
      { default: () => priorityMap[row.priority] || '普通' }) },
  { title: '状态', key: 'status', width: 70,
    render: (row) => {
      const map: Record<number, { label: string; type: string }> = { 0: { label: '草稿', type: 'default' }, 1: { label: '已发布', type: 'success' }, 2: { label: '已撤销', type: 'warning' } }
      const m = map[row.status] || { label: '未知', type: 'default' }
      return h(NTag, { size: 'small', type: m.type as any }, { default: () => m.label })
    } },
  { title: '发布人', key: 'publisherName', width: 100 },
  { title: '发布时间', key: 'publishTime', width: 160 },
  {
    title: '操作', key: 'actions', width: 140,
    render: (row) => h(NSpace, null, {
      default: () => [
        h(NButton, { size: 'tiny', type: 'primary', onClick: () => openEdit(row) },
          { default: () => '编辑', icon: () => h(PencilOutline) }),
        h(NPopconfirm, { onPositiveClick: () => doDelete(row.id) },
          { default: () => '确认删除该公告？', trigger: () => h(NButton, { size: 'tiny', type: 'error' }, { default: () => '删除', icon: () => h(TrashOutline) }) }),
      ],
    }),
  },
]

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/user/notice/page', { params: { page: page.value, pageSize: pageSize.value, title: searchTitle.value } })
    data.value = res.records || []
    total.value = res.total || 0
  } catch (e: any) { message.error(e.message) } finally { loading.value = false }
}

const openAdd = () => {
  editingId.value = null
  form.value = { title: '', content: '', type: 'notice', priority: 0, status: 0, targetType: 'all', publisherId: null }
  showModal.value = true
}

const openEdit = (row: any) => {
  editingId.value = row.id
  form.value = {
    title: row.title,
    content: row.content,
    type: row.type || 'notice',
    priority: row.priority ?? 0,
    status: row.status ?? 0,
    targetType: row.targetType || 'all',
    publisherId: row.publisherId,
  }
  showModal.value = true
}

const handleSave = async () => {
  try {
    await formRef.value?.validate()
  } catch { return }
  try {
    if (editingId.value) {
      await request.put(`/user/notice/${editingId.value}`, form.value)
    } else {
      await request.post('/user/notice', form.value)
    }
    message.success(editingId.value ? '编辑成功' : '新增成功')
    showModal.value = false
    await loadData()
  } catch (e: any) { message.error(e.message) }
}

const doDelete = async (id: number) => {
  try {
    await request.delete(`/user/notice/${id}`)
    message.success('删除成功')
    await loadData()
  } catch (e: any) { message.error(e.message) }
}

onMounted(loadData)
</script>

<template>
  <div>
    <n-card>
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-2">
          <n-icon size="22" color="#2080F0"><list-outline /></n-icon>
          <h3 class="text-lg font-semibold">公告管理</h3>
        </div>
        <n-space>
          <n-button type="success" @click="openAdd">
            <template #icon><n-icon><add-outline /></n-icon></template>
            发布公告
          </n-button>
          <n-button @click="loadData">
            <template #icon><n-icon><refresh-outline /></n-icon></template>
            刷新
          </n-button>
        </n-space>
      </div>
      <div class="flex items-center gap-3 mb-4">
        <n-input v-model:value="searchTitle" placeholder="搜索标题" clearable style="width: 240px" @keyup.enter="loadData" />
        <n-button type="primary" @click="loadData">搜索</n-button>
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

    <n-modal v-model:show="showModal" :title="editingId ? '编辑公告' : '发布公告'" preset="card" style="width: 700px">
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="top">
        <n-grid :cols="2" :x-gap="16">
          <n-form-item-gi path="title" label="公告标题" span="2">
            <n-input v-model:value="form.title" placeholder="请输入公告标题" />
          </n-form-item-gi>
          <n-form-item-gi path="content" label="公告内容" span="2">
            <n-input v-model:value="form.content" type="textarea" :rows="4" placeholder="请输入公告内容" />
          </n-form-item-gi>
          <n-form-item-gi path="type" label="类型">
            <n-select v-model:value="form.type" :options="[{ label: '普通公告', value: 'notice' }, { label: '紧急通知', value: 'emergency' }]" />
          </n-form-item-gi>
          <n-form-item-gi path="priority" label="优先级">
            <n-select v-model:value="form.priority" :options="[{ label: '普通', value: 0 }, { label: '重要', value: 1 }, { label: '紧急', value: 2 }]" />
          </n-form-item-gi>
          <n-form-item-gi path="targetType" label="推送范围">
            <n-select v-model:value="form.targetType" :options="[{ label: '全部用户', value: 'all' }, { label: '学生', value: 'student' }, { label: '教师', value: 'teacher' }]" />
          </n-form-item-gi>
          <n-form-item-gi path="status" label="状态">
            <n-select v-model:value="form.status" :options="[{ label: '草稿', value: 0 }, { label: '发布', value: 1 }]" />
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
  </div>
</template>