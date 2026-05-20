<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { aiChat, getChatHistory } from '@/api/ai'
import { NCard, NInput, NButton, NSpin, NSpace, NScrollbar, NTag, NAvatar, NIcon } from 'naive-ui'
import { SendOutline, SparklesOutline } from '@vicons/ionicons5'
import { useAuthStore } from '@/store/auth'

const authStore = useAuthStore()
const messages = ref<{ role: string; content: string; time: string }[]>([])
const input = ref('')
const loading = ref(false)
const sessionId = ref('')

const suggestions = [
  '帮我分析这学期的成绩趋势',
  '生成一份学期评语',
  '有哪些学习建议',
  '预测我的期末考试成绩',
]

onMounted(() => {
  addMessage('assistant', '你好！我是 Student AI 助手，可以帮你完成学习分析、成绩预测、评语生成等任务。有什么我可以帮助你的吗？')
})

const addMessage = (role: string, content: string) => {
  messages.value.push({ role, content, time: new Date().toLocaleTimeString() })
}

const sendMessage = async () => {
  if (!input.value.trim() || loading.value) return

  const text = input.value
  input.value = ''
  addMessage('user', text)
  loading.value = true

  try {
    const res = await aiChat(text, sessionId.value)
    sessionId.value = res.sessionId
    addMessage('assistant', res.message)
  } catch (e: any) {
    addMessage('assistant', '抱歉，暂时无法回答，请稍后重试。' + (e.message || ''))
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const useSuggestion = (text: string) => {
  input.value = text
  sendMessage()
}

const scrollToBottom = async () => {
  await nextTick()
  const el = document.querySelector('.chat-messages')
  if (el) el.scrollTop = el.scrollHeight
}
</script>

<template>
  <div class="flex h-[calc(100vh-200px)]">
    <div class="flex-1 flex flex-col">
      <n-card class="flex-1 flex flex-col" :bordered="true">
        <template #header>
          <div class="flex items-center gap-2">
            <n-avatar round size="small" color="#2080F0">
              <n-icon><sparkles-outline /></n-icon>
            </n-avatar>
            <div>
              <div class="font-semibold">Student AI 助手</div>
              <div class="text-xs text-gray-400">在线 · 智能问答</div>
            </div>
          </div>
        </template>

        <div class="chat-messages flex-1 overflow-y-auto mb-4 space-y-4" style="min-height: 400px; max-height: 500px;">
          <div v-for="(msg, i) in messages" :key="i" :class="['flex', msg.role === 'user' ? 'justify-end' : 'justify-start']">
            <div :class="['max-w-[80%] rounded-2xl px-4 py-3', msg.role === 'user' ? 'bg-blue-500 text-white' : 'bg-gray-100 dark:bg-gray-800']">
              <div class="text-sm">{{ msg.content }}</div>
              <div :class="['text-xs mt-1', msg.role === 'user' ? 'text-blue-200' : 'text-gray-400']">{{ msg.time }}</div>
            </div>
          </div>
          <div v-if="loading" class="flex justify-start">
            <div class="bg-gray-100 dark:bg-gray-800 rounded-2xl px-4 py-3">
              <n-spin size="small" />
            </div>
          </div>
        </div>

        <div class="flex flex-wrap gap-2 mb-3">
          <n-tag v-for="sug in suggestions" :key="sug" @click="useSuggestion(sug)" size="small" style="cursor: pointer" :bordered="false" round>
            {{ sug }}
          </n-tag>
        </div>

        <div class="flex gap-2">
          <n-input v-model:value="input" type="textarea" :autosize="{ minRows: 1, maxRows: 4 }" placeholder="输入你的问题..." @keydown.enter.prevent="sendMessage" />
          <n-button type="primary" :loading="loading" @click="sendMessage" circle>
            <template #icon><n-icon><send-outline /></n-icon></template>
          </n-button>
        </div>
      </n-card>
    </div>
  </div>
</template>

<style scoped>
.chat-messages::-webkit-scrollbar {
  width: 6px;
}
.chat-messages::-webkit-scrollbar-thumb {
  background-color: rgba(0,0,0,0.2);
  border-radius: 3px;
}
</style>
