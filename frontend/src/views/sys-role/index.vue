<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true">
        <el-form-item>
          <el-button type="primary" @click="handleAdd" :icon="Plus">新增角色</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="code" label="角色编码" />
        <el-table-column prop="name" label="角色名称" />
        <el-table-column prop="description" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" fixed="right" min-width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handlePermission(row)">分配权限</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="form.code" placeholder="如：admin、doctor" />
        </el-form-item>
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="form.name" placeholder="角色名称" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配权限 -->
    <el-dialog v-model="permVisible" title="分配菜单权限" width="500px">
      <el-tree
        ref="treeRef"
        :data="menuTree"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedKeys"
        :props="{ label: 'name', children: 'children' }"
      />
      <template #footer>
        <el-button @click="permVisible = false">取消</el-button>
        <el-button type="primary" :loading="permLoading" @click="savePerm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRolePage, saveRole, updateRole, deleteRole, getRoleMenus, assignMenus, getMenuList } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const permLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const permVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const treeRef = ref(null)
const menuTree = ref([])
const checkedKeys = ref([])
const currentRoleId = ref(null)

const queryParams = ref({ pageNum: 1, pageSize: 10 })
const form = ref({})
const rules = {
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRolePage(queryParams.value)
    if (res.code === 200) { tableData.value = res.data.records || []; total.value = res.data.total || 0 }
  } finally { loading.value = false }
}

const handleAdd = () => { isEdit.value = false; form.value = {}; dialogVisible.value = true }
const handleEdit = (row) => {
  isEdit.value = true
  form.value = {
    ...row,
    code: row.code || row.roleCode || '',
    name: row.name || row.roleName || '',
    description: row.description || row.remark || ''
  }
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const res = isEdit.value ? await updateRole(form.value) : await saveRole(form.value)
      if (res.code === 200) { ElMessage.success(isEdit.value ? '修改成功' : '新增成功'); dialogVisible.value = false; loadData() }
      else ElMessage.error(res.message)
    } finally { submitLoading.value = false }
  })
}

const handlePermission = async (row) => {
  currentRoleId.value = row.id
  const [menuRes, roleMenuRes] = await Promise.all([getMenuList(), getRoleMenus(row.id)])
  if (menuRes.code === 200) menuTree.value = buildTree(menuRes.data || [])
  if (roleMenuRes.code === 200) checkedKeys.value = roleMenuRes.data || []
  permVisible.value = true
}

const buildTree = (list) => {
  const map = {}
  const roots = []
  list.forEach(item => { map[item.id] = { ...item, children: [] } })
  list.forEach(item => {
    if (item.parentId && map[item.parentId]) map[item.parentId].children.push(map[item.id])
    else roots.push(map[item.id])
  })
  return roots
}

const savePerm = async () => {
  permLoading.value = true
  try {
    const checked = treeRef.value.getCheckedKeys()
    const halfChecked = treeRef.value.getHalfCheckedKeys()
    const menuIds = [...checked, ...halfChecked]
    const res = await assignMenus(currentRoleId.value, menuIds)
    if (res.code === 200) { ElMessage.success('分配成功'); permVisible.value = false }
    else ElMessage.error(res.message)
  } finally { permLoading.value = false }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该角色？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteRole(row.id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadData() }
    else ElMessage.error(res.message)
  }).catch(() => {})
}

onMounted(() => loadData())
</script>
