<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { NCard, NForm, NFormItem, NInput, NInputNumber, NButton, NSwitch, NDivider, NIcon, useMessage, NSpin } from 'naive-ui'
import { SettingsOutline, SparklesOutline, ShieldCheckmarkOutline, ToggleOutline } from '@vicons/ionicons5'
import request from '@/utils/request'

const message = useMessage()
const loading = ref(false)
const config = ref({
  siteName: 'AI 智慧学生管理系统',
  logo: '',
  aiProvider: 'DeepSeek',
  aiModel: 'deepseek-chat',
  aiApiKey: '',
  aiApiUrl: 'https://api.deepseek.com/v1',
  enableRegistration: true,
  enableAiChat: true,
  enableRiskWarning: true,
  sessionTimeout: 1800,
  maxUploadSize: 100,
})

const loadConfig = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/auth/config')
    if (res) Object.assign(config.value, res)
  } catch (_) {
  } finally {
    loading.value = false
  }
}

const save = async () => {
  try {
    await request.put('/auth/config', config.value)
    message.success('保存成功')
    await loadConfig()
  } catch (e: any) {
    message.error(e.message || '保存失败，请检查后端服务是否已启动')
  }
}

onMounted(loadConfig)
</script>

<template>
  <n-card class="max-w-3xl">
    <template #header>
      <div class="flex items-center gap-2">
        <n-icon size="24" color="#2080F0"><settings-outline /></n-icon>
        <span class="text-lg font-semibold">系统设置</span>
      </div>
    </template>
    <n-form label-placement="left" label-width="150">
      <div class="flex items-center gap-2 mb-4">
        <n-icon size="20" color="#2080F0"><settings-outline /></n-icon>
        <h3 class="text-lg font-semibold">基本设置</h3>
      </div>
      <n-form-item label="站点名称">
        <n-input v-model:value="config.siteName" />
      </n-form-item>
      <n-form-item label="站点Logo">
        <n-input v-model:value="config.logo" placeholder="Logo URL" />
      </n-form-item>

      <n-divider />

      <div class="flex items-center gap-2 mb-4">
        <n-icon size="20" color="#7C3AED"><sparkles-outline /></n-icon>
        <h3 class="text-lg font-semibold">AI 设置</h3>
      </div>
      <n-form-item label="AI 提供商">
        <n-input v-model:value="config.aiProvider" disabled />
      </n-form-item>
      <n-form-item label="AI 模型">
        <n-input v-model:value="config.aiModel" />
      </n-form-item>
      <n-form-item label="API Key">
        <n-input v-model:value="config.aiApiKey" type="password" show-password-on="click" placeholder="sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx" />
      </n-form-item>
      <n-form-item label="API 地址">
        <n-input v-model:value="config.aiApiUrl" placeholder="https://api.deepseek.com/v1" />
      </n-form-item>

      <n-divider />

      <div class="flex items-center gap-2 mb-4">
        <n-icon size="20" color="#18A058"><toggle-outline /></n-icon>
        <h3 class="text-lg font-semibold">功能开关</h3>
      </div>
      <n-form-item label="开放注册">
        <n-switch v-model:value="config.enableRegistration" />
      </n-form-item>
      <n-form-item label="AI 智能问答">
        <n-switch v-model:value="config.enableAiChat" />
      </n-form-item>
      <n-form-item label="AI 风险预警">
        <n-switch v-model:value="config.enableRiskWarning" />
      </n-form-item>

      <n-divider />

      <div class="flex items-center gap-2 mb-4">
        <n-icon size="20" color="#D03050"><shield-checkmark-outline /></n-icon>
        <h3 class="text-lg font-semibold">安全设置</h3>
      </div>
      <n-form-item label="Session 超时(秒)">
        <n-input-number v-model:value="config.sessionTimeout" :min="60" :max="86400" />
      </n-form-item>
      <n-form-item label="最大上传(MB)">
        <n-input-number v-model:value="config.maxUploadSize" :min="1" :max="1024" />
      </n-form-item>

      <n-button type="success" @click="save" class="mt-4">保存配置</n-button>
    </n-form>
  </n-card>
</template>
