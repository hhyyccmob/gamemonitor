<template>
  <div ref="chartEl" class="base-chart" :style="{ height }"></div>
</template>

<script setup>
import * as echarts from 'echarts'
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'

const props = defineProps({
  option: {
    type: Object,
    required: true
  },
  height: {
    type: String,
    default: '320px'
  }
})

const chartEl = ref(null)
let chart = null

const resizeHandler = () => chart && chart.resize()

const render = () => {
  if (!chartEl.value) return
  if (!chart) {
    chart = echarts.init(chartEl.value)
    window.addEventListener('resize', resizeHandler)
  }
  chart.setOption(props.option, true)
}

onMounted(() => render())
onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeHandler)
  if (chart) {
    chart.dispose()
    chart = null
  }
})

watch(() => props.option, render, { deep: true })
</script>

<style scoped>
.base-chart {
  width: 100%;
}
</style>
