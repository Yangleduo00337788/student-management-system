<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { NCard, NGrid, NGi, NIcon, NSpin } from 'naive-ui'
import { SchoolSharp, AnalyticsOutline, BookOutline, TrendingUpOutline, HeartOutline, PeopleOutline, PersonOutline } from '@vicons/ionicons5'
import * as echarts from 'echarts'
import request from '@/utils/request'

const screenRef = ref<HTMLDivElement>()
let resizeTimer: ReturnType<typeof setTimeout>

const studentCount = ref(0)
const teacherCount = ref(0)
const courseCount = ref(0)
const passRate = ref('0%')

const initCharts = (data: any) => {
  const scoreDist = echarts.init(document.getElementById('scoreDistChart'))
  const distMap: Record<string, number> = {}
  ;(data.scoreDistribution || []).forEach((d: any) => { distMap[d.name] = d.value })
  scoreDist.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['优秀', '良好', '中等', '及格', '不及格'], axisLabel: { color: '#aaa' } },
    yAxis: { type: 'value', axisLabel: { color: '#aaa' } },
    series: [{ type: 'bar', data: ['优秀','良好','中等','及格','不及格'].map(k => distMap[k] || 0), itemStyle: { borderRadius: [6, 6, 0, 0], color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#2080F0' }, { offset: 1, color: '#4098F7' }]) } }],
    grid: { top: 30, bottom: 30, left: 50, right: 20 },
  })

  const courseDist = echarts.init(document.getElementById('courseDistChart'))
  courseDist.setOption({
    tooltip: { trigger: 'item' },
    series: [{ type: 'pie', radius: ['45%', '70%'], center: ['50%', '50%'],
      data: data.courseDistribution?.length ? data.courseDistribution.map((d: any) => ({value: d.value, name: d.name})) : [{ value: 0, name: '暂无数据' }],
      label: { color: '#aaa' }, itemStyle: { borderRadius: 4 } }],
  })

  const trendChart = echarts.init(document.getElementById('trendChart'))
  const months = data.trendMonths || ['1月','2月','3月','4月','5月','6月']
  const avgScoresMap: Record<string, number> = {}
  ;(data.avgScores || []).forEach((d: any) => { avgScoresMap[d.m] = d.avg_score })
  const avgData = months.map((_: string, i: number) => avgScoresMap[i + 1] || 0)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['平均分'], textStyle: { color: '#aaa' } },
    xAxis: { type: 'category', data: months, axisLabel: { color: '#aaa' } },
    yAxis: { type: 'value', axisLabel: { color: '#aaa' } },
    series: [
      { name: '平均分', type: 'line', smooth: true, data: avgData, itemStyle: { color: '#2080F0' }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(32, 128, 240, 0.3)' }, { offset: 1, color: 'rgba(32, 128, 240, 0)' }]) } },
    ],
    grid: { top: 40, bottom: 30, left: 50, right: 20 },
  })

  const riskChart = echarts.init(document.getElementById('riskChart'))
  riskChart.setOption({
    tooltip: { trigger: 'item' },
    series: [{
      type: 'gauge', startAngle: 220, endAngle: -40,
      min: 0, max: 100, pointer: { show: true },
      progress: { show: true, width: 12 },
      axisLine: { lineStyle: { width: 12, color: [[0.3, '#18A058'], [0.7, '#F0A020'], [1, '#D03050']] } },
      data: [{ value: Math.min(100, avgData.length ? Math.round(avgData.reduce((a: number, b: number) => a + b, 0) / avgData.length) : 0), name: '健康指数' }],
      detail: { formatter: '{value}分', color: '#fff' },
      title: { color: '#aaa' },
    }],
  })
}

onMounted(async () => {
  try {
    const data: any = await request.get('/user/dashboard/screen')
    studentCount.value = data.studentCount || 0
    teacherCount.value = data.teacherCount || 0
    courseCount.value = data.courseCount || 0
    passRate.value = (data.passRate != null ? data.passRate + '%' : '0%')
    await nextTick()
    setTimeout(() => initCharts(data), 200)
  } catch (_) {
    setTimeout(initCharts, 200, {})
  }
  window.addEventListener('resize', () => {
    clearTimeout(resizeTimer)
    resizeTimer = setTimeout(initCharts, 300)
  })
})

