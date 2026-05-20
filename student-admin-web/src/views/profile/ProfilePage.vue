<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { NCard, NForm, NFormItem, NInput, NButton, NIcon, NSpace, NAvatar, NRadioGroup, NRadio, NUpload, useMessage } from 'naive-ui'
import { PersonOutline, LockClosedOutline, MailOutline, CallOutline } from '@vicons/ionicons5'
import request from '@/utils/request'
import { useAuthStore } from '@/store/auth'
import type { UploadFileInfo } from 'naive-ui'

const message = useMessage()
const authStore = useAuthStore()
const activeTab = ref('profile')

const profile = ref({
  realName: '',
  email: '',
  phone: '',
  gender: 0,
  avatar: '',
})

const password = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const saving = ref(false)
const changingPwd = ref(false)

onMounted(() => {
  if (authStore.userInfo) {
    profile.value.realName = authStore.userInfo.realName || ''
    profile.value.email = authStore.userInfo.email || ''
    profile.value.phone = authStore.userInfo.phone || ''
    profile.value.gender = authStore.userInfo.gender ?? 0
    profile.value.avatar = authStore.userInfo.avatar || ''
  }
})

const saveProfile = async () => {
  saving.value = true
  try {
    await request.put('/auth/profile', profile.value)
    message.success('保存成功')
    await authStore.fetchUserInfo()
  } catch (e: any) { message.error(e.message || '保存失败') } finally { saving.value = false }
}

const changePassword = async () => {
  if (password.value.newPassword !== password.value.confirmPassword) {
    message.error('两次密码输入不一致')
    return
  }
  changingPwd.value = true
  try {
    await request.put('/auth/password', {
      oldPassword: password.value.oldPassword,
      newPassword: password.value.newPassword,
    })
    message.success('密码修改成功')
    password.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch (e: any) { message.error(e.message || '修改失败') } finally { changingPwd.value = false }
}

const handleAvatarUpload = async ({ file }: { file: UploadFileInfo }) => {
  const formData = new FormData()
  formData.append('file', file.file as File)
  try {
    const res: any = await request.post('/file/upload/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
    profile.value.avatar = res.fileUrl
    message.success('头像上传成功')
  } catch (e: any) { message.error(e.message || '上传失败') }
  return null
}
</script>

<template>
  <div class="max-w-2xl mx-auto">
    <n-card title="个人中心">
      <div class="flex gap-4 mb-6">
        <n-button :type="activeTab === 'profile' ? 'success' : 'default'" @click="activeTab = 'profile'">
          <template #icon><n-icon><person-outline /></n-icon></template>
          个人资料
        </n-button>
        <n-button :type="activeTab === 'password' ? 'success' : 'default'" @click="activeTab = 'password'">
          <template #icon><n-icon><lock-closed-outline /></n-icon></template>
          修改密码
        </n-button>
      </div>

      <div v-if="activeTab === 'profile'">
        <div class="flex flex-col items-center mb-6">
          <n-avatar
            :src="profile.avatar"
            round
            :size="80"
            :fallback-src="`https://api.dicebear.com/7.x/avataaars/svg?seed=${authStore.userInfo?.username}`"
          />
          <div class="mt-2">
            <n-upload
              :multiple="false"
              accept="image/*"
              :custom-request="handleAvatarUpload"
              :show-file-list="false"
            >
              <n-button size="tiny" type="success">更换头像</n-button>
            </n-upload>
          </div>
        </div>

        <n-form label-placement="left" label-width="80">
          <n-form-item label="用户名">
            <n-input :value="authStore.userInfo?.username" disabled />
          </n-form-item>
          <n-form-item label="真实姓名">
            <n-input v-model:value="profile.realName" />
          </n-form-item>
          <n-form-item label="邮箱">
            <n-input v-model:value="profile.email" />
          </n-form-item>
          <n-form-item label="手机号">
            <n-input v-model:value="profile.phone" />
          </n-form-item>
          <n-form-item label="性别">
            <n-radio-group v-model:value="profile.gender">
              <n-radio :value="0">未知</n-radio>
              <n-radio :value="1">男</n-radio>
              <n-radio :value="2">女</n-radio>
            </n-radio-group>
          </n-form-item>
          <n-form-item>
            <n-button type="success" :loading="saving" @click="saveProfile">保存</n-button>
          </n-form-item>
        </n-form>
      </div>

      <div v-if="activeTab === 'password'">
        <n-form label-placement="left" label-width="100">
          <n-form-item label="原密码">
            <n-input v-model:value="password.oldPassword" type="password" show-password-on="click" />
          </n-form-item>
          <n-form-item label="新密码">
            <n-input v-model:value="password.newPassword" type="password" show-password-on="click" />
          </n-form-item>
          <n-form-item label="确认新密码">
            <n-input v-model:value="password.confirmPassword" type="password" show-password-on="click" />
          </n-form-item>
          <n-form-item>
            <n-button type="success" :loading="changingPwd" @click="changePassword">修改密码</n-button>
          </n-form-item>
        </n-form>
      </div>
    </n-card>
  </div>
</template>
