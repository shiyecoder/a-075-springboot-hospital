<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="患者姓名">
          <el-input v-model="queryParams.patientName" placeholder="患者姓名" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable>
            <el-option label="待就诊" :value="0" />
            <el-option label="就诊中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="resetQuery" :icon="Refresh">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleAdd" :icon="Plus">新增挂号</el-button>
    </div>
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="regNo" label="挂号编号" />
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column prop="departmentName" label="科室" />
        <el-table-column prop="doctorName" label="医生" />
        <el-table-column prop="regType" label="挂号类型">
          <template #default="{ row }">
            <el-tag v-if="row.regType === 1">普通</el-tag>
            <el-tag v-else type="warning">专家</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="fee" label="挂号费(元)" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusType[row.status]">{{ statusText[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="regTime" label="挂号时间" />
        <el-table-column label="操作" fixed="right" min-width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)" v-if="row.status === 0">编辑</el-button>
            <el-button type="success" link @click="handleStatus(row, 1)" v-if="row.status === 0">接诊</el-button>
            <el-button type="info" link @click="handleStatus(row, 2)" v-if="row.status === 1">完成</el-button>
            <el-button type="warning" link @click="handleStatus(row, 3)" v-if="row.status < 2">取消</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData" @current-change="loadData" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑挂号' : '新增挂号'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="患者" prop="patientId">
          <el-select v-model="form.patientId" placeholder="搜索选择患者" filterable remote :remote-method="searchPatient" :loading="patientLoading" style="width:100%">
            <el-option v-for="p in patientList" :key="p.id" :label="p.name + ' - ' + p.phone" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="科室" prop="departmentId">
          <el-select v-model="form.departmentId" placeholder="请选择科室" @change="onDeptChange" style="width:100%">
            <el-option v-for="d in deptList" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="医生" prop="doctorId">
          <el-select v-model="form.doctorId" placeholder="请选择医生" style="width:100%">
            <el-option
              v-for="doc in doctorList"
              :key="doc.id"
              :label="doc.realName || doc.name || doc.username"
              :value="doc.id"
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="挂号类型" prop="regType">
              <el-radio-group v-model="form.regType">
                <el-radio :label="1">普通</el-radio>
                <el-radio :label="2">专家</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="挂号费" prop="fee">
              <el-input-number v-model="form.fee" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRegistrationPage, saveRegistration, updateRegistration, updateRegistrationStatus, deleteRegistration, getPatientPage, getDepartmentList, getUserPage } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const patientLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const patientList = ref([])
const deptList = ref([])
const doctorList = ref([])

const statusText = { 0: '待就诊', 1: '就诊中', 2: '已完成', 3: '已取消' }
const statusType = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }

const queryParams = ref({ pageNum: 1, pageSize: 10, patientName: '', status: '' })
const form = ref({})
const rules = {
  patientId: [{ required: true, message: '请选择患者', trigger: 'change' }],
  departmentId: [{ required: true, message: '请选择科室', trigger: 'change' }],
  doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
  regType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  fee: [{ required: true, message: '请输入费用', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRegistrationPage(queryParams.value)
    if (res.code === 200) { tableData.value = res.data.records || []; total.value = res.data.total || 0 }
  } finally { loading.value = false }
}

const loadDepts = async () => {
  const res = await getDepartmentList()
  if (res.code === 200) deptList.value = res.data || []
}

const searchPatient = async (query) => {
  if (!query) return
  patientLoading.value = true
  try {
    const res = await getPatientPage({ pageNum: 1, pageSize: 20, name: query })
    if (res.code === 200) patientList.value = res.data.records || []
  } finally { patientLoading.value = false }
}

const toNumOrEmpty = (v) => (v === '' || v === null || v === undefined ? '' : Number(v))

const onDeptChange = async (preserveDoctor = false) => {
  if (!preserveDoctor) {
    form.value.doctorId = ''
  }
  const res = await getUserPage({ pageNum: 1, pageSize: 100, departmentId: form.value.departmentId })
  if (res.code === 200) {
    doctorList.value = (res.data.records || []).filter((u) => {
      if (u.roleId === 2 || u.roleCode === 'doctor') return true
      const roleName = String(u.roleName || '')
      return roleName.includes('医生') || roleName.includes('医师')
    })
  }
}

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, patientName: '', status: '' }; loadData() }

const handleAdd = () => {
  isEdit.value = false
  form.value = { regType: 1, fee: 10 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.value = {
    ...row,
    patientId: toNumOrEmpty(row.patientId),
    departmentId: toNumOrEmpty(row.departmentId),
    doctorId: toNumOrEmpty(row.doctorId),
    regType: row.regType === null || row.regType === undefined || row.regType === '' ? 1 : Number(row.regType),
    fee: row.fee === null || row.fee === undefined ? 0 : Number(row.fee)
  }
  if (row.departmentId) onDeptChange(true)
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const res = isEdit.value ? await updateRegistration(form.value) : await saveRegistration(form.value)
      if (res.code === 200) { ElMessage.success(isEdit.value ? '修改成功' : '挂号成功'); dialogVisible.value = false; loadData() }
      else ElMessage.error(res.message)
    } finally { submitLoading.value = false }
  })
}

const handleStatus = (row, status) => {
  const labels = { 1: '接诊', 2: '完成', 3: '取消' }
  ElMessageBox.confirm(`确定${labels[status]}该挂号？`, '提示', { type: 'warning' }).then(async () => {
    const res = await updateRegistrationStatus(row.id, status)
    if (res.code === 200) { ElMessage.success('操作成功'); loadData() }
    else ElMessage.error(res.message)
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该挂号记录？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteRegistration(row.id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.message)
  }).catch(() => {})
}

onMounted(() => { loadData(); loadDepts() })
</script>
