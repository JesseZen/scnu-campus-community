<template>
  <div class="profile-edit-form">
    <div class="avatar-row">
      <img :src="form.avatar || fallbackAvatar" alt="avatar" class="avatar-preview" />
      <label class="avatar-upload-btn" :class="{ disabled: avatarUploading || saving }">
        <input type="file" accept="image/*" :disabled="avatarUploading || saving" @change="handleAvatarUpload" />
        <span>{{ avatarUploading ? '上传中...' : '更换头像' }}</span>
      </label>
    </div>

    <el-form label-position="top">
      <el-form-item label="姓名">
        <el-input v-model="form.name" maxlength="64" placeholder="请输入姓名" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="form.phone" maxlength="11" placeholder="请输入手机号" />
      </el-form-item>
    </el-form>

    <div class="actions">
      <button class="secondary-btn" :disabled="saving" @click="$emit('cancel')">取消</button>
      <button class="primary-btn" :disabled="saving" @click="handleSave">
        {{ saving ? '保存中...' : '保存资料' }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import { uploadImage } from '@/api'
import { buildDefaultAvatarUrl } from '@/utils/common'
import { buildProfileUpdatePayload } from './profileEditForm'

const props = defineProps({
  modelValue: {
    type: Object,
    required: true
  },
  saving: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['cancel', 'save'])

const form = reactive({
  name: '',
  phone: '',
  avatar: ''
})
const avatarUploading = ref(false)
const fallbackAvatar = computed(() => buildDefaultAvatarUrl(
  props.modelValue?.studentId || props.modelValue?.id || 'default',
  props.modelValue?.name || '用户'
))

watch(() => props.modelValue, (value) => {
  form.name = value?.name || ''
  form.phone = value?.phone || ''
  form.avatar = value?.avatar || ''
}, { immediate: true, deep: true })

const handleAvatarUpload = async (event) => {
  const [file] = event.target.files || []
  event.target.value = ''

  if (!file) return
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('头像图片不能超过5MB')
    return
  }

  avatarUploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('type', 'avatar')
    const uploadResponse = await uploadImage(formData)
    form.avatar = uploadResponse.data.url
    ElMessage.success('头像上传成功')
  } catch (error) {
    console.error('Upload avatar error:', error)
    ElMessage.error('头像上传失败')
  } finally {
    avatarUploading.value = false
  }
}

const handleSave = () => {
  emit('save', buildProfileUpdatePayload(form))
}
</script>

<style lang="scss" scoped>
.profile-edit-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.avatar-row {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-preview {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #E5E5E5;
}

.avatar-upload-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 96px;
  height: 36px;
  padding: 0 14px;
  border-radius: 999px;
  background: #C8102E;
  color: white;
  font-size: 13px;
  cursor: pointer;
  transition: opacity 0.2s;

  &:hover {
    opacity: 0.9;
  }

  &.disabled {
    opacity: 0.6;
    cursor: not-allowed;
  }

  input {
    display: none;
  }
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.secondary-btn,
.primary-btn {
  height: 36px;
  padding: 0 16px;
  border-radius: 999px;
  font-size: 14px;
}

.secondary-btn {
  background: #f5f5f5;
  color: #666;
}

.primary-btn {
  background: #C8102E;
  color: white;
}
</style>
