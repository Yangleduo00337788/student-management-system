<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { useThemeStore } from '@/store/theme'
import { useMessage } from 'naive-ui'
import type { FormInst, FormRules } from 'naive-ui'
import { NIcon } from 'naive-ui'
import { SchoolSharp, SparklesOutline, AnalyticsOutline, ChatbubblesOutline, AlertCircleOutline, DocumentTextOutline, PersonOutline, LockClosedOutline } from '@vicons/ionicons5'

const router = useRouter()
const authStore = useAuthStore()
const themeStore = useThemeStore()
const message = useMessage()
const loading = ref(false)
const formRef = ref<FormInst | null>(null)
const spotlightX = ref(50)
const spotlightY = ref(50)
const cardRef = ref<HTMLElement | null>(null)
const cardRotateX = ref(0)
const cardRotateY = ref(0)

const form = reactive({
  username: 'admin',
  password: 'admin123',
  remember: true,
})

const rules: FormRules = {
  username: { required: true, message: '请输入用户名', trigger: ['input', 'blur'] },
  password: [
    { required: true, message: '请输入密码', trigger: ['input', 'blur'] },
    { min: 6, max: 30, message: '密码长度 6-30 位', trigger: ['input', 'blur'] },
  ],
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

const onMouseMove = (e: MouseEvent) => {
  const x = (e.clientX / window.innerWidth) * 100
  const y = (e.clientY / window.innerHeight) * 100
  spotlightX.value = x
  spotlightY.value = y
  if (cardRef.value) {
    const rect = cardRef.value.getBoundingClientRect()
    const cx = rect.left + rect.width / 2
    const cy = rect.top + rect.height / 2
    const dx = (e.clientX - cx) / rect.width
    const dy = (e.clientY - cy) / rect.height
    cardRotateY.value = dx * 8
    cardRotateX.value = -dy * 8
  }
}

const onMouseLeave = () => {
  cardRotateX.value = 0
  cardRotateY.value = 0
}

onMounted(() => window.addEventListener('mousemove', onMouseMove))
onUnmounted(() => window.removeEventListener('mousemove', onMouseMove))
</script>

<template>
  <div class="h-screen flex login-bg" :style="{
    '--spotlight-x': spotlightX + '%',
    '--spotlight-y': spotlightY + '%',
  }">
    <div class="spotlight" />
    <div class="particles">
      <div v-for="i in 30" :key="i" class="particle" :style="{
        left: Math.random() * 100 + '%',
        top: Math.random() * 100 + '%',
        animationDelay: Math.random() * 8 + 's',
        animationDuration: 6 + Math.random() * 8 + 's',
        width: 2 + Math.random() * 4 + 'px',
        height: 2 + Math.random() * 4 + 'px',
      }" />
    </div>

    <div class="hidden lg:flex flex-1 items-center justify-center fade-in">
      <div class="text-white text-center px-12 perspective-3d">
        <div class="icon-float">
          <n-icon size="64" color="#fff" class="mb-6"><sparkles-outline /></n-icon>
        </div>
        <h2 class="text-4xl font-bold mb-4 title-glow">AI 驱动 · 智慧教育</h2>
        <p class="text-xl text-blue-200">基于 LangChain4j + DeepSeek 的智能管理平台</p>
        <div class="mt-12 grid grid-cols-2 gap-6 text-left">
          <div class="feature-card" style="animation-delay: 0.1s">
            <n-icon size="28" color="#60A5FA" class="mb-1"><analytics-outline /></n-icon>
            <div class="font-semibold">智能分析</div>
            <div class="text-sm text-blue-200">AI 成绩预测与学习分析</div>
          </div>
          <div class="feature-card" style="animation-delay: 0.2s">
            <n-icon size="28" color="#60A5FA" class="mb-1"><chatbubbles-outline /></n-icon>
            <div class="font-semibold">智能问答</div>
            <div class="text-sm text-blue-200">校园知识 AI 助手</div>
          </div>
          <div class="feature-card" style="animation-delay: 0.3s">
            <n-icon size="28" color="#F87171" class="mb-1"><alert-circle-outline /></n-icon>
            <div class="font-semibold">风险预警</div>
            <div class="text-sm text-blue-200">智能挂科风险检测</div>
          </div>
          <div class="feature-card" style="animation-delay: 0.4s">
            <n-icon size="28" color="#34D399" class="mb-1"><document-text-outline /></n-icon>
            <div class="font-semibold">自动评语</div>
            <div class="text-sm text-blue-200">AI 生成班主任评语</div>
          </div>
        </div>
      </div>
    </div>

    <div class="flex-1 flex items-center justify-center fade-in">
      <div class="max-w-md w-full px-8" ref="cardRef" :style="{
        transform: `perspective(800px) rotateX(${cardRotateX}deg) rotateY(${cardRotateY}deg)`,
        transition: 'transform 0.1s ease-out',
      }">
        <div class="text-center mb-8">
          <div class="icon-float">
            <n-icon size="56" color="#fff" class="mb-4"><school-sharp /></n-icon>
          </div>
          <h1 class="text-3xl font-bold mb-2 text-white title-glow">AI 智慧学生管理系统</h1>
          <p class="text-blue-200">企业级 AI 驱动的智慧教育管理平台</p>
        </div>

        <n-card :bordered="false" class="shadow-xl rounded-2xl" :style="{
          transformStyle: 'preserve-3d',
          background: themeStore.darkMode ? 'rgba(30,30,50,0.95)' : 'rgba(255,255,255,0.95)',
          backdropFilter: 'blur(12px)',
        }">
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
            
          </div>
        </n-card>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-bg {
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #0f172a 0%, #1e3a5f 30%, #1e40af 60%, #7c3aed 100%);
  background-size: 400% 400%;
  animation: gradientShift 15s ease infinite;
}

@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

.spotlight {
  position: absolute;
  width: 600px;
  height: 600px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(96, 165, 250, 0.15) 0%, transparent 70%);
  pointer-events: none;
  transform: translate(-50%, -50%);
  left: var(--spotlight-x);
  top: var(--spotlight-y);
  transition: left 0.15s ease-out, top 0.15s ease-out;
  z-index: 1;
}

.particles {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 1;
}

.particle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  animation: float linear infinite;
}

@keyframes float {
  0% { transform: translateY(0) scale(1); opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { transform: translateY(-100vh) scale(0); opacity: 0; }
}

.fade-in {
  animation: fadeInUp 0.8s ease-out both;
  position: relative;
  z-index: 2;
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

.perspective-3d {
  perspective: 1000px;
}

.icon-float {
  animation: iconFloat 3s ease-in-out infinite;
}

@keyframes iconFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

.title-glow {
  text-shadow: 0 0 30px rgba(96, 165, 250, 0.5);
  animation: glow 3s ease-in-out infinite alternate;
}

@keyframes glow {
  from { text-shadow: 0 0 20px rgba(96, 165, 250, 0.3); }
  to { text-shadow: 0 0 40px rgba(96, 165, 250, 0.7), 0 0 60px rgba(96, 165, 250, 0.3); }
}

.feature-card {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  padding: 16px;
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
  animation: fadeInUp 0.6s ease-out both;
}

.feature-card:hover {
  background: rgba(255, 255, 255, 0.15);
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.2);
  border-color: rgba(96, 165, 250, 0.4);
}

:deep(.n-card__content) {
  padding: 24px !important;
}
</style>
