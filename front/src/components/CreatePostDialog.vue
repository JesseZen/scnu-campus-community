<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑帖子' : '发布帖子'"
    width="600px"
    :close-on-click-modal="false"
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="form.title"
          :placeholder="'请输入标题（5-31个字）'"
          maxlength="31"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="正文" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="6"
          :placeholder="'请输入正文（5-2000个字）'"
          maxlength="2000"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="图片上传">
        <div class="upload-area">
          <div class="upload-list">
            <div v-for="(img, index) in previewImages" :key="index" class="upload-item">
              <img :src="img" alt="预览" />
              <span class="remove-btn" @click="removeImage(index)">×</span>
            </div>
            <div v-if="previewImages.length < 9" class="upload-btn" @click="triggerUpload">
              <span class="upload-icon">+</span>
              <span class="upload-text">添加图片</span>
            </div>
          </div>
          <input
            ref="fileInputRef"
            type="file"
            accept="image/*"
            multiple
            style="display: none"
            @change="handleFileChange"
          />
        </div>
      </el-form-item>
      <el-form-item>
        <el-checkbox v-model="form.anonymous">匿名发帖</el-checkbox>
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">发布</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { validateTitle, validateContent, checkSensitiveWords } from '@/utils/validate'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  category: {
    type: String,
    default: ''
  },
  isEdit: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'submit'])

const dialogVisible = ref(false)
const formRef = ref(null)
const fileInputRef = ref(null)
const submitting = ref(false)
const previewImages = ref([])
const selectedFiles = ref([])

const form = reactive({
  title: '',
  content: '',
  anonymous: false
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 5, max: 31, message: '标题长度需在5-31个字之间', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入正文', trigger: 'blur' },
    { min: 5, max: 2000, message: '正文长度需在5-2000个字之间', trigger: 'blur' }
  ]
}

watch(() => props.modelValue, (val) => {
  dialogVisible.value = val
}, { immediate: true })

watch(dialogVisible, (val) => {
  emit('update:modelValue', val)
})

const triggerUpload = () => {
  fileInputRef.value?.click()
}

const handleFileChange = (e) => {
  const files = Array.from(e.target.files)
  if (previewImages.value.length + files.length > 9) {
    ElMessage.warning('最多只能上传9张图片')
    return
  }
  files.forEach(file => {
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.warning('单张图片大小不能超过5MB')
      return
    }
    selectedFiles.value.push(file)
    const reader = new FileReader()
    reader.onload = (e) => {
      previewImages.value.push(e.target.result)
    }
    reader.readAsDataURL(file)
  })
  e.target.value = ''
}

const removeImage = (index) => {
  previewImages.value.splice(index, 1)
  selectedFiles.value.splice(index, 1)
}

const resetForm = () => {
  form.title = ''
  form.content = ''
  form.anonymous = false
  previewImages.value = []
  selectedFiles.value = []
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    return
  }

  const sensitiveWord = checkSensitiveWords(form.title + form.content)
  if (sensitiveWord) {
    ElMessage.error(`内容包含敏感词"${sensitiveWord}"`)
    return
  }

  submitting.value = true

  const formData = new FormData()
  formData.append('title', form.title)
  formData.append('content', form.content)
  formData.append('category', props.category)
  formData.append('anonymous', form.anonymous)
  selectedFiles.value.forEach(file => {
    formData.append('images', file)
  })

  try {
    await new Promise((resolve, reject) => {
      emit(
        'submit',
        formData,
        () => {
          dialogVisible.value = false
          ElMessage.success('发布成功')
          resolve()
        },
        (err) => {
          reject(err)
        }
      )
    })
  } catch (err) {
    console.error('Create post error:', err)
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.upload-area {
  width: 100%;
}

.upload-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.upload-item {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: 6px;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .remove-btn {
    position: absolute;
    top: 0;
    right: 0;
    width: 20px;
    height: 20px;
    background: rgba(0, 0, 0, 0.6);
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    font-size: 14px;
  }
}

.upload-btn {
  width: 100px;
  height: 100px;
  border: 2px dashed #ddd;
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.3s;

  &:hover {
    border-color: #C8102E;
  }

  .upload-icon {
    font-size: 28px;
    color: #999;
  }

  .upload-text {
    font-size: 12px;
    color: #999;
    margin-top: 4px;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
