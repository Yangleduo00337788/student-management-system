<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { useMessage } from 'naive-ui'
import type { FormInst, FormRules } from 'naive-ui'
import { NIcon } from 'naive-ui'
import { SchoolSharp, SparklesOutline, AnalyticsOutline, ChatbubblesOutline, AlertCircleOutline, DocumentTextOutline, PersonOutline, LockClosedOutline } from '@vicons/ionicons5'

const router = useRouter()
const authStore = useAuthStore()
const message = useMessage()
const loading = ref(false)
const formRef = ref<FormInst | null>(null)

const form = reactive({
  username: 'admin',
  password: 'admin123',
  remember: true,
})

const rules: FormRules = {
  username: { required: true, message: '请输入用户名', trigger: 'blur' },
  password: { required: true, message: '请输入密码', trigger: 'blur' },
}

const handleLogin = () => {
  formRef.value?.validate(async (errors) => {
    if (errors) return
    loading.value = true
    try {
      await authStore.doLogin({
        username: form.username,
        password: form.password,
      })
      message.success('登录成功')
      router.push('/dashboard')
    } catch (e: any) {
      message.error(e.message || '登录失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<template>
  <div class="h-screen flex login-bg">
    <div class="hidden lg:flex flex-1 items-center justify-center">
      <div class="text-white text-center px-12">
        <n-icon size="64" color="#fff" class="mb-6"><sparkles-outline /></n-icon>
        <h2 class="text-4xl font-bold mb-4">AI 驱动 · 智慧教育</h2>
        <p class="text-xl text-blue-200">基于 LangChain4j + DeepSeek 的智能管理平台</p>
        <div class="mt-12 grid grid-cols-2 gap-6 text-left">
          <div class="bg-white/10 rounded-xl p-4 backdrop-blur">
            <n-icon size="28" color="#60A5FA" class="mb-1"><analytics-outline /></n-icon>
            <div class="font-semibold">智能分析</div>
            <div class="text-sm text-blue-200">AI 成绩预测与学习分析</div>
          </div>
          <div class="bg-white/10 rounded-xl p-4 backdrop-blur">
            <n-icon size="28" color="#60A5FA" class="mb-1"><chatbubbles-outline /></n-icon>
            <div class="font-semibold">智能问答</div>
            <div class="text-sm text-blue-200">校园知识 AI 助手</div>
          </div>
          <div class="bg-white/10 rounded-xl p-4 backdrop-blur">
            <n-icon size="28" color="#F87171" class="mb-1"><alert-circle-outline /></n-icon>
            <div class="font-semibold">风险预警</div>
            <div class="text-sm text-blue-200">智能挂科风险检测</div>
          </div>
          <div class="bg-white/10 rounded-xl p-4 backdrop-blur">
            <n-icon size="28" color="#34D399" class="mb-1"><document-text-outline /></n-icon>
            <div class="font-semibold">自动评语</div>
            <div class="text-sm text-blue-200">AI 生成班主任评语</div>
          </div>
        </div>
      </div>
    </div>
    <div class="flex-1 flex items-center justify-center">
      <div class="max-w-md w-full px-8">
        <div class="text-center mb-8">
          <n-icon size="56" color="#fff" class="mb-4"><school-sharp /></n-icon>
          <h1 class="text-3xl font-bold mb-2 text-white">AI 智慧学生管理系统</h1>
          <p class="text-blue-200">企业级 AI 驱动的智慧教育管理平台</p>
        </div>

        <n-card :bordered="false" class="shadow-xl rounded-2xl">
          <n-form ref="formRef" :model="form" :rules="rules" label-placement="top" label-width="auto">
            <n-form-item label="用户名" path="username">
              <n-input v-model:value="form.username" placeholder="请输入用户名" size="large">
                <template #prefix>
                  <n-icon><person-outline /></n-icon>
                </template>
              </n-input>
            </n-form-item>
            <n-form-item label="密码" path="password">
              <n-input v-model:value="form.password" type="password" show-password-on="click" placeholder="请输入密码" size="large">
                <template #prefix>
                  <n-icon><lock-closed-outline /></n-icon>
                </template>
              </n-input>
            </n-form-item>
            <n-form-item>
              <n-button type="success" block size="large" :loading="loading" @click="handleLogin" class="rounded-xl">
                登 录
              </n-button>
            </n-form-item>
          </n-form>
          <div class="text-center text-sm text-gray-400">
            默认账号: admin / admin123
          </div>
        </n-card>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-bg {
  background: linear-gradient(135deg, #1e40af 0%, #7c3aed 100%);
}
</style>
