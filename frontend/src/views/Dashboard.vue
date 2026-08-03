<template>
  <div class="gm-page">
    <!-- 筛选栏 -->
    <div class="filter-bar gm-card">
      <div class="filter-item">
        <span class="filter-label">游戏</span>
        <el-select v-model="query.gameId" placeholder="全部游戏" clearable style="width: 180px" @change="loadAll">
          <el-option v-for="g in games" :key="g.id" :label="g.name" :value="g.id" />
        </el-select>
      </div>
      <div class="filter-item">
        <span class="filter-label">时间范围</span>
        <el-date-picker
          v-model="query.range"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 260px"
          @change="loadAll"
        />
      </div>
      <el-button :icon="Refresh" circle title="刷新" @click="loadAll" />
    </div>

    <!-- KPI 卡片 -->
    <div class="kpi-grid">
      <div v-for="card in kpiCards" :key="card.key" class="kpi-card gm-card gm-anim" :style="{ animationDelay: `${card.delay}s` }">
        <div class="kpi-icon" :style="{ background: card.bg, color: card.color }">
          <el-icon :size="22"><component :is="card.icon" /></el-icon>
        </div>
        <div class="kpi-body">
          <div class="kpi-label text-secondary">{{ card.label }}</div>
          <div class="kpi-value gm-num">{{ formatNum(card.value) }}</div>
          <div class="kpi-sub text-secondary">{{ card.sub }}</div>
        </div>
        <div class="kpi-glow" :style="{ background: card.color }"></div>
      </div>
    </div>

    <!-- 趋势图 -->
    <div class="chart-row">
      <div class="gm-card chart-card">
        <h3 class="gm-card-title">运营趋势</h3>
        <BaseChart :option="trendOption" height="340px" />
      </div>
    </div>

    <!-- 分布图 -->
    <div class="chart-row chart-row-2">
      <div class="gm-card chart-card">
        <h3 class="gm-card-title">各游戏收入与新增用户对比</h3>
        <BaseChart :option="distOption" height="320px" />
      </div>
      <div class="gm-card chart-card">
        <h3 class="gm-card-title">游戏类型分布</h3>
        <BaseChart :option="typeOption" height="320px" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { Refresh, User, UserFilled, Odometer, Coin, Wallet } from '@element-plus/icons-vue'
import BaseChart from '@/components/BaseChart.vue'
import { getOverviewApi, getTrendApi, getDistributionApi } from '@/api/dashboard'
import { getAllGamesApi } from '@/api/game'

// 查询条件
const games = ref([])
const query = reactive({
  gameId: null,
  range: [defaultStart(), defaultEnd()]
})

function defaultStart() {
  const d = new Date()
  d.setDate(d.getDate() - 29)
  return formatDate(d)
}
function defaultEnd() {
  return formatDate(new Date())
}
function formatDate(d) {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

// 数据
const overview = ref({ userCount: 0, newUserCount: 0, activeUserCount: 0, income: 0, gameCount: 0 })
const trendData = ref([])
const distData = ref([])

const kpiCards = computed(() => [
  {
    key: 'users',
    label: '用户数量',
    value: overview.value.userCount,
    sub: `覆盖 ${overview.value.gameCount} 款游戏`,
    icon: User,
    color: '#22d3ee',
    bg: 'rgba(34, 211, 238, 0.14)',
    delay: 0
  },
  {
    key: 'new',
    label: '新增用户',
    value: overview.value.newUserCount,
    sub: '所选周期累计新增',
    icon: UserFilled,
    color: '#3b82f6',
    bg: 'rgba(59, 130, 246, 0.14)',
    delay: 0.06
  },
  {
    key: 'active',
    label: '活跃人数',
    value: overview.value.activeUserCount,
    sub: '所选周期累计活跃',
    icon: Odometer,
    color: '#8b5cf6',
    bg: 'rgba(139, 92, 246, 0.14)',
    delay: 0.12
  },
  {
    key: 'income',
    label: '收入 (元)',
    value: overview.value.income,
    sub: '所选周期总收入',
    icon: Coin,
    color: '#f59e0b',
    bg: 'rgba(245, 158, 11, 0.14)',
    delay: 0.18
  },
  {
    key: 'games',
    label: '在营游戏',
    value: overview.value.gameCount,
    sub: '平台游戏总数',
    icon: Wallet,
    color: '#34d399',
    bg: 'rgba(52, 211, 153, 0.14)',
    delay: 0.24
  }
])

function formatNum(v) {
  if (v === null || v === undefined) return '0'
  const n = Number(v)
  if (n >= 100000000) return (n / 100000000).toFixed(2) + ' 亿'
  if (n >= 10000) return (n / 10000).toFixed(1) + ' 万'
  return n.toLocaleString()
}

const axisColor = '#64748b'
const splitLine = { lineStyle: { color: 'rgba(148, 163, 184, 0.1)' } }

// 趋势图
const trendOption = computed(() => {
  const dates = trendData.value.map((d) => d.date)
  return {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    legend: { data: ['用户数量', '活跃人数', '收入'], textStyle: { color: '#cbd5e1' }, top: 0 },
    grid: { left: 50, right: 60, top: 40, bottom: 30 },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: axisColor } },
      axisLabel: { color: '#94a3b8' }
    },
    yAxis: [
      {
        type: 'value',
        name: '人数',
        nameTextStyle: { color: '#94a3b8' },
        axisLabel: { color: '#94a3b8' },
        splitLine
      },
      {
        type: 'value',
        name: '收入(元)',
        nameTextStyle: { color: '#94a3b8' },
        axisLabel: { color: '#94a3b8' },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '用户数量',
        type: 'line',
        smooth: true,
        symbol: 'none',
        data: trendData.value.map((d) => d.user_count),
        lineStyle: { width: 3, color: '#22d3ee' },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(34, 211, 238, 0.35)' },
              { offset: 1, color: 'rgba(34, 211, 238, 0.02)' }
            ]
          }
        }
      },
      {
        name: '活跃人数',
        type: 'line',
        smooth: true,
        symbol: 'none',
        data: trendData.value.map((d) => d.active_user_count),
        lineStyle: { width: 2.5, color: '#8b5cf6' },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(139, 92, 246, 0.3)' },
              { offset: 1, color: 'rgba(139, 92, 246, 0.02)' }
            ]
          }
        }
      },
      {
        name: '收入',
        type: 'bar',
        yAxisIndex: 1,
        barWidth: 8,
        data: trendData.value.map((d) => d.income),
        itemStyle: {
          borderRadius: [4, 4, 0, 0],
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#f59e0b' },
              { offset: 1, color: 'rgba(245, 158, 11, 0.2)' }
            ]
          }
        }
      }
    ]
  }
})

