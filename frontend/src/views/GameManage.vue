<template>
  <div class="gm-page">
    <!-- 搜索栏 -->
    <div class="gm-card search-bar">
      <el-input v-model="query.name" placeholder="游戏名称" clearable style="width: 200px" @keyup.enter="handleSearch" @clear="handleSearch" />
      <el-select v-model="query.type" placeholder="游戏类型" clearable style="width: 160px" @change="handleSearch">
        <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
      </el-select>
      <el-select v-model="query.status" placeholder="上线状态" clearable style="width: 160px" @change="handleSearch">
        <el-option v-for="s in statusOptions" :key="s" :label="s" :value="s" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增游戏</el-button>
    </div>

    <!-- 表格 -->
    <div class="gm-card">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="游戏名称" min-width="140" />
        <el-table-column prop="type" label="游戏类型" width="140">
          <template #default="{ row }">
            <el-tag size="small" effect="dark" type="info">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="上线状态" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="statusType(row.status)" effect="dark">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @change="loadList"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑游戏' : '新增游戏'" width="440px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="游戏名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入游戏名称" />
        </el-form-item>
        <el-form-item label="游戏类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择游戏类型" style="width: 100%" allow-create filterable>
            <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="上线状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio-button v-for="s in statusOptions" :key="s" :value="s">{{ s }}</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { createGameApi, deleteGameApi, getGamesApi, updateGameApi } from '@/api/game'

const typeOptions = ['MOBA', '射击', '角色扮演', '休闲竞技', '回合制', '策略', '卡牌', '竞速']
const statusOptions = ['已上线', '内测', '已停运']

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({
  page: 1,
  size: 10,
  name: '',
  type: '',
  status: ''
})

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, name: '', type: '', status: '已上线' })

const rules = {
  name: [{ required: true, message: '请输入游戏名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择游戏类型', trigger: 'change' }]
}

const statusType = (s) => (s === '已上线' ? 'success' : s === '内测' ? 'warning' : 'danger')

const loadList = async () => {
  loading.value = true
  try {
    const data = await getGamesApi({
      page: query.page,
      size: query.size,
      name: query.name || undefined,
      type: query.type || undefined,
      status: query.status || undefined
    })
    list.value = data.records
    total.value = Number(data.total)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  loadList()
}

const handleReset = () => {
  query.name = ''
  query.type = ''
  query.status = ''
  handleSearch()
}

const openDialog = (row) => {
  if (row) {
    Object.assign(form, row)
  } else {
    Object.assign(form, { id: null, name: '', type: '', status: '已上线' })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await updateGameApi(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await createGameApi(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定要删除游戏「${row.name}」吗? 其关联的运营数据将一并删除。`, '删除确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await deleteGameApi(row.id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.spacer {
  flex: 1;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
