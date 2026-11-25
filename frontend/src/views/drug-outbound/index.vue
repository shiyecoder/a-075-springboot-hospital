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
    </div>
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="outboundNo" label="出库单号" />
        <el-table-column prop="drugName" label="药品名称" />
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column prop="quantity" label="出库数量" />
        <el-table-column label="出库类型">
          <template #default="{ row }">
            <el-tag :type="row.prescriptionId ? 'success' : 'warning'">{{ row.prescriptionId ? '处方发药' : '其他' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="关联单号">
          <template #default="{ row }">{{ row.prescriptionId ? `处方#${row.prescriptionId}` : '-' }}</template>
        </el-table-column>
        <el-table-column prop="operatorName" label="经办人" />
        <el-table-column prop="createTime" label="出库时间" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData" @current-change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getDrugOutboundPage } from '@/api'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = ref({ pageNum: 1, pageSize: 10, drugName: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getDrugOutboundPage(queryParams.value)
    if (res.code === 200) { tableData.value = res.data.records || []; total.value = res.data.total || 0 }
  } finally { loading.value = false }
}

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, drugName: '' }; loadData() }

onMounted(() => loadData())
</script>
