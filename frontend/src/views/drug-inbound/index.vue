<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="药品名称">
          <el-input v-model="queryParams.drugName" placeholder="药品名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="resetQuery" :icon="Refresh">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleAdd" :icon="Plus">药品入库</el-button>
    </div>
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="inboundNo" label="入库单号" />
        <el-table-column prop="drugName" label="药品名称" />
        <el-table-column prop="quantity" label="入库数量" />
        <el-table-column prop="unitPrice" label="进价(元)" />
        <el-table-column prop="totalAmount" label="总金额(元)" />
        <el-table-column prop="supplier" label="供应商" show-overflow-tooltip />
        <el-table-column prop="operatorName" label="经办人" />
        <el-table-column prop="createTime" label="入库时间" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData" @current-change="loadData" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="药品入库" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="药品" prop="drugId">
          <el-select v-model="form.drugId" placeholder="选择药品" filterable style="width:100%" @change="onDrugChange">
            <el-option
              v-for="d in drugList"
              :key="d.id"
              :label="d.name + '(' + (d.specification || d.spec || '-') + ')'"
              :value="d.id"
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入库数量" prop="quantity">
              <el-input-number v-model="form.quantity" :min="1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="进价" prop="unitPrice">
              <el-input-number v-model="form.unitPrice" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="供应商">
          <el-input v-model="form.supplier" placeholder="供应商名称" />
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getDrugInboundPage, drugInbound, getDrugList } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const drugList = ref([])

const queryParams = ref({ pageNum: 1, pageSize: 10, drugName: '' })
const form = ref({})
const rules = {
  drugId: [{ required: true, message: '请选择药品', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  unitPrice: [{ required: true, message: '请输入进价', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getDrugInboundPage(queryParams.value)
    if (res.code === 200) { tableData.value = res.data.records || []; total.value = res.data.total || 0 }
  } finally { loading.value = false }
}

const loadDrugs = async () => {
  const res = await getDrugList()
  if (res.code === 200) drugList.value = res.data || []
}

const onDrugChange = () => {
  const drug = drugList.value.find(d => d.id === form.value.drugId)
  if (drug) form.value.unitPrice = drug.purchasePrice
}

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, drugName: '' }; loadData() }
const handleAdd = () => { form.value = { quantity: 1, unitPrice: 0 }; dialogVisible.value = true }

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const res = await drugInbound(form.value)
      if (res.code === 200) { ElMessage.success('入库成功'); dialogVisible.value = false; loadData() }
      else ElMessage.error(res.message)
    } finally { submitLoading.value = false }
  })
}

onMounted(() => { loadData(); loadDrugs() })
</script>
