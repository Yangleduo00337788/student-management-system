<script setup lang="ts">
import { useThemeStore } from '@/store/theme'
import { useAuthStore } from '@/store/auth'
import { darkTheme } from 'naive-ui'
import { computed, watch, onMounted } from 'vue'
import { zhCN, dateZhCN } from 'naive-ui'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const themeStore = useThemeStore()
const authStore = useAuthStore()
const router = useRouter()
const theme = computed(() => (themeStore.darkMode ? darkTheme : null))

watch(() => themeStore.darkMode, (val) => {
  if (val) {
    document.documentElement.classList.add('dark')
  } else {
    document.documentElement.classList.remove('dark')
  }
}, { immediate: true })

onMounted(async () => {
  const token = localStorage.getItem('token')
  if (token) {
    try {
      await request.get('/auth/me')
    } catch {
      authStore.logout()
      router.push('/login')
    }
  }
})
</script>

<template>
  <n-config-provider :theme="theme" :locale="zhCN" :date-locale="dateZhCN">
    <n-message-provider>
      <n-dialog-provider>
        <n-notification-provider>
          <router-view />
        </n-notification-provider>
      </n-dialog-provider>
    </n-message-provider>
  </n-config-provider>
</template>

<style>
html, body, #app {
  height: 100%;
  margin: 0;
  padding: 0;
}

.n-button.n-button--success-type,
.n-button.n-button--primary-type {
  background-color: #18A058 !important;
  color: #FFF !important;
  border-color: #18A058 !important;
}
.n-button.n-button--success-type:hover,
.n-button.n-button--primary-type:hover {
  background-color: #36AD6A !important;
  color: #FFF !important;
  border-color: #36AD6A !important;
}
.n-button.n-button--success-type:active,
.n-button.n-button--primary-type:active {
  background-color: #0C7A43 !important;
  color: #FFF !important;
  border-color: #0C7A43 !important;
}
.n-button.n-button--error-type {
  background-color: #D03050 !important;
  color: #FFF !important;
  border-color: #D03050 !important;
}
.n-button.n-button--error-type:hover {
  background-color: #DE5B6B !important;
  color: #FFF !important;
  border-color: #DE5B6B !important;
}
.n-button.n-button--error-type:active {
  background-color: #AB1F3A !important;
  color: #FFF !important;
  border-color: #AB1F3A !important;
}
</style>
