<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { NCard, NDataTable, NButton, NIcon, NSpace, NTag, NModal, NP, useMessage, NEmpty } from 'naive-ui'
import { RefreshOutline, CheckmarkOutline, TrashOutline, NotificationsOutline } from '@vicons/ionicons5'
import type { DataTableColumns } from 'naive-ui'
import request from '@/utils/request'

interface MessageVO { id: number; title: string; content: string; messageType: string; isRead: number; createTime: string }
const message = useMessage()
const data = ref<MessageVO[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const detailModal = ref(false)
const currentMsg = ref<MessageVO | null>(null)

const columns: DataTableColumns<MessageVO> = [
  { title: '标题', key: 'title', ellipsis: true },
  { title: '内容', key: 'content', ellipsis: true },
  {
    title: '类型', key: 'messageType', width: 80,
    render: (row) => h(NTag, { size: 'small', type: row.messageType === 'system' ? 'info' : row.messageType === 'warning' ? 'warning' : 'primary' }, () => row.messageType),
  },
  {
    title: '状态', key: 'isRead', width: 70,
    render: (row) => h(NTag, { type: row.isRead ? 'success' : 'error', size: 'small' }, () => row.isRead ? '已读' : '未读'),
  },
  { title: '时间', key: 'createTime', width: 160 },
  {
    title: '操作', key: 'actions', width: 160,
    render: (row) => h(NSpace, {}, () => [
      h(NButton, { size: 'tiny', type: 'primary', onClick: () => viewDetail(row) }, { default: () => '查看' }),
      !row.isRead ? h(NButton, { size: 'tiny', type: 'success', onClick: () => markAsRead(row.id) }, { default: () => '标为已读', icon: () => h(CheckmarkOutline) }) : null,
      h(NButton, { size: 'tiny', type: 'error', onClick: () => remove(row.id) }, { default: () => '删除', icon: () => h(TrashOutline) }),
    ]),
  },
]

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/message/page', { params: { page: page.value, pageSize: pageSize.value } })
    data.value = res.records || []
    total.value = res.total || 0
  } catch (e: any) { message.error(e.message || '请求失败，请检查后端服务是否已启动') } finally { loading.value = false }
}

const viewDetail = (row: MessageVO) => {
  currentMsg.value = row
  detailModal.value = true
}

const markAsRead = async (id: number) => {
  try {
    await request.put(`/message/${id}/read`)
    message.success('已标记为已读')
    loadData()
  } catch (e: any) { message.error(e.message) }
}

const remove = async (id: number) => {
  try {
    await request.delete(`/message/${id}`)
    message.success('删除成功')
    loadData()
  } catch (e: any) { message.error(e.message) }
}

const markAllRead = async () => {
  try {
    await request.put('/message/read-all')
    message.success('全部标为已读')
    loadData()
  } catch (e: any) { message.error(e.message) }
}

onMounted(loadData)
</script>

<template>
  <div>
    <n-card>
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-2">
          <n-icon size="22" color="#2080F0"><notifications-outline /></n-icon>
          <h3 class="text-lg font-semibold">消息通知</h3>
        </div>
        <n-space>
          <n-button @click="markAllRead">
            <template #icon><n-icon><checkmark-outline /></n-icon></template>
            全部已读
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
        :pagination="{ page: page, pageSize: pageSize, itemCount: total, onChange: (p: number) => { page = p; loadData() } }"
        :bordered="false"
        :single-line="false"
      />
    </n-card>

    <n-modal v-model:show="detailModal" title="消息详情" preset="card" style="width: 500px">
      <div v-if="currentMsg">
        <div class="mb-4">
          <span class="text-sm text-gray-500">标题</span>
          <p class="font-semibold text-base">{{ currentMsg.title }}</p>
        </div>
        <div class="mb-4">
          <span class="text-sm text-gray-500">内容</span>
          <p class="mt-1 text-gray-700 dark:text-gray-300">{{ currentMsg.content }}</p>
        </div>
        <div class="flex gap-4">
          <div>
            <span class="text-sm text-gray-500">类型</span>
            <p><n-tag size="small" :type="currentMsg.messageType === 'system' ? 'info' : 'warning'">{{ currentMsg.messageType }}</n-tag></p>
          </div>
          <div>
            <span class="text-sm text-gray-500">时间</span>
            <p class="text-sm">{{ currentMsg.createTime }}</p>
          </div>
        </div>
      </div>
      <template #footer>
        <n-button @click="detailModal = false">关闭</n-button>
      </template>
    </n-modal>
  </div>
</template>
