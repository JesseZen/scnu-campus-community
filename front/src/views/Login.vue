<template>
  <div class="login-page">
    <div class="login-left">
      <div class="banner-content">
        <div class="banner-gradient"></div>
        <div class="banner-overlay">
          <img src="@/assets/images/logo.svg" alt="logo" class="banner-logo" />
          <h1 class="banner-title">华师校园交流互助平台</h1>
          <p class="banner-subtitle">华南师范大学校内专属论坛</p>
        </div>
      </div>
    </div>
    <div class="login-right">
      <div class="login-form-container">
        <h2 class="form-title">登录</h2>
        <p class="form-subtitle">欢迎回到华师校园交流互助平台</p>
        <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入账号"
              size="large"
              prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              prefix-icon="Lock"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" class="login-btn" @click="handleLogin">
              登录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="form-footer">
          <span>还没有账号？</span>
          <router-link to="/register" class="register-link">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { login } from '@/api'
import { parseApiError } from '@/utils/request'
import { resolveLoginErrorMessage } from '@/utils/loginErrorMessage'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      const res = await login({
        username: form.username,
        password: form.password
      })

      userStore.setToken(res?.data?.token)
      userStore.setUserInfo(res?.data?.userInfo)

      ElMessage.success('登录成功')

      const redirect = route.query.redirect || '/home'
      router.push(redirect)
    } catch (error) {
      console.error('Login error:', error)
      ElMessage.error(resolveLoginErrorMessage(error, parseApiError))
    } finally {
      loading.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
.login-page {
  display: flex;
  min-height: 100vh;
}

.login-left {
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

.login-right {
  flex: 0 0 40%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.95);
}

.login-form-container {
  width: 100%;
  max-width: 360px;
  padding: 40px;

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

.login-form {
  :deep(.el-form-item) {
    margin-bottom: 20px;
  }

  :deep(.el-input__wrapper) {
    padding: 12px 16px;
    border-radius: 8px;
  }
}

.form-options {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 24px;

  .forgot-link {
    font-size: 14px;
    color: #C8102E;

    &:hover {
      text-decoration: underline;
    }
  }
}

.login-btn {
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

  .register-link {
    color: #C8102E;
    font-weight: 500;
    margin-left: 4px;

    &:hover {
      text-decoration: underline;
    }
  }
}

@media (max-width: 768px) {
  .login-page {
    flex-direction: column;
  }

  .login-left {
    flex: 0 0 30vh;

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

  .login-right {
    flex: 1;
  }
}

@media (max-width: 768px) {
  .login-form-container {
    padding: 24px;
  }
}
</style>
