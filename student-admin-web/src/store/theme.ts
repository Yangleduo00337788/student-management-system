import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

export const useThemeStore = defineStore('theme', () => {
  const darkMode = ref(false)
  const collapsed = ref(false)

  const toggleDark = () => {
    darkMode.value = !darkMode.value
  }

  const toggleCollapsed = () => {
    collapsed.value = !collapsed.value
  }

  return { darkMode, collapsed, toggleDark, toggleCollapsed }
}, {
  persist: true,
})
