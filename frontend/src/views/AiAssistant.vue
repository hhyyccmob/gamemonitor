<template>
  <div class="gm-page ai-page">
    <div class="ai-main">
      <!-- 分析表单 -->
      <div class="gm-card form-card">
        <h3 class="gm-card-title">分析配置</h3>
        <el-form label-position="top">
          <el-form-item label="选择游戏">
            <el-select v-model="form.gameId" placeholder="请选择要分析的游戏" style="width: 100%">
              <el-option v-for="g in games" :key="g.id" :label="g.name" :value="g.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="form.range"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
          <el-button
            type="primary"
            class="analyze-btn"
            :loading="analyzing"
            :disabled="!form.gameId"
            @click="handleAnalyze"
          >
            <el-icon v-if="!analyzing" style="margin-right: 6px"><MagicStick /></el-icon>
            {{ analyzing ? 'AI 正在分析中...' : '开始 AI 分析' }}
          </el-button>
          <div class="ai-tip text-secondary">
            <el-icon><InfoFilled /></el-icon>
            <span>输入运营数据后，系统将调用 AI 模型生成运营分析报告。未配置 AI 接口时将自动使用内置规则引擎。</span>
          </div>
        </el-form>
      </div>

      <!-- 报告展示 -->
      <div class="gm-card report-card">
        <template v-if="report">
          <div class="report-header">
            <h3 class="gm-card-title">分析报告</h3>
            <el-tag size="small" effect="dark" type="success">已自动保存至历史记录</el-tag>
          </div>
          <pre class="report-content">{{ report.content }}</pre>
        </template>
        <template v-else>
          <el-empty description="选择游戏与时间范围，点击「开始 AI 分析」生成运营分析报告" :image-size="120" />
        </template>
      </div>
    </div>

    <!-- 历史报告 -->
    <div class="gm-card">
      <h3 class="gm-card-title">历史分析报告</h3>
      <el-table :data="reports" v-loading="reportsLoading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="gameName" label="游戏" width="140" />
        <el-table-column prop="createTime" label="生成时间" width="180" />
        <el-table-column label="内容摘要" min-width="280">
          <template #default="{ row }">
            <span class="text-secondary report-snippet">{{ snippet(row.content) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link :icon="View" @click="viewReport(row)">查看</el-button>
            <el-button size="small" type="danger" link :icon="Delete" @click="handleDeleteReport(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MagicStick, InfoFilled, View, Delete } from '@element-plus/icons-vue'
import { analyzeApi, deleteReportApi, getReportsApi } from '@/api/ai'
import { getAllGamesApi } from '@/api/game'

const games = ref([])
const analyzing = ref(false)
const reportsLoading = ref(false)
const report = ref(null)
const reports = ref([])

const form = reactive({
  gameId: null,
  range: null
})

const defaultRange = () => {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 29)
  const fmt = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
  return [fmt(start), fmt(end)]
}
form.range = defaultRange()

const handleAnalyze = async () => {
  if (!form.gameId) return
  analyzing.value = true
  report.value = null
  try {
    const data = await analyzeApi({
      gameId: form.gameId,
      startDate: form.range?.[0] || null,
      endDate: form.range?.[1] || null
    })
    report.value = data
    ElMessage.success('分析报告生成完成')
    loadReports()
  } finally {
    analyzing.value = false
  }
}

const snippet = (content) => {
  const plain = (content || '').replace(/[#*>`\n]/g, ' ').replace(/\s+/g, ' ')
  return plain.length > 60 ? plain.slice(0, 60) + '...' : plain
}

const viewReport = (row) => {
  report.value = row
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const handleDeleteReport = async (row) => {
  await ElMessageBox.confirm('确定要删除该条分析报告吗?', '删除确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await deleteReportApi(row.id)
  ElMessage.success('删除成功')
  loadReports()
}

const loadReports = async () => {
  reportsLoading.value = true
  try {
    reports.value = await getReportsApi()
  } finally {
    reportsLoading.value = false
  }
}

onMounted(async () => {
  games.value = await getAllGamesApi()
  form.gameId = games.value[0]?.id || null
  loadReports()
})
</script>

<style scoped>
.ai-main {
  display: flex;
  gap: 16px;
  align-items: stretch;
}

.form-card {
  width: 320px;
  flex-shrink: 0;
}

.analyze-btn {
  width: 100%;
  height: 42px;
  font-size: 15px;
  background: linear-gradient(90deg, #22d3ee, #3b82f6);
  border: none;
  border-radius: 10px;
  font-weight: 600;
  letter-spacing: 2px;
}
.analyze-btn:hover {
  box-shadow: 0 8px 24px rgba(59, 130, 246, 0.4);
}

.ai-tip {
  display: flex;
  gap: 6px;
  align-items: flex-start;
  font-size: 12px;
  margin-top: 12px;
  line-height: 1.6;
}
.ai-tip .el-icon {
  margin-top: 3px;
  flex-shrink: 0;
}

.report-card {
  flex: 1;
  min-width: 0;
}

.report-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.report-header .gm-card-title {
  margin-bottom: 12px;
}

.report-content {
  margin: 0;
  padding: 16px 18px;
  background: rgba(11, 18, 32, 0.6);
  border: 1px solid var(--gm-card-border);
  border-radius: 10px;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
  font-size: 14px;
  line-height: 1.9;
  color: #cbd5e1;
  max-height: 560px;
  overflow-y: auto;
}

.report-snippet {
  font-size: 13px;
}

@media (max-width: 900px) {
  .ai-main {
    flex-direction: column;
  }
  .form-card {
    width: 100%;
  }
}
</style>
