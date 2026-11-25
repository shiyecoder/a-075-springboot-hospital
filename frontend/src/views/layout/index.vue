<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo-area">
        <div class="logo-icon">
          <svg viewBox="0 0 40 40" fill="none"><rect x="15" y="5" width="10" height="30" rx="2" fill="#fff"/><rect x="5" y="15" width="30" height="10" rx="2" fill="#fff"/></svg>
        </div>
        <span v-show="!isCollapse" class="logo-text">医院管理系统</span>
      </div>
      <el-scrollbar>
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          background-color="#1A365D"
          text-color="rgba(255,255,255,0.75)"
          active-text-color="#fff"
          router
        >
          <el-menu-item index="/dashboard" v-if="canAccess(['首页', '首页概览', '/dashboard', 'dashboard'])">
            <el-icon><DataLine /></el-icon>
            <template #title>首页概览</template>
          </el-menu-item>
          <el-sub-menu index="patient-mgmt" v-if="canAccess(['患者管理', '/patient', '/patient/list', 'patient/index'])">
            <template #title>
              <el-icon><User /></el-icon>
              <span>患者管理</span>
            </template>
            <el-menu-item index="/patient" v-if="canAccess(['患者列表', '/patient', '/patient/list', 'patient/index'])">患者列表</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="outpatient-mgmt" v-if="canAccess(['门诊管理', '/outpatient', '/registration', '/medical-record', '/prescription'])">
            <template #title>
              <el-icon><Tickets /></el-icon>
              <span>门诊管理</span>
            </template>
            <el-menu-item index="/registration" v-if="canAccess(['挂号管理', '/registration', '/outpatient/registration', 'outpatient/registration'])">挂号管理</el-menu-item>
            <el-menu-item index="/medical-record" v-if="canAccess(['病历管理', '接诊记录', '/medical-record', '/outpatient/consultation'])">病历管理</el-menu-item>
            <el-menu-item index="/prescription" v-if="canAccess(['处方管理', '/prescription', '/outpatient/prescription'])">处方管理</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="pharmacy-mgmt" v-if="canAccess(['药房管理', '/pharmacy', '/drug', '/drug-inbound', '/drug-outbound'])">
            <template #title>
              <el-icon><FirstAidKit /></el-icon>
              <span>药房管理</span>
            </template>
            <el-menu-item index="/drug" v-if="canAccess(['药品管理', '/drug', '/pharmacy/drug'])">药品管理</el-menu-item>
            <el-menu-item index="/drug-inbound" v-if="canAccess(['入库管理', '/drug-inbound', '/pharmacy/inbound'])">入库管理</el-menu-item>
            <el-menu-item index="/drug-outbound" v-if="canAccess(['出库记录', '出库管理', '/drug-outbound', '/pharmacy/outbound'])">出库记录</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="finance-mgmt" v-if="canAccess(['财务管理', '/finance', '/billing', '/finance/billing'])">
            <template #title>
              <el-icon><Money /></el-icon>
              <span>财务管理</span>
            </template>
            <el-menu-item index="/billing" v-if="canAccess(['收费管理', '/billing', '/finance/billing'])">收费管理</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="system-mgmt" v-if="canAccess(['系统管理', '/system', '/sys-user', '/sys-role', '/department', '/notice', '/sys-log'])">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/sys-user" v-if="canAccess(['用户管理', '/sys-user', '/system/user'])">用户管理</el-menu-item>
            <el-menu-item index="/sys-role" v-if="canAccess(['角色管理', '/sys-role', '/system/role'])">角色管理</el-menu-item>
            <el-menu-item index="/department" v-if="canAccess(['科室管理', '/department', '/system/department'])">科室管理</el-menu-item>
            <el-menu-item index="/notice" v-if="canAccess(['公告管理', '/notice', '/system/notice'])">公告管理</el-menu-item>
            <el-menu-item index="/sys-log" v-if="canAccess(['日志管理', '操作日志', '/sys-log', '/system/log'])">日志管理</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-scrollbar>
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item">{{ item }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userAvatar" icon="UserFilled" />
              <span class="user-name">{{ userInfo.realName || userInfo.name || userInfo.username || '用户' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { DataLine, User, Tickets, Money, Setting, Fold, Expand, ArrowDown, Lock, SwitchButton } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuTreeByRole } from '@/api'

const FirstAidKit = {
  name: 'FirstAidKit',
  render() {
    return h('svg', { viewBox: '0 0 1024 1024', xmlns: 'http://www.w3.org/2000/svg' }, [
      h('path', { fill: 'currentColor', d: 'M192 256h640a128 128 0 01128 128v384a128 128 0 01-128 128H192A128 128 0 0164 768V384a128 128 0 01128-128zm0 64a64 64 0 00-64 64v384a64 64 0 0064 64h640a64 64 0 0064-64V384a64 64 0 00-64-64H192zm160-128h320V128H352v64zm-64-64a64 64 0 0164-64h320a64 64 0 0164 64v64H288V128zm224 320v-64h64v64h64v64h-64v64h-64v-64h-64v-64h64z' })
    ])
  }
}

import { h } from 'vue'

const route = useRoute()
const router = useRouter()
const isCollapse = ref(false)

const normalizeUserInfo = (val) => {
  if (!val || typeof val !== 'object') return {}
  return val.user && typeof val.user === 'object' ? val.user : val
}

const readUserInfo = () => {
  try {
    return normalizeUserInfo(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  } catch {
    return {}
  }
}

const userInfo = ref(readUserInfo())
const menuKeywords = ref(new Set())
const menuLoaded = ref(false)

const refreshUserInfo = () => {
  userInfo.value = readUserInfo()
}

const normalizeKey = (v) => String(v || '').trim().toLowerCase()

const collectMenuKeywords = (menus = []) => {
  const set = new Set()
  const walk = (items) => {
    ;(items || []).forEach((m) => {
      const name = normalizeKey(m?.name)
      const path = normalizeKey(m?.path)
      const component = normalizeKey(m?.component)
      if (name) set.add(name)
      if (path) set.add(path)
      if (component) set.add(component)
      const pathLast = path.split('/').filter(Boolean).pop()
      const componentLast = component.split('/').filter(Boolean).pop()
      if (pathLast) set.add(pathLast)
      if (componentLast) set.add(componentLast)
      walk(m?.children || [])
    })
  }
  walk(menus)
  return set
}

const loadRoleMenus = async () => {
  const roleId = userInfo.value?.roleId
  if (!roleId) {
    menuKeywords.value = new Set()
    menuLoaded.value = true
    return
  }
  try {
    const res = await getMenuTreeByRole(roleId)
    if (res?.code === 200) {
      menuKeywords.value = collectMenuKeywords(res.data || [])
    } else {
      menuKeywords.value = new Set()
    }
  } catch (e) {
    menuKeywords.value = new Set()
  } finally {
    menuLoaded.value = true
  }
}

const canAccess = (keys = []) => {
  if (!menuLoaded.value) return true
  if (!userInfo.value?.roleId) return true
  if ((keys || []).length === 0) return true
  const set = menuKeywords.value
  return keys.some((k) => set.has(normalizeKey(k)))
}

const userAvatar = computed(() => {
  if (userInfo.value.avatar) {
    return '/api/file/preview/' + userInfo.value.avatar
  }
  return ''
})

const activeMenu = computed(() => route.path)

const routeTitleMap = {
  '/dashboard': '首页概览',
  '/patient': '患者管理',
  '/registration': '挂号管理',
  '/medical-record': '病历管理',
  '/prescription': '处方管理',
  '/drug': '药品管理',
  '/drug-inbound': '入库管理',
  '/drug-outbound': '出库记录',
  '/billing': '收费管理',
  '/sys-user': '用户管理',
  '/sys-role': '角色管理',
  '/department': '科室管理',
  '/notice': '公告管理',
  '/sys-log': '日志管理',
  '/profile': '个人中心'
}

const breadcrumbs = computed(() => {
  const title = routeTitleMap[route.path]
  return title ? [title] : []
})

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    ElMessageBox.confirm('确定退出登录？', '提示', { type: 'warning' }).then(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  } else if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'password') {
    router.push('/profile')
  }
}

