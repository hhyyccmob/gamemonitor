<template>
  <div class="gm-page">
    <div class="gm-card search-bar">
      <span class="text-secondary">后台用户管理</span>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增用户</el-button>
    </div>

    <div class="gm-card">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" min-width="140" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="row.role === 'ADMIN' ? 'warning' : 'success'" effect="dark">
              {{ row.role === 'ADMIN' ? '管理员' : '运营' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" link :icon="Delete" :disabled="row.username === 'admin'" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增用户 -->
    <el-dialog v-model="createVisible" title="新增用户" width="420px" destroy-on-close>
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="createForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="createForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="createForm.role">
            <el-radio-button value="OPERATOR">运营</el-radio-button>
            <el-radio-button value="ADMIN">管理员</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleCreate">保存</el-button>
      </template>
    </el-dialog>

    <!-- 编辑用户 -->
    <el-dialog v-model="editVisible" title="编辑用户" width="420px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="用户名">
          <el-input :model-value="editForm.username" disabled />
        </el-form-item>
        <el-form-item label="角色">
          <el-radio-group v-model="editForm.role">
            <el-radio-button value="OPERATOR">运营</el-radio-button>
            <el-radio-button value="ADMIN">管理员</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="重置密码">
          <el-input v-model="editForm.password" type="password" placeholder="留空则不修改密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { createUserApi, deleteUserApi, getUsersApi, updateUserApi } from '@/api/user'

const loading = ref(false)
const saving = ref(false)
const list = ref([])

const createVisible = ref(false)
const editVisible = ref(false)
const createFormRef = ref(null)
const createForm = reactive({ username: '', password: '', role: 'OPERATOR' })
const editForm = reactive({ id: null, username: '', role: 'OPERATOR', password: '' })

const createRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少 6 位', trigger: 'blur' }]
}

const loadList = async () => {
  loading.value = true
  try {
    list.value = await getUsersApi()
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  createForm.username = ''
  createForm.password = ''
  createForm.role = 'OPERATOR'
  createVisible.value = true
}

const handleCreate = async () => {
  await createFormRef.value.validate()
  saving.value = true
  try {
    await createUserApi({ ...createForm })
    ElMessage.success('新增用户成功')
    createVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

const openEdit = (row) => {
  Object.assign(editForm, { id: row.id, username: row.username, role: row.role, password: '' })
  editVisible.value = true
}

const handleEdit = async () => {
  saving.value = true
  try {
    await updateUserApi(editForm.id, {
      role: editForm.role,
      password: editForm.password || undefined
    })
    ElMessage.success('修改成功')
    editVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定要删除用户「${row.username}」吗?`, '删除确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await deleteUserApi(row.id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.search-bar {
  display: flex;
  align-items: center;
  font-size: 14px;
}

.spacer {
  flex: 1;
}
</style>
