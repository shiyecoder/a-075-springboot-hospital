<template>
  <div class="register-container">
    <div class="register-left">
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
      </div>
    </div>
    <div class="register-right">
      <div class="register-form-wrapper">
        <div class="form-header">
          <h2>账号注册</h2>
          <p>请填写以下信息创建新账号</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" size="large" label-position="top">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item label="姓名" prop="realName">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" :prefix-icon="Postcard" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" :prefix-icon="Phone" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="register-btn" :loading="loading" @click="handleRegister">注 册</el-button>
          </el-form-item>
          <div class="form-footer">
            <span>已有账号？</span>
            <router-link to="/login">返回登录</router-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Phone, Postcard } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { register } from '@/api'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = ref({
  username: '',
  realName: '',
  phone: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.value.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await register({
        username: form.value.username,
        realName: form.value.realName,
        phone: form.value.phone,
        password: form.value.password
      })
      if (res.code === 200) {
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } else {
        ElMessage.error(res.message || '注册失败')
      }
    } catch (e) {
      ElMessage.error('注册失败，请检查网络')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.register-container {
  height: 100vh;
  display: flex;
  background: #f0f2f5;
}
.register-left {
  flex: 0 0 45%;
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
}
.brand-content {
  text-align: center;
  color: #fff;
  position: relative;
  z-index: 1;
}
.hospital-icon {
  width: 90px;
  height: 90px;
  margin: 0 auto 24px;
  svg { width: 100%; height: 100%; }
}
.brand-title {
  font-size: 32px;
  font-weight: 700;
  letter-spacing: 4px;
  margin-bottom: 10px;
}
.brand-subtitle {
  font-size: 13px;
  opacity: 0.7;
  letter-spacing: 2px;
}
.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  overflow-y: auto;
}
.register-form-wrapper {
  width: 400px;
  padding: 20px;
}
.form-header {
  margin-bottom: 30px;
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
.register-btn {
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
