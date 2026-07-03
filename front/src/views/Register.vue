<template>
  <div class="register-page">
    <div class="register-left">
      <div class="banner-content">
        <img src="@/assets/images/scnu-banner.jpg" alt="华南师范大学" class="banner-image" />
        <div class="banner-overlay">
          <img src="@/assets/images/logo.svg" alt="logo" class="banner-logo" />
          <h1 class="banner-title">华师校园交流互助平台</h1>
          <p class="banner-subtitle">加入我们，开始校园交流新体验</p>
        </div>
      </div>
    </div>
    <div class="register-right">
      <div class="register-form-container">
        <h2 class="form-title">注册</h2>
        <p class="form-subtitle">创建您的华师校园账号</p>
        <el-form ref="formRef" :model="form" :rules="rules" class="register-form">
          <el-form-item prop="studentId">
            <el-input
              v-model="form.studentId"
              placeholder="请输入学号/工号（10-12位数字）"
              size="large"
              maxlength="12"
            />
          </el-form-item>
          <el-form-item prop="name">
            <el-input
              v-model="form.name"
              placeholder="请输入真实姓名"
              size="large"
              maxlength="20"
            />
          </el-form-item>
          <el-form-item prop="phone">
            <el-input
              v-model="form.phone"
              placeholder="请输入手机号"
              size="large"
              maxlength="11"
            />
          </el-form-item>
          <el-form-item prop="identity">
            <el-select v-model="form.identity" placeholder="请选择身份" size="large" style="width: 100%">
              <el-option label="学生" value="student" />
              <el-option label="教师" value="teacher" />
            </el-select>
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码（6-20位）"
              size="large"
              show-password
            />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请确认密码"
              size="large"
              show-password
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" class="register-btn" @click="handleRegister">
              注册
            </el-button>
          </el-form-item>
        </el-form>
        <div class="form-footer">
          <span>已有账号？</span>
          <router-link to="/login" class="login-link">立即登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { register } from '@/api'
import { validatePhone, validatePassword, validateStudentId } from '@/utils/validate'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  studentId: '',
  name: '',
  phone: '',
  identity: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  studentId: [
    { required: true, message: '请输入学号/工号', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      if (!validateStudentId(value)) {
        callback(new Error('学号/工号格式不正确'))
      } else {
        callback()
      }
    }, trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      if (!validatePhone(value)) {
        callback(new Error('手机号格式不正确'))
      } else {
        callback()
      }
    }, trigger: 'blur' }
  ],
  identity: [
    { required: true, message: '请选择身份', trigger: 'change' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      if (!validatePassword(value)) {
        callback(new Error('密码长度需在6-20位之间'))
      } else {
        callback()
      }
    }, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      const res = await register({
        studentId: form.studentId,
        name: form.name,
        phone: form.phone,
        identity: form.identity,
        password: form.password
      })

      ElMessage.success('注册成功')

      userStore.setToken(res.data.token)
      userStore.setUserInfo(res.data.userInfo)

      router.push('/home')
    } catch (error) {
      console.error('Register error:', error)
      ElMessage.error(error?.response?.data?.userTip || error?.response?.data?.message || '注册失败，请稍后再试')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
.register-page {
  display: flex;
  min-height: 100vh;
}

.register-left {
  flex: 0 0 60%;
  background: #f5f5f5;
  position: relative;
  overflow: hidden;

  .banner-content {
    width: 100%;
    height: 100%;
    position: relative;

    .banner-image {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .banner-gradient {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: linear-gradient(135deg, rgba(200, 16, 46, 0.9) 0%, rgba(166, 13, 36, 0.95) 100%);
    }

    .banner-overlay {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: linear-gradient(135deg, rgba(200, 16, 46, 0.85) 0%, rgba(166, 13, 36, 0.9) 100%);
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: white;

      .banner-logo {
        width: 100px;
        height: 100px;
        margin-bottom: 30px;
      }

      .banner-title {
        font-size: 32px;
        font-weight: 700;
        margin-bottom: 12px;
      }

      .banner-subtitle {
        font-size: 18px;
        opacity: 0.9;
      }
    }
  }
}

.register-right {
  flex: 0 0 40%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.95);
  overflow-y: auto;
  padding: 40px 20px;
}

.register-form-container {
  width: 100%;
  max-width: 360px;

  .form-title {
    font-size: 28px;
    font-weight: 700;
    color: #333;
    margin-bottom: 8px;
  }

  .form-subtitle {
    font-size: 14px;
    color: #666;
    margin-bottom: 32px;
  }
}

.register-form {
  :deep(.el-form-item) {
    margin-bottom: 18px;
  }

  :deep(.el-input__wrapper) {
    padding: 12px 16px;
    border-radius: 8px;
  }
}

.register-btn {
  width: 100%;
  height: 48px;
  border-radius: 8px;
  font-size: 16px;
  background: linear-gradient(135deg, #E63946 0%, #C8102E 100%);
  border: none;

  &:hover {
    opacity: 0.9;
  }
}

.form-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: #666;

  .login-link {
    color: #C8102E;
    font-weight: 500;
    margin-left: 4px;

    &:hover {
      text-decoration: underline;
    }
  }
}

@media (max-width: 768px) {
  .register-page {
    flex-direction: column;
  }

  .register-left {
    flex: 0 0 25vh;

    .banner-overlay {
      .banner-logo {
        width: 60px;
        height: 60px;
      }

      .banner-title {
        font-size: 20px;
      }

      .banner-subtitle {
        font-size: 14px;
      }
    }
  }

  .register-right {
    flex: 1;
  }
}
</style>
