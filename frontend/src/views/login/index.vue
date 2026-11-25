<template>
  <div class="login-container">
    <div class="login-left">
      <div class="brand-content">
        <div class="hospital-icon">
          <svg viewBox="0 0 120 120" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="60" cy="60" r="56" stroke="rgba(255,255,255,0.3)" stroke-width="2"/>
            <rect x="46" y="25" width="28" height="70" rx="4" fill="rgba(255,255,255,0.9)"/>
            <rect x="25" y="46" width="70" height="28" rx="4" fill="rgba(255,255,255,0.9)"/>
          </svg>
        </div>
        <h1 class="brand-title">医院信息管理系统</h1>
        <p class="brand-subtitle">Hospital Information Management System</p>
        <div class="brand-features">
          <div class="feature-item">
            <el-icon><Monitor /></el-icon>
            <span>智慧化医疗管理平台</span>
          </div>
          <div class="feature-item">
            <el-icon><DataLine /></el-icon>
            <span>数据驱动精准决策</span>
          </div>
          <div class="feature-item">
            <el-icon><Shield /></el-icon>
            <span>安全可靠数据保障</span>
          </div>
        </div>
      </div>
    </div>
    <div class="login-right">
      <div class="login-form-wrapper">
        <div class="form-header">
          <h2>欢迎登录</h2>
          <p>请输入您的账号和密码</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" size="large">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
          </el-form-item>
          <el-form-item>
            <div class="form-options">
              <el-checkbox v-model="rememberMe">记住密码</el-checkbox>
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">登 录</el-button>
          </el-form-item>
          <div class="form-footer">
            <span>还没有账号？</span>
            <router-link to="/register">立即注册</router-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Monitor, DataLine } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { login } from '@/api'

const Shield = {
  name: 'Shield',
  render() {
    return h('svg', { viewBox: '0 0 1024 1024', xmlns: 'http://www.w3.org/2000/svg' }, [
      h('path', { fill: 'currentColor', d: 'M512 64L128 192v384c0 212.4 165.6 384 384 384s384-171.6 384-384V192L512 64zm256 512c0 141.6-114.4 256-256 256S256 717.6 256 576V256l256-96 256 96v320z' })
    ])
  }
}

import { h } from 'vue'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const form = ref({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

onMounted(() => {
  const saved = localStorage.getItem('remembered_user')
  if (saved) {
    const data = JSON.parse(saved)
    form.value.username = data.username
    form.value.password = data.password
    rememberMe.value = true
  }
})

const handleLogin = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login(form.value)
      if (res.code === 200) {
        const payload = res.data || {}
        const user = payload.user || payload
        localStorage.setItem('token', payload.token || '')
        localStorage.setItem('userInfo', JSON.stringify(user))
        if (rememberMe.value) {
          localStorage.setItem('remembered_user', JSON.stringify({
            username: form.value.username,
            password: form.value.password
          }))
        } else {
          localStorage.removeItem('remembered_user')
        }
        ElMessage.success('登录成功')
        router.push('/')
      } else {
        ElMessage.error(res.message || '登录失败')
      }
    } catch (e) {
      ElMessage.error('登录失败，请检查网络')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.login-container {
  height: 100vh;
  display: flex;
  background: #f0f2f5;
}
.login-left {
  flex: 0 0 55%;
  background: linear-gradient(135deg, #1A365D 0%, #2B6CB0 50%, #3182CE 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  &::before {
    content: '';
    position: absolute;
    top: -50%;
    left: -50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle, rgba(255,255,255,0.05) 1px, transparent 1px);
    background-size: 30px 30px;
  }
  &::after {
    content: '';
    position: absolute;
    bottom: -20%;
    right: -10%;
    width: 500px;
    height: 500px;
    border-radius: 50%;
    background: rgba(255,255,255,0.03);
  }
}
.brand-content {
  text-align: center;
  color: #fff;
  position: relative;
  z-index: 1;
  padding: 40px;
}
.hospital-icon {
  width: 100px;
  height: 100px;
  margin: 0 auto 30px;
  svg { width: 100%; height: 100%; }
}
.brand-title {
  font-size: 36px;
  font-weight: 700;
  letter-spacing: 4px;
  margin-bottom: 12px;
}
.brand-subtitle {
  font-size: 14px;
  opacity: 0.7;
  letter-spacing: 2px;
  margin-bottom: 50px;
}
.brand-features {
  display: flex;
  flex-direction: column;
  gap: 20px;
  .feature-item {
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 15px;
    opacity: 0.85;
    justify-content: center;
    .el-icon { font-size: 20px; }
  }
}
.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
}
.login-form-wrapper {
  width: 380px;
  padding: 20px;
}
.form-header {
  margin-bottom: 40px;
  h2 {
    font-size: 28px;
    color: #1A365D;
    font-weight: 700;
    margin-bottom: 8px;
  }
  p {
    color: #718096;
    font-size: 14px;
  }
}
.form-options {
  display: flex;
  justify-content: space-between;
  width: 100%;
}
.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 8px;
  border-radius: 8px;
}
.form-footer {
  text-align: center;
  margin-top: 16px;
  color: #718096;
  font-size: 14px;
  a {
    color: #2B6CB0;
    text-decoration: none;
    font-weight: 500;
    margin-left: 4px;
    &:hover { text-decoration: underline; }
  }
}
</style>
