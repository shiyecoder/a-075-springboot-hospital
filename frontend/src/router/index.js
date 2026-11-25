import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/dashboard/index.vue'), meta: { title: '首页概览' } },
      // 患者管理
      { path: 'patient', name: 'Patient', component: () => import('@/views/patient/index.vue'), meta: { title: '患者列表' } },
      // 门诊管理
      { path: 'registration', name: 'Registration', component: () => import('@/views/registration/index.vue'), meta: { title: '挂号管理' } },
      { path: 'medical-record', name: 'MedicalRecord', component: () => import('@/views/medical-record/index.vue'), meta: { title: '病历管理' } },
      { path: 'prescription', name: 'Prescription', component: () => import('@/views/prescription/index.vue'), meta: { title: '处方管理' } },
      // 药房管理
      { path: 'drug', name: 'Drug', component: () => import('@/views/drug/index.vue'), meta: { title: '药品管理' } },
      { path: 'drug-inbound', name: 'DrugInbound', component: () => import('@/views/drug-inbound/index.vue'), meta: { title: '入库管理' } },
      { path: 'drug-outbound', name: 'DrugOutbound', component: () => import('@/views/drug-outbound/index.vue'), meta: { title: '出库记录' } },
      // 财务管理
      { path: 'billing', name: 'Billing', component: () => import('@/views/billing/index.vue'), meta: { title: '收费管理' } },
      // 系统管理
      { path: 'sys-user', name: 'SysUser', component: () => import('@/views/sys-user/index.vue'), meta: { title: '用户管理' } },
      { path: 'sys-role', name: 'SysRole', component: () => import('@/views/sys-role/index.vue'), meta: { title: '角色管理' } },
      { path: 'department', name: 'Department', component: () => import('@/views/department/index.vue'), meta: { title: '科室管理' } },
      { path: 'notice', name: 'Notice', component: () => import('@/views/notice/index.vue'), meta: { title: '公告管理' } },
      { path: 'sys-log', name: 'SysLog', component: () => import('@/views/sys-log/index.vue'), meta: { title: '日志管理' } },
      // 个人中心
      { path: 'profile', name: 'Profile', component: () => import('@/views/profile/index.vue'), meta: { title: '个人中心' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = (to.meta.title || '医院信息管理系统') + ' - 医院信息管理系统'
  const token = localStorage.getItem('token')
  if (to.path === '/login' || to.path === '/register') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router
