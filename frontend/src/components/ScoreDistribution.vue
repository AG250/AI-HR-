<template>
  <div class="score-distribution">
    <div class="chart-header">
      <h3 class="section-title">分数分布</h3>
    </div>
    <div ref="chartRef" class="chart-container"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'
import type { InterviewReportResponse } from '../types'

interface Props {
  scoreSummary: InterviewReportResponse['score_summary']
}

const props = defineProps<Props>()
const chartRef = ref<HTMLDivElement>()
let chartInstance: echarts.ECharts | null = null

const distributionData = computed(() => {
  // 核心修复：如果 score_distribution 是 null，则默认为空对象 {}
  const dist = props.scoreSummary?.score_distribution || {}
  
  const data = []
  for (let i = 0; i <= 10; i++) {
    const key = i.toString()
    data.push({
      score: i,
      // 现在的 dist 至少是个对象，dist[key] 不会再报错了
      count: dist[key] || 0
    })
  }
  return data
})

const initChart = () => {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      borderWidth: 1,
      textStyle: {
        color: '#1f2937'
      },
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: distributionData.value.map(d => d.score),
      axisLine: {
        lineStyle: {
          color: '#e5e7eb'
        }
      },
      axisLabel: {
        color: '#6b7280',
        fontSize: 12
      },
      axisTick: {
        alignWithLabel: true
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      axisTick: {
        show: false
      },
      axisLabel: {
        color: '#6b7280',
        fontSize: 12
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(107, 114, 128, 0.1)',
          type: 'dashed'
        }
      }
    },
    series: [
      {
        type: 'bar',
        data: distributionData.value.map(d => d.count),
        barWidth: '60%',
        itemStyle: {
          color: (params: any) => {
            const score = params.dataIndex
            if (score >= 8) {
              return new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#10b981' },
                { offset: 1, color: '#34d399' }
              ])
            } else if (score >= 6) {
              return new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#f59e0b' },
                { offset: 1, color: '#fbbf24' }
              ])
            } else {
              return new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#ef4444' },
                { offset: 1, color: '#f87171' }
              ])
            }
          },
          borderRadius: [4, 4, 0, 0]
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(0, 0, 0, 0.2)'
          }
        },
        label: {
          show: true,
          position: 'top',
          color: '#6b7280',
          fontSize: 11,
          formatter: (params: any) => {
            return params.value > 0 ? params.value : ''
          }
        }
      }
    ]
  }

  chartInstance.setOption(option)
}

const updateChart = () => {
  if (!chartInstance) return

  chartInstance.setOption({
    xAxis: {
      data: distributionData.value.map(d => d.score)
    },
    series: [
      {
        data: distributionData.value.map(d => d.count)
      }
    ]
  })
}

onMounted(() => {
  initChart()
  window.addEventListener('resize', handleResize)
})

watch(() => props.scoreSummary, () => {
  updateChart()
}, { deep: true })

const handleResize = () => {
  chartInstance?.resize()
}

import { onUnmounted } from 'vue'

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style scoped>
.score-distribution {
  background: var(--bg-secondary);
  border-radius: var(--radius-2xl);
  padding: 2rem;
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-light);
}

.chart-header {
  margin-bottom: 1.5rem;
}

.section-title {
  font-size: 1.25rem;
  font-weight: 700;
  margin: 0;
  color: var(--text-primary);
}

.chart-container {
  width: 100%;
  height: 350px;
}

@media (max-width: 768px) {
  .chart-container {
    height: 280px;
  }
}
</style>
