<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="患者姓名">
          <el-input v-model="queryParams.patientName" placeholder="患者姓名" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="resetQuery" :icon="Refresh">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleAdd" :icon="Plus">新增病历</el-button>
    </div>
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="recordNo" label="病历编号" />
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column prop="doctorName" label="主治医生" />
        <el-table-column prop="departmentName" label="科室" />
        <el-table-column prop="diagnosis" label="诊断" show-overflow-tooltip />
        <el-table-column prop="visitTime" label="就诊时间" />
        <el-table-column label="操作" fixed="right" min-width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

    <!-- 新增/编辑 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑病历' : '新增病历'" width="760px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item v-if="!isEdit" label="挂号记录" prop="registrationId">
          <el-select v-model="form.registrationId" placeholder="选择待就诊/就诊中的挂号记录" filterable :loading="regLoading" style="width:100%" @change="onRegistrationChange">
            <el-option v-for="r in registrationList" :key="r.id"
              :label="`${r.regNo} - ${r.patientName} - ${r.departmentName} - ${r.doctorName} (${regStatusText[r.status]})`"
              :value="r.id" />
          </el-select>
        </el-form-item>
        <el-descriptions v-if="selectedPatient && selectedPatient.id" :column="3" border size="small" style="margin-bottom:14px">
          <el-descriptions-item label="挂号编号">{{ selectedReg.regNo }}</el-descriptions-item>
          <el-descriptions-item label="挂号科室">{{ selectedReg.departmentName }}</el-descriptions-item>
          <el-descriptions-item label="接诊医生">{{ selectedReg.doctorName }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ selectedPatient.name }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ selectedPatient.gender === 1 ? '女' : '男' }}</el-descriptions-item>
          <el-descriptions-item label="年龄">{{ selectedPatient.age }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ selectedPatient.phone }}</el-descriptions-item>
          <el-descriptions-item label="身份证号" :span="2">{{ selectedPatient.idCard }}</el-descriptions-item>
          <el-descriptions-item label="过敏史" :span="3">{{ selectedPatient.allergyHistory || '无' }}</el-descriptions-item>
          <el-descriptions-item label="既往病史" :span="3">{{ selectedPatient.medicalHistory || '无' }}</el-descriptions-item>
        </el-descriptions>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="患者" prop="patientId">
              <el-select v-model="form.patientId" placeholder="搜索患者" filterable remote :remote-method="searchPatient" :loading="patientLoading" :disabled="!!form.registrationId" style="width:100%">
                <el-option v-for="p in patientList" :key="p.id" :label="p.name + ' - ' + p.phone" :value="p.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="就诊时间" prop="visitTime">
              <el-date-picker v-model="form.visitTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="选择时间" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="主诉" prop="chiefComplaint">
          <el-input v-model="form.chiefComplaint" type="textarea" :rows="2" placeholder="主诉症状" />
        </el-form-item>
        <el-form-item label="诊断" prop="diagnosis">
          <el-input v-model="form.diagnosis" type="textarea" :rows="2" placeholder="诊断结果" />
        </el-form-item>
        <el-form-item label="治疗方案">
          <el-input v-model="form.treatment" type="textarea" :rows="2" placeholder="治疗方案" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情 -->
    <el-dialog v-model="viewVisible" title="病历详情" width="650px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="病历编号">{{ viewData.recordNo }}</el-descriptions-item>
        <el-descriptions-item label="患者姓名">{{ viewData.patientName }}</el-descriptions-item>
        <el-descriptions-item label="主治医生">{{ viewData.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="科室">{{ viewData.departmentName }}</el-descriptions-item>
        <el-descriptions-item label="就诊时间" :span="2">{{ viewData.visitTime }}</el-descriptions-item>
        <el-descriptions-item label="主诉" :span="2">{{ viewData.chiefComplaint }}</el-descriptions-item>
        <el-descriptions-item label="诊断" :span="2">{{ viewData.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="治疗方案" :span="2">{{ viewData.treatment }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ viewData.remark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMedicalRecordPage, saveMedicalRecord, updateMedicalRecord, deleteMedicalRecord, getPatientPage, getPatientById, getRegistrationPage } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const patientLoading = ref(false)
const regLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const viewVisible = ref(false)
const viewData = ref({})
const isEdit = ref(false)
const formRef = ref(null)
const patientList = ref([])
const registrationList = ref([])
const selectedReg = ref({})
const selectedPatient = ref({})
const regStatusText = { 0: '待就诊', 1: '就诊中', 2: '已完成', 3: '已取消' }

const queryParams = ref({ pageNum: 1, pageSize: 10, patientName: '' })
const form = ref({})
const rules = {
  patientId: [{ required: true, message: '请选择患者', trigger: 'change' }],
  diagnosis: [{ required: true, message: '请输入诊断', trigger: 'blur' }],
  visitTime: [{ required: true, message: '请选择时间', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMedicalRecordPage(queryParams.value)
    if (res.code === 200) { tableData.value = res.data.records || []; total.value = res.data.total || 0 }
  } finally { loading.value = false }
}

const searchPatient = async (query) => {
  if (!query) return
  patientLoading.value = true
  try {
    const res = await getPatientPage({ pageNum: 1, pageSize: 20, name: query })
    if (res.code === 200) patientList.value = res.data.records || []
  } finally { patientLoading.value = false }
}

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, patientName: '' }; loadData() }

const loadPendingRegistrations = async () => {
  regLoading.value = true
  try {
    // 拉取待就诊与就诊中两种状态的挂号记录
    const [r1, r2] = await Promise.all([
      getRegistrationPage({ pageNum: 1, pageSize: 100, status: 0 }),
      getRegistrationPage({ pageNum: 1, pageSize: 100, status: 1 })
    ])
    const list = []
    if (r1?.code === 200) list.push(...(r1.data.records || []))
    if (r2?.code === 200) list.push(...(r2.data.records || []))
    registrationList.value = list
  } finally { regLoading.value = false }
}

const onRegistrationChange = async (regId) => {
  const reg = registrationList.value.find((r) => r.id === regId)
  if (!reg) { selectedReg.value = {}; selectedPatient.value = {}; return }
  selectedReg.value = reg
  form.value.patientId = reg.patientId
  form.value.visitTime = reg.regTime || new Date().toISOString().slice(0, 19).replace('T', ' ')
  // 同步医生与科室信息（后端 fillRelatedFields 会再补全）
  if (reg.doctorId) form.value.doctorId = reg.doctorId
  if (reg.departmentName) form.value.departmentName = reg.departmentName
  try {
    const res = await getPatientById(reg.patientId)
    if (res?.code === 200) selectedPatient.value = res.data || {}
  } catch { selectedPatient.value = {} }
}

const handleAdd = () => {
  isEdit.value = false
  form.value = {}
  selectedReg.value = {}
  selectedPatient.value = {}
  loadPendingRegistrations()
  dialogVisible.value = true
}
const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  selectedReg.value = {}
  selectedPatient.value = {}
  dialogVisible.value = true
}
const handleView = (row) => { viewData.value = { ...row }; viewVisible.value = true }

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const res = isEdit.value ? await updateMedicalRecord(form.value) : await saveMedicalRecord(form.value)
      if (res.code === 200) { ElMessage.success(isEdit.value ? '修改成功' : '新增成功'); dialogVisible.value = false; loadData() }
      else ElMessage.error(res.message)
    } finally { submitLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该病历？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteMedicalRecord(row.id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.message)
  }).catch(() => {})
}

onMounted(() => loadData())
</script>