onMounted(() => {
  refreshUserInfo()
  loadRoleMenus()
  window.addEventListener('storage', refreshUserInfo)
  window.addEventListener('user-info-updated', refreshUserInfo)
})

onBeforeUnmount(() => {
  window.removeEventListener('storage', refreshUserInfo)
  window.removeEventListener('user-info-updated', refreshUserInfo)
})
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
}
.layout-aside {
  background: #1A365D;
  transition: width 0.3s;
  overflow: hidden;
  box-shadow: 2px 0 8px rgba(0,0,0,0.15);
}
.logo-area {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: rgba(0,0,0,0.15);
}
.logo-icon {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  svg { width: 100%; height: 100%; }
}
.logo-text {
  font-size: 16px;
  font-weight: 700;
  color: #fff;
  white-space: nowrap;
  letter-spacing: 2px;
}
.layout-header {
  height: 56px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  z-index: 10;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #4a5568;
  &:hover { color: #2B6CB0; }
}
.header-right {
  display: flex;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  &:hover { background: #f7fafc; }
}
.user-name {
  font-size: 14px;
  color: #2d3748;
}
.layout-main {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
:deep(.el-menu) {
  border-right: none;
  .el-menu-item, .el-sub-menu__title {
    &:hover { background: rgba(255,255,255,0.08) !important; }
  }
  .el-menu-item.is-active {
    background: #2B6CB0 !important;
    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 0;
      bottom: 0;
      width: 3px;
      background: #63B3ED;
    }
  }
}
:deep(.el-sub-menu .el-menu) {
  background: rgba(0,0,0,0.1) !important;
}
</style>
