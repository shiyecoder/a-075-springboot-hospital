<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="患者姓名">
          <el-input v-model="queryParams.patientName" placeholder="患者姓名" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable>
            <el-option label="待收费" :value="0" />
            <el-option label="已收费" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="resetQuery" :icon="Refresh">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleAdd" :icon="Plus">新增收费</el-button>
    </div>
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="billNo" label="账单编号" />
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column prop="totalAmount" label="总金额(元)" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'warning' : 'success'">{{ row.status === 0 ? '待收费' : '已收费' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payType" label="支付方式">
          <template #default="{ row }">{{ row.payType === 1 ? '现金' : row.payType === 2 ? '微信' : row.payType === 3 ? '支付宝' : row.payType === 4 ? '医保' : '-' }}</template>
        </el-table-column>
        <el-table-column prop="payTime" label="支付时间" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" fixed="right" min-width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="success" link @click="handlePay(row)" v-if="row.status === 0">收费</el-button>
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

    <!-- 新增 -->
    <el-dialog v-model="dialogVisible" title="新增收费" width="800px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="患者" prop="patientId">
          <el-select v-model="form.patientId" placeholder="搜索患者" filterable remote :remote-method="searchPatient" :loading="patientLoading" style="width:100%">
            <el-option v-for="p in patientList" :key="p.id" :label="p.name + ' - ' + p.phone" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-divider content-position="left">收费明细</el-divider>
        <el-table :data="form.details" border size="small">
          <el-table-column label="收费项目" min-width="200">
            <template #default="{ row }">
              <el-input v-model="row.itemName" placeholder="项目名称" />
            </template>
          </el-table-column>
          <el-table-column label="类型" min-width="120">
            <template #default="{ row }">
              <el-select v-model="row.itemType" size="small" style="width:100%">
                <el-option label="挂号费" value="挂号费" />
                <el-option label="检查费" value="检查费" />
                <el-option label="药品费" value="药品费" />
                <el-option label="治疗费" value="治疗费" />
                <el-option label="其他" value="其他" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="单价(元)" min-width="120">
            <template #default="{ row }">
              <el-input-number v-model="row.unitPrice" :min="0" :precision="2" size="small" @change="calcRow(row)" />
            </template>
          </el-table-column>
          <el-table-column label="数量" min-width="100">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" size="small" @change="calcRow(row)" />
            </template>
          </el-table-column>
          <el-table-column label="小计(元)" min-width="100">
            <template #default="{ row }">{{ row.amount || 0 }}</template>
          </el-table-column>
          <el-table-column label="操作" width="70">
            <template #default="{ $index }">
              <el-button type="danger" link @click="form.details.splice($index, 1)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-button type="primary" link @click="addDetail" style="margin-top:10px">+ 添加项目</el-button>
        <div style="text-align:right;margin-top:10px;font-size:16px;font-weight:600">
          合计：¥{{ totalAmount }}
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 收费 -->
    <el-dialog v-model="payVisible" title="收费确认" width="400px">
      <div style="text-align:center;margin-bottom:20px">
        <div style="font-size:14px;color:#718096">应收金额</div>
        <div style="font-size:32px;font-weight:700;color:#E53E3E">¥{{ payData.totalAmount }}</div>
      </div>
      <el-form label-width="80px">
        <el-form-item label="支付方式">
          <el-radio-group v-model="payType">
            <el-radio :label="1">现金</el-radio>
            <el-radio :label="2">微信</el-radio>
            <el-radio :label="3">支付宝</el-radio>
            <el-radio :label="4">医保</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" :loading="payLoading" @click="confirmPay">确认收费</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情 -->
    <el-dialog v-model="viewVisible" title="收费详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="账单编号">{{ viewData.billNo }}</el-descriptions-item>
        <el-descriptions-item label="患者姓名">{{ viewData.patientName }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ viewData.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ viewData.payType === 1 ? '现金' : viewData.payType === 2 ? '微信' : viewData.payType === 3 ? '支付宝' : viewData.payType === 4 ? '医保' : '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="viewData.status === 0 ? 'warning' : 'success'">{{ viewData.status === 0 ? '待收费' : '已收费' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ viewData.payTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="viewData.details || []" border size="small" style="margin-top:15px">
        <el-table-column prop="itemName" label="项目名称" />
        <el-table-column prop="itemType" label="类型" />
        <el-table-column prop="unitPrice" label="单价(元)" />
        <el-table-column prop="quantity" label="数量" />
        <el-table-column prop="amount" label="小计(元)" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBillingPage, saveBilling, payBilling, deleteBilling, getPatientPage } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const payLoading = ref(false)
const patientLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const payVisible = ref(false)
const viewVisible = ref(false)
const viewData = ref({})
const payData = ref({})
const payType = ref(1)
const formRef = ref(null)
const patientList = ref([])

const queryParams = ref({ pageNum: 1, pageSize: 10, patientName: '', status: '' })
const form = ref({ details: [] })
const rules = { patientId: [{ required: true, message: '请选择患者', trigger: 'change' }] }

const totalAmount = computed(() => (form.value.details || []).reduce((s, d) => s + (d.amount || 0), 0).toFixed(2))

const loadData = async () => {
  loading.value = true
  try {
    const res = await getBillingPage(queryParams.value)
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

const calcRow = (row) => { row.amount = Number(((row.unitPrice || 0) * (row.quantity || 0)).toFixed(2)) }
const addDetail = () => { form.value.details.push({ itemName: '', itemType: '检查费', unitPrice: 0, quantity: 1, amount: 0 }) }

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, patientName: '', status: '' }; loadData() }

const handleAdd = () => { form.value = { details: [{ itemName: '', itemType: '检查费', unitPrice: 0, quantity: 1, amount: 0 }] }; dialogVisible.value = true }
const handleView = (row) => { viewData.value = { ...row }; viewVisible.value = true }

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const res = await saveBilling(form.value)
      if (res.code === 200) { ElMessage.success('创建成功'); dialogVisible.value = false; loadData() }
      else ElMessage.error(res.message)
    } finally { submitLoading.value = false }
  })
}

const handlePay = (row) => { payData.value = { ...row }; payType.value = 1; payVisible.value = true }

const confirmPay = async () => {
  payLoading.value = true
  try {
    const res = await payBilling(payData.value.id, payType.value)
    if (res.code === 200) { ElMessage.success('收费成功'); payVisible.value = false; loadData() }
    else ElMessage.error(res.message)
  } finally { payLoading.value = false }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该收费记录？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteBilling(row.id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.message)
  }).catch(() => {})
}

onMounted(() => loadData())
</script>
