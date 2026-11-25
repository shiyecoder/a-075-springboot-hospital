<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="操作人">
          <el-input v-model="queryParams.username" placeholder="操作人" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="操作模块">
          <el-input v-model="queryParams.operation" placeholder="操作模块" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="resetQuery" :icon="Refresh">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="danger" @click="handleClear" :icon="Delete">清空日志</el-button>
    </div>
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="username" label="操作人" />
        <el-table-column prop="operation" label="操作模块" />
        <el-table-column prop="method" label="操作类型" />
        <el-table-column prop="ip" label="IP地址" />
        <el-table-column prop="params" label="详情" show-overflow-tooltip />
        <el-table-column prop="createTime" label="操作时间" />
        <el-table-column label="操作" fixed="right" min-width="80">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]" :total="total" layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData" @current-change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Refresh, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getLogPage, deleteLog, clearLogs } from '@/api'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = ref({ pageNum: 1, pageSize: 10, username: '', operation: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getLogPage(queryParams.value)
    if (res.code === 200) { tableData.value = res.data.records || []; total.value = res.data.total || 0 }
  } finally { loading.value = false }
}

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, username: '', operation: '' }; loadData() }

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该日志？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteLog(row.id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.message)
  }).catch(() => {})
}

const handleClear = () => {
  ElMessageBox.confirm('确定清空所有日志？此操作不可恢复！', '警告', { type: 'error' }).then(async () => {
    const res = await clearLogs()
    if (res.code === 200) { ElMessage.success('已清空'); loadData() }
    else ElMessage.error(res.message)
  }).catch(() => {})
}

onMounted(() => loadData())
</script>
