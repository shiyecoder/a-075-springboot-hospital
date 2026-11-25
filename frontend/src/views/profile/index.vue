<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <div class="profile-card">
          <div class="profile-avatar">
            <ImageUpload v-model="userInfo.avatar" />
          </div>
          <h3>{{ userInfo.realName || userInfo.name || userInfo.username }}</h3>
          <p class="profile-role">{{ userInfo.roleName || '用户' }}</p>
          <p class="profile-dept">{{ userInfo.departmentName || '-' }}</p>
          <el-descriptions :column="1" border size="small" style="margin-top:20px">
            <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ userInfo.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ userInfo.email || '-' }}</el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ userInfo.createTime || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>
      <el-col :span="16">
        <div class="profile-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="info">
              <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="90px" style="max-width:500px">
                <el-form-item label="姓名" prop="name">
                  <el-input v-model="infoForm.name" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="infoForm.email" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="infoLoading" @click="handleUpdateInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="90px" style="max-width:500px">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="pwdLoading" @click="handleUpdatePwd">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateUser, updatePassword } from '@/api'
import ImageUpload from '@/components/ImageUpload.vue'

const activeTab = ref('info')
const userInfo = ref({})
const infoLoading = ref(false)
const pwdLoading = ref(false)
const infoFormRef = ref(null)
const pwdFormRef = ref(null)

const infoForm = ref({ name: '', phone: '', email: '' })
const infoRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 个字符', trigger: 'blur' }
  ],
  confirmPassword: [{
    required: true, message: '请确认密码', trigger: 'blur'
  }, {
    validator: (rule, value, callback) => {
      if (value !== pwdForm.value.newPassword) callback(new Error('两次输入的密码不一致'))
      else callback()
    },
    trigger: 'blur'
  }]
}

const loadUserInfo = async () => {
  const res = await getUserInfo()
  if (res.code === 200) {
    userInfo.value = res.data || {}
    infoForm.value = {
      id: res.data.id,
      name: res.data.name || res.data.realName || '',
      phone: res.data.phone,
      email: res.data.email,
      avatar: res.data.avatar
    }
    localStorage.setItem('userInfo', JSON.stringify(res.data || {}))
    window.dispatchEvent(new Event('user-info-updated'))
  }
}

const handleUpdateInfo = () => {
  infoFormRef.value.validate(async (valid) => {
    if (!valid) return
    infoLoading.value = true
    try {
      const saveData = { ...infoForm.value, avatar: userInfo.value.avatar }
      const res = await updateUser(saveData)
      if (res.code === 200) {
        ElMessage.success('修改成功')
        loadUserInfo()
      } else ElMessage.error(res.message)
    } finally { infoLoading.value = false }
  })
}

const handleUpdatePwd = () => {
  pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    pwdLoading.value = true
    try {
      const res = await updatePassword({
        oldPassword: pwdForm.value.oldPassword,
        newPassword: pwdForm.value.newPassword
      })
      if (res.code === 200) {
        ElMessage.success('密码修改成功，请重新登录')
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        location.href = '/login'
      } else ElMessage.error(res.message)
    } finally { pwdLoading.value = false }
  })
}

onMounted(() => loadUserInfo())
</script>

<style scoped lang="scss">
.profile-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  min-height: 400px;
}
.profile-avatar {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
}
h3 {
  text-align: center;
  font-size: 20px;
  color: #1a202c;
  margin-bottom: 4px;
}
.profile-role {
  text-align: center;
  color: #2B6CB0;
  font-size: 14px;
  margin-bottom: 2px;
}
.profile-dept {
  text-align: center;
  color: #718096;
  font-size: 13px;
}
</style>
