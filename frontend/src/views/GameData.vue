<template>
  <div class="gm-page">
    <!-- 筛选栏 -->
    <div class="gm-card search-bar">
      <el-select v-model="query.gameId" placeholder="全部游戏" clearable style="width: 180px" @change="handleSearch">
        <el-option v-for="g in games" :key="g.id" :label="g.name" :value="g.id" />
      </el-select>
      <el-date-picker
        v-model="query.range"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
        style="width: 260px"
        @change="handleSearch"
      />
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">录入数据</el-button>
    </div>

    <!-- 表格 -->
    <div class="gm-card">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="gameName" label="游戏" min-width="120" />
        <el-table-column prop="date" label="日期" width="130" />
        <el-table-column prop="userCount" label="用户数量" width="120" align="right">
          <template #default="{ row }">{{ row.userCount?.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="newUserCount" label="新增用户" width="120" align="right">
          <template #default="{ row }">{{ row.newUserCount?.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="activeUserCount" label="活跃人数" width="120" align="right">
          <template #default="{ row }">{{ row.activeUserCount?.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="income" label="收入(元)" min-width="130" align="right">
          <template #default="{ row }">
            <span class="gm-num income">{{ Number(row.income).toLocaleString() }}</span>
          </template>
        </el-table-column>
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

    <!-- 录入/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑数据' : '录入运营数据'" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="游戏" prop="gameId">
          <el-select v-model="form.gameId" placeholder="请选择游戏" style="width: 100%">
            <el-option v-for="g in games" :key="g.id" :label="g.name" :value="g.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="统计日期" prop="date">
          <el-date-picker v-model="form.date" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="用户数量" prop="userCount">
          <el-input-number v-model="form.userCount" :min="0" :step="1000" style="width: 100%" controls-position="right" />
        </el-form-item>
        <el-form-item label="新增用户" prop="newUserCount">
          <el-input-number v-model="form.newUserCount" :min="0" :step="100" style="width: 100%" controls-position="right" />
        </el-form-item>
        <el-form-item label="活跃人数" prop="activeUserCount">
          <el-input-number v-model="form.activeUserCount" :min="0" :step="500" style="width: 100%" controls-position="right" />
        </el-form-item>
        <el-form-item label="收入(元)" prop="income">
          <el-input-number v-model="form.income" :min="0" :step="1000" :precision="2" style="width: 100%" controls-position="right" />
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
import { createGameDataApi, deleteGameDataApi, getGameDataApi, updateGameDataApi } from '@/api/gameData'
import { getAllGamesApi } from '@/api/game'

const games = ref([])
const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({
  page: 1,
  size: 10,
  gameId: null,
  range: null
})

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null,
  gameId: null,
  date: '',
  userCount: 0,
  newUserCount: 0,
  activeUserCount: 0,
  income: 0
})

const rules = {
  gameId: [{ required: true, message: '请选择游戏', trigger: 'change' }],
  date: [{ required: true, message: '请选择统计日期', trigger: 'change' }]
}

const loadList = async () => {
  loading.value = true
  try {
    const data = await getGameDataApi({
      page: query.page,
      size: query.size,
      gameId: query.gameId || undefined,
      start: query.range?.[0] || undefined,
      end: query.range?.[1] || undefined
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
  query.gameId = null
  query.range = null
  handleSearch()
}

const openDialog = (row) => {
  if (row) {
    Object.assign(form, row)
  } else {
    Object.assign(form, { id: null, gameId: null, date: '', userCount: 0, newUserCount: 0, activeUserCount: 0, income: 0 })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await updateGameDataApi(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await createGameDataApi(form)
      ElMessage.success('录入成功')
    }
    dialogVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除 ${row.gameName} ${row.date} 的运营数据吗?`, '删除确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await deleteGameDataApi(row.id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(async () => {
  games.value = await getAllGamesApi()
  loadList()
})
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

.income {
  color: #f59e0b;
}
</style>
