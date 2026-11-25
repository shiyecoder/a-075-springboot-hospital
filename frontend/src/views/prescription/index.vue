<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="患者姓名">
          <el-input v-model="queryParams.patientName" placeholder="患者姓名" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable>
            <el-option label="待发药" :value="0" />
            <el-option label="已发药" :value="1" />
            <el-option label="已取消" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="resetQuery" :icon="Refresh">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleAdd" :icon="Plus">新增处方</el-button>
    </div>
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="prescriptionNo" label="处方编号" />
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column prop="doctorName" label="开方医生" />
        <el-table-column prop="totalAmount" label="总金额(元)" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'warning' : row.status === 1 ? 'success' : 'info'">
              {{ row.status === 0 ? '待发药' : row.status === 1 ? '已发药' : '已取消' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" fixed="right" min-width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="success" link @click="handleDispense(row)" v-if="row.status === 0">发药</el-button>
            <el-button type="warning" link @click="handleCancel(row)" v-if="row.status === 0">取消</el-button>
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

    <!-- 新增处方 -->
    <el-dialog v-model="dialogVisible" title="新增处方" width="850px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="患者" prop="patientId">
              <el-select v-model="form.patientId" placeholder="搜索患者" filterable remote :remote-method="searchPatient" :loading="patientLoading" style="width:100%">
                <el-option v-for="p in patientList" :key="p.id" :label="p.name + ' - ' + p.phone" :value="p.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="诊断">
              <el-input v-model="form.diagnosis" placeholder="诊断信息" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">药品明细</el-divider>
        <el-table :data="form.details" border size="small">
          <el-table-column label="药品" min-width="200">
            <template #default="{ row }">
              <el-select v-model="row.drugId" placeholder="选择药品" filterable @change="onDrugChange(row)" style="width:100%">
                <el-option
                  v-for="d in drugList"
                  :key="d.id"
                  :label="d.name + '(' + (d.specification || d.spec || '-') + ')'"
                  :value="d.id"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="单价(元)" min-width="100">
            <template #default="{ row }">{{ row.unitPrice ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="数量" min-width="120">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" size="small" @change="calcAmount(row)" />
            </template>
          </el-table-column>
          <el-table-column label="小计(元)" min-width="100">
            <template #default="{ row }">{{ row.amount || 0 }}</template>
          </el-table-column>
          <el-table-column label="用法">
            <template #default="{ row }">
              <el-input v-model="row.dosage" size="small" placeholder="用法" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="70">
            <template #default="{ $index }">
              <el-button type="danger" link @click="form.details.splice($index, 1)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-button type="primary" link @click="addDetail" style="margin-top:10px">+ 添加药品</el-button>
        <div style="text-align:right;margin-top:10px;font-size:16px;font-weight:600">
          合计：¥{{ totalAmount }}
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情 -->
    <el-dialog v-model="viewVisible" title="处方详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="处方编号">{{ viewData.prescriptionNo }}</el-descriptions-item>
        <el-descriptions-item label="患者姓名">{{ viewData.patientName }}</el-descriptions-item>
        <el-descriptions-item label="开方医生">{{ viewData.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="诊断">{{ viewData.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ viewData.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="viewData.status === 0 ? 'warning' : viewData.status === 1 ? 'success' : 'info'">
            {{ viewData.status === 0 ? '待发药' : viewData.status === 1 ? '已发药' : '已取消' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <el-table :data="viewData.details || []" border size="small" style="margin-top:15px">
        <el-table-column prop="drugName" label="药品名称" />
        <el-table-column prop="specification" label="规格" />
        <el-table-column prop="unitPrice" label="单价(元)" />
        <el-table-column prop="quantity" label="数量" />
        <el-table-column prop="amount" label="小计(元)" />
        <el-table-column prop="dosage" label="用法" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPrescriptionPage, savePrescription, dispensePrescription, cancelPrescription, deletePrescription, getPatientPage, getDrugList } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const patientLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const viewVisible = ref(false)
const viewData = ref({})
const formRef = ref(null)
const patientList = ref([])
const drugList = ref([])

const queryParams = ref({ pageNum: 1, pageSize: 10, patientName: '', status: '' })
const form = ref({ details: [] })
const rules = {
  patientId: [{ required: true, message: '请选择患者', trigger: 'change' }]
}

const totalAmount = computed(() => {
  return (form.value.details || []).reduce((s, d) => s + (d.amount || 0), 0).toFixed(2)
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPrescriptionPage(queryParams.value)
    if (res.code === 200) { tableData.value = res.data.records || []; total.value = res.data.total || 0 }
  } finally { loading.value = false }
}

const loadDrugs = async () => {
  const res = await getDrugList()
  if (res.code === 200) drugList.value = res.data || []
}

const searchPatient = async (query) => {
  if (!query) return
  patientLoading.value = true
  try {
    const res = await getPatientPage({ pageNum: 1, pageSize: 20, name: query })
    if (res.code === 200) patientList.value = res.data.records || []
  } finally { patientLoading.value = false }
}

const onDrugChange = (row) => {
  const drug = drugList.value.find(d => d.id === row.drugId)
  if (drug) {
    row.drugName = drug.name
    row.unitPrice = Number(drug.sellingPrice ?? drug.retailPrice ?? drug.price ?? 0)
    row.specification = drug.specification || drug.spec || ''
    calcAmount(row)
  }
}

const calcAmount = (row) => { row.amount = Number(((row.unitPrice || 0) * (row.quantity || 0)).toFixed(2)) }

const addDetail = () => {
  form.value.details.push({ drugId: '', drugName: '', specification: '', unitPrice: 0, quantity: 1, amount: 0, dosage: '' })
}

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, patientName: '', status: '' }; loadData() }

const handleAdd = () => { form.value = { details: [{ drugId: '', drugName: '', specification: '', unitPrice: 0, quantity: 1, amount: 0, dosage: '' }] }; dialogVisible.value = true }
const handleView = (row) => { viewData.value = { ...row }; viewVisible.value = true }

const handleSubmit = () => {
  if (!form.value.details || form.value.details.length === 0) {
    ElMessage.warning('请添加至少一种药品')
    return
  }
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const res = await savePrescription(form.value)
      if (res.code === 200) { ElMessage.success('开方成功'); dialogVisible.value = false; loadData() }
      else ElMessage.error(res.message)
    } finally { submitLoading.value = false }
  })
}

const handleDispense = (row) => {
  ElMessageBox.confirm('确定发药？库存将相应扣减', '提示', { type: 'warning' }).then(async () => {
    const res = await dispensePrescription(row.id)
    if (res.code === 200) { ElMessage.success('发药成功'); loadData() }
    else ElMessage.error(res.message)
  }).catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定取消该处方？', '提示', { type: 'warning' }).then(async () => {
    const res = await cancelPrescription(row.id)
    if (res.code === 200) { ElMessage.success('已取消'); loadData() }
    else ElMessage.error(res.message)
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该处方？', '提示', { type: 'warning' }).then(async () => {
    const res = await deletePrescription(row.id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.message)
  }).catch(() => {})
}

onMounted(() => { loadData(); loadDrugs() })
</script>
