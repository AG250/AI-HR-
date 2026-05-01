<template>
  <div class="radar-chart">
    <div class="chart-header">
      <h3 class="section-title">能力维度分析</h3>
    </div>
    <div ref="chartRef" class="chart-container"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'
import type { InterviewReportResponse } from '../types'

interface Props {
  scoreSummary: InterviewReportResponse['score_summary']
}

const props = defineProps<Props>()
const chartRef = ref<HTMLDivElement>()
let chartInstance: echarts.ECharts | null = null

const initChart = () => {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      borderWidth: 1,
      textStyle: {
        color: '#1f2937'
      }
    },
    radar: {
      indicator: [
        { name: '项目经验', max: 20 },
        { name: '技能匹配', max: 20 },
        { name: '内容完整', max: 20 },
        { name: '结构清晰', max: 20 },
        { name: '表达专业', max: 20 }
      ],
      shape: 'polygon',
      splitNumber: 5,
      axisName: {
        color: '#6b7280',
        fontSize: 13,
        fontWeight: 500
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(107, 114, 128, 0.2)'
        }
      },
      splitArea: {
        show: true,
        areaStyle: {
          color: ['rgba(59, 130, 246, 0.02)', 'rgba(59, 130, 246, 0.04)', 'rgba(59, 130, 246, 0.06)', 'rgba(59, 130, 246, 0.08)', 'rgba(59, 130, 246, 0.1)']
        }
      },
      axisLine: {
        lineStyle: {
          color: 'rgba(107, 114, 128, 0.3)'
        }
      }
    },
    series: [
      {
        type: 'radar',
        data: [
          {
            value: [
              props.scoreSummary.avg_project_experience,
              props.scoreSummary.avg_skill_match,
              props.scoreSummary.avg_content_completeness,
              props.scoreSummary.avg_structure_clarity,
              props.scoreSummary.avg_expression_professional
            ],
            name: '能力得分',
            areaStyle: {
              color: 'rgba(59, 130, 246, 0.2)'
            },
            lineStyle: {
              color: '#3b82f6',
              width: 2
            },
            itemStyle: {
              color: '#3b82f6',
              borderColor: '#fff',
              borderWidth: 2
            },
            emphasis: {
              lineStyle: {
                width: 3
              },
              areaStyle: {
                color: 'rgba(59, 130, 246, 0.3)'
              }
            }
          }
        ]
      }
    ]
  }

  chartInstance.setOption(option)
}

const updateChart = () => {
  if (!chartInstance) return

  chartInstance.setOption({
    series: [
      {
        type: 'radar',
        data: [
          {
            value: [
              props.scoreSummary.avg_project_experience,
              props.scoreSummary.avg_skill_match,
              props.scoreSummary.avg_content_completeness,
              props.scoreSummary.avg_structure_clarity,
              props.scoreSummary.avg_expression_professional
            ],
            name: '能力得分'
          }
        ]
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
.radar-chart {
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
  height: 400px;
}

@media (max-width: 768px) {
  .chart-container {
    height: 320px;
  }
}
</style>