// 各游戏分布图
const distOption = computed(() => {
  const names = distData.value.map((d) => d.game_name)
  return {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    legend: { data: ['收入(元)', '新增用户'], textStyle: { color: '#cbd5e1' }, top: 0 },
    grid: { left: 50, right: 60, top: 40, bottom: 30 },
    xAxis: {
      type: 'category',
      data: names,
      axisLine: { lineStyle: { color: axisColor } },
      axisLabel: { color: '#94a3b8', interval: 0 }
    },
    yAxis: [
      {
        type: 'value',
        name: '收入(元)',
        nameTextStyle: { color: '#94a3b8' },
        axisLabel: { color: '#94a3b8' },
        splitLine
      },
      {
        type: 'value',
        name: '新增用户',
        nameTextStyle: { color: '#94a3b8' },
        axisLabel: { color: '#94a3b8' },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '收入(元)',
        type: 'bar',
        barWidth: 28,
        data: distData.value.map((d) => d.income),
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#22d3ee' },
              { offset: 1, color: 'rgba(34, 211, 238, 0.15)' }
            ]
          }
        }
      },
      {
        name: '新增用户',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        symbolSize: 7,
        data: distData.value.map((d) => d.new_user_count),
        lineStyle: { width: 2.5, color: '#3b82f6' },
        itemStyle: { color: '#3b82f6' }
      }
    ]
  }
})

// 类型分布饼图
const typeOption = computed(() => {
  const countMap = {}
  games.value.forEach((g) => {
    countMap[g.type] = (countMap[g.type] || 0) + 1
  })
  const data = Object.entries(countMap).map(([name, value]) => ({ name, value }))
  const colors = ['#22d3ee', '#3b82f6', '#8b5cf6', '#f59e0b', '#34d399', '#f87171']
  return {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'item', formatter: '{b}: {c} 款 ({d}%)' },
    legend: { bottom: 0, textStyle: { color: '#94a3b8' } },
    color: colors,
    series: [
      {
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['50%', '44%'],
        itemStyle: { borderRadius: 6, borderColor: '#0f172a', borderWidth: 2 },
        label: { color: '#cbd5e1' },
        data
      }
    ]
  }
})

// 数据加载
const params = () => {
  const p = {}
  if (query.gameId) p.gameId = query.gameId
  if (query.range && query.range.length === 2) {
    p.start = query.range[0]
    p.end = query.range[1]
  }
  return p
}

const loadAll = async () => {
  const [ov, trend, dist] = await Promise.all([
    getOverviewApi(params()),
    getTrendApi(params()),
    getDistributionApi(params())
  ])
  overview.value = ov
  trendData.value = trend
  distData.value = dist
}

onMounted(async () => {
  games.value = await getAllGamesApi()
  await loadAll()
})
</script>

<style scoped>
.filter-bar {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 14px 20px;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-label {
  color: var(--gm-text-secondary);
  font-size: 13px;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.kpi-card {
  display: flex;
  align-items: center;
  gap: 16px;
  overflow: hidden;
}

.kpi-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.kpi-body {
  flex: 1;
  min-width: 0;
}

.kpi-label {
  font-size: 13px;
}

.kpi-value {
  font-size: 24px;
  color: var(--gm-text);
  margin: 4px 0;
  white-space: nowrap;
}

.kpi-sub {
  font-size: 12px;
}

.kpi-glow {
  position: absolute;
  right: -30px;
  top: -30px;
  width: 90px;
  height: 90px;
  border-radius: 50%;
  filter: blur(40px);
  opacity: 0.12;
}

.chart-row {
  display: flex;
  gap: 16px;
}

.chart-row-2 {
  grid-template-columns: 1.2fr 1fr;
}

.chart-card {
  flex: 1;
}

@media (max-width: 1200px) {
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .chart-row-2 {
    flex-direction: column;
  }
}
</style>