onUnmounted(() => {
  window.removeEventListener('resize', () => {})
})
</script>

<template>
  <div class="data-screen p-6 min-h-screen" ref="screenRef">
    <div class="text-center mb-8">
      <div class="flex items-center justify-center gap-3 mb-2">
        <n-icon size="36" color="#60A5FA"><school-sharp /></n-icon>
        <h1 class="text-3xl font-bold text-white tracking-wider">AI 智慧学生管理系统 · 数据大屏</h1>
      </div>
      <p class="text-blue-300 mt-2 text-lg">{{ new Date().toLocaleString('zh-CN') }}</p>
    </div>

    <div class="grid grid-cols-4 gap-4 mb-6">
      <div class="bg-white/10 backdrop-blur rounded-xl p-4 text-center">
        <n-icon size="28" color="#60A5FA" class="mb-2"><people-outline /></n-icon>
        <div class="text-4xl font-bold text-blue-400">{{ studentCount.toLocaleString() }}</div>
        <div class="text-sm text-gray-400 mt-1">学生总数</div>
      </div>
      <div class="bg-white/10 backdrop-blur rounded-xl p-4 text-center">
        <n-icon size="28" color="#34D399" class="mb-2"><person-outline /></n-icon>
        <div class="text-4xl font-bold text-green-400">{{ teacherCount.toLocaleString() }}</div>
        <div class="text-sm text-gray-400 mt-1">教师总数</div>
      </div>
      <div class="bg-white/10 backdrop-blur rounded-xl p-4 text-center">
        <n-icon size="28" color="#FBBF24" class="mb-2"><book-outline /></n-icon>
        <div class="text-4xl font-bold text-orange-400">{{ courseCount.toLocaleString() }}</div>
        <div class="text-sm text-gray-400 mt-1">课程总数</div>
      </div>
      <div class="bg-white/10 backdrop-blur rounded-xl p-4 text-center">
        <n-icon size="28" color="#F87171" class="mb-2"><trending-up-outline /></n-icon>
        <div class="text-4xl font-bold text-red-400">{{ passRate }}</div>
        <div class="text-sm text-gray-400 mt-1">整体及格率</div>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-6 mb-6">
      <div class="bg-white/5 backdrop-blur rounded-xl p-4 border border-white/10">
        <div class="flex items-center gap-2 text-gray-300 mb-4">
          <n-icon size="20" color="#60A5FA"><analytics-outline /></n-icon>
          <h3>成绩分布</h3>
        </div>
        <div id="scoreDistChart" style="height: 280px"></div>
      </div>
      <div class="bg-white/5 backdrop-blur rounded-xl p-4 border border-white/10">
        <div class="flex items-center gap-2 text-gray-300 mb-4">
          <n-icon size="20" color="#34D399"><book-outline /></n-icon>
          <h3>课程分布</h3>
        </div>
        <div id="courseDistChart" style="height: 280px"></div>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-6">
      <div class="bg-white/5 backdrop-blur rounded-xl p-4 border border-white/10">
        <div class="flex items-center gap-2 text-gray-300 mb-4">
          <n-icon size="20" color="#FBBF24"><trending-up-outline /></n-icon>
          <h3>成绩趋势</h3>
        </div>
        <div id="trendChart" style="height: 280px"></div>
      </div>
      <div class="bg-white/5 backdrop-blur rounded-xl p-4 border border-white/10">
        <div class="flex items-center gap-2 text-gray-300 mb-4">
          <n-icon size="20" color="#F87171"><heart-outline /></n-icon>
          <h3>校园健康指数</h3>
        </div>
        <div id="riskChart" style="height: 280px"></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.data-screen {
  background: linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
}
</style>
