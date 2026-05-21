<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { NCard, NDataTable, NButton, NIcon, NSpace, NTag, NUpload, NModal, NInput, useMessage, NPopconfirm, NProgress } from 'naive-ui'
import { FolderOpenOutline, CloudUploadOutline, TrashOutline, DownloadOutline, RefreshOutline } from '@vicons/ionicons5'
import type { DataTableColumns, UploadFileInfo } from 'naive-ui'
import request from '@/utils/request'

interface FileVO { id: number; fileName: string; fileSize: number; fileType: string; uploadBy: string; createTime: string; url: string }

const message = useMessage()
const data = ref<FileVO[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const uploadModal = ref(false)
const uploadFileList = ref<UploadFileInfo[]>([])
const uploadPercent = ref(0)

const formatSize = (size: number) => {
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
  return (size / (1024 * 1024)).toFixed(1) + ' MB'
}

const columns: DataTableColumns<FileVO> = [
  { title: '文件名', key: 'fileName', ellipsis: true },
  { title: '大小', key: 'fileSize', width: 100, render: (row) => formatSize(row.fileSize) },
  { title: '类型', key: 'fileType', width: 80, render: (row) => h(NTag, { size: 'small' }, () => row.fileType) },
  { title: '上传者', key: 'uploadBy', width: 100 },
  { title: '上传时间', key: 'createTime', width: 160 },
  {
    title: '操作', key: 'actions', width: 160,
    render: (row) => h(NSpace, {}, () => [
      h(NButton, { size: 'tiny', type: 'primary', tag: 'a', href: row.url, target: '_blank' },
        { default: () => '下载', icon: () => h(DownloadOutline) }),
      h(NPopconfirm, { onPositiveClick: () => remove(row.id) },
        { default: () => '确认删除?', trigger: () => h(NButton, { size: 'tiny', type: 'error', onClick: () => {} },
          { default: () => '删除', icon: () => h(TrashOutline) }) }),
    ]),
  },
]

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/file/page', { params: { page: page.value, pageSize: pageSize.value } })
    data.value = res.records || []
    total.value = res.total || 0
  } catch (e: any) { message.error(e.message || '请求失败，请检查后端服务是否已启动') } finally { loading.value = false }
}

const remove = async (id: number) => {
  try { await request.delete(`/file/${id}`); message.success('删除成功'); loadData() }
  catch (e: any) { message.error(e.message) }
}

const handleUpload = async ({ file }: { file: UploadFileInfo }) => {
  const formData = new FormData()
  formData.append('file', file.file as File)
  try {
    await request.post('/file/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      onUploadProgress: (e) => { uploadPercent.value = Math.round((e.loaded / (e.total || 1)) * 100) },
    })
    message.success('上传成功')
    uploadModal.value = false
    loadData()
  } catch (e: any) { message.error(e.message || '上传失败') }
  return null
}

onMounted(loadData)
</script>

<template>
  <div>
    <n-card>
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-2">
          <n-icon size="22" color="#2080F0"><folder-open-outline /></n-icon>
          <h3 class="text-lg font-semibold">文件管理</h3>
        </div>
        <n-space>
          <n-button @click="uploadModal = true">
            <template #icon><n-icon><cloud-upload-outline /></n-icon></template>
            上传文件
          </n-button>
          <n-button type="success" @click="loadData">
            <template #icon><n-icon><refresh-outline /></n-icon></template>
            刷新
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

    <n-modal v-model:show="uploadModal" title="上传文件" preset="card" style="width: 500px">
      <n-upload
        :multiple="false"
        :default-file-list="uploadFileList"
        :custom-request="handleUpload"
        accept="*"
        class="w-full"
      >
        <n-button type="primary">
          <template #icon><n-icon><cloud-upload-outline /></n-icon></template>
          选择文件并上传
        </n-button>
      </n-upload>
      <div v-if="uploadPercent > 0 && uploadPercent < 100" class="mt-4">
        <n-progress type="line" :percentage="uploadPercent" :height="8" :border-radius="4" />
      </div>
      <template #footer>
        <n-button @click="uploadModal = false">关闭</n-button>
      </template>
    </n-modal>
  </div>
</template>
