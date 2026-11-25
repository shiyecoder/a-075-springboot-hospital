<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="药品名称">
          <el-input v-model="queryParams.name" placeholder="药品名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.category" placeholder="全部" clearable>
            <el-option label="西药" value="西药" />
            <el-option label="中药" value="中药" />
            <el-option label="中成药" value="中成药" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="resetQuery" :icon="Refresh">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleAdd" :icon="Plus">新增药品</el-button>
    </div>
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" />
        <el-table-column label="图片" min-width="80">
          <template #default="{ row }">
            <el-image v-if="row.image" :src="'/api/file/preview/' + row.image" style="width:40px;height:40px" fit="cover" :preview-src-list="['/api/file/preview/' + row.image]" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="药品名称" />
        <el-table-column prop="code" label="药品编码" />
        <el-table-column prop="category" label="分类" />
        <el-table-column prop="specification" label="规格" />
        <el-table-column prop="unit" label="单位" />
        <el-table-column prop="purchasePrice" label="进价(元)" />
        <el-table-column prop="sellingPrice" label="售价(元)" />
        <el-table-column prop="stock" label="库存">
          <template #default="{ row }">
            <span :style="{ color: row.stock < 50 ? '#E53E3E' : row.stock < 100 ? '#D69E2E' : '#38A169', fontWeight: 600 }">{{ row.stock }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="manufacturer" label="生产厂家" show-overflow-tooltip />
        <el-table-column label="操作" fixed="right" min-width="150">
          <template #default="{ row }">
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑药品' : '新增药品'" width="700px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="药品名称" prop="name">
              <el-input v-model="form.name" placeholder="药品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="药品编码" prop="code">
              <el-input v-model="form.code" placeholder="药品编码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="分类" prop="category">
              <el-select v-model="form.category" placeholder="选择分类" style="width:100%">
                <el-option label="西药" value="西药" />
                <el-option label="中药" value="中药" />
                <el-option label="中成药" value="中成药" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="规格" prop="specification">
              <el-input v-model="form.specification" placeholder="如：500mg*20片" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="单位" prop="unit">
              <el-input v-model="form.unit" placeholder="盒/瓶/支" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="进价" prop="purchasePrice">
              <el-input-number v-model="form.purchasePrice" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="售价" prop="sellingPrice">
              <el-input-number v-model="form.sellingPrice" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="药品图片">
          <ImageUpload v-model="form.image" />
        </el-form-item>
        <el-form-item label="生产厂家">
          <el-input v-model="form.manufacturer" placeholder="生产厂家" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.description" type="textarea" :rows="2" />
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
import { getDrugPage, saveDrug, updateDrug, deleteDrug } from '@/api'
import ImageUpload from '@/components/ImageUpload.vue'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const queryParams = ref({ pageNum: 1, pageSize: 10, name: '', category: '' })
const form = ref({})
const rules = {
  name: [{ required: true, message: '请输入药品名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
  sellingPrice: [{ required: true, message: '请输入售价', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getDrugPage(queryParams.value)
    if (res.code === 200) { tableData.value = res.data.records || []; total.value = res.data.total || 0 }
  } finally { loading.value = false }
}

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, name: '', category: '' }; loadData() }

const handleAdd = () => { isEdit.value = false; form.value = { category: '西药', unit: '盒' }; dialogVisible.value = true }
const handleEdit = (row) => {
  isEdit.value = true
  form.value = {
    ...row,
    specification: row.specification || row.spec || '',
    sellingPrice: row.sellingPrice ?? row.retailPrice ?? null,
    description: row.description || row.remark || ''
  }
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const res = isEdit.value ? await updateDrug(form.value) : await saveDrug(form.value)
      if (res.code === 200) { ElMessage.success(isEdit.value ? '修改成功' : '新增成功'); dialogVisible.value = false; loadData() }
      else ElMessage.error(res.message)
    } finally { submitLoading.value = false }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该药品？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteDrug(row.id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.message)
  }).catch(() => {})
}

onMounted(() => loadData())
</script>
