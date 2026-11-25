<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="4" v-for="(item, index) in statCards" :key="index">
        <div class="stat-card" :style="{ borderTopColor: item.color }">
          <div class="stat-icon" :style="{ background: item.color + '15', color: item.color }">
            <el-icon :size="28"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats[item.key] || 0 }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表第一行 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">今日门诊量趋势</div>
          <div ref="chartRef1" class="chart-body"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">科室就诊分布</div>
          <div ref="chartRef2" class="chart-body"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表第二行 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">近7天挂号量趋势</div>
          <div ref="chartRef3" class="chart-body"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">近7天收入趋势</div>
          <div ref="chartRef4" class="chart-body"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表第三行 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">收费方式分布</div>
          <div ref="chartRef5" class="chart-body"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">药品库存预警</div>
          <div ref="chartRef6" class="chart-body"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">月度收入趋势</div>
          <div ref="chartRef7" class="chart-body"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { getDashboardStatistics, getDashboardCharts } from '@/api'
import { User, Tickets, FirstAidKit, Money, DataLine, Document } from '@element-plus/icons-vue'

const stats = ref({})
const chartRef1 = ref(null)
const chartRef2 = ref(null)
const chartRef3 = ref(null)
const chartRef4 = ref(null)
const chartRef5 = ref(null)
const chartRef6 = ref(null)
const chartRef7 = ref(null)

const charts = []

const statCards = [
  { key: 'todayRegistration', label: '今日挂号', icon: 'Tickets', color: '#2B6CB0' },
  { key: 'todayIncome', label: '今日收入(元)', icon: 'Money', color: '#38A169' },
  { key: 'totalPatient', label: '患者总数', icon: 'User', color: '#D69E2E' },
  { key: 'totalDrug', label: '药品种类', icon: 'FirstAidKit', color: '#E53E3E' },
  { key: 'totalDoctor', label: '医生数量', icon: 'User', color: '#805AD5' },
  { key: 'totalDepartment', label: '科室数量', icon: 'DataLine', color: '#319795' }
]

const COLORS = ['#2B6CB0', '#38A169', '#D69E2E', '#E53E3E', '#805AD5', '#319795', '#DD6B20']

const initChart = (domRef, option) => {
  if (!domRef.value) return
  const chart = echarts.init(domRef.value)
  chart.setOption(option)
  charts.push(chart)
}

const toNumber = (v) => {
  const n = Number(v)
  return Number.isFinite(n) ? n : 0
}

const pad = (n) => String(n).padStart(2, '0')

const formatDate = (d) => {
  const dt = new Date(d)
  return `${dt.getFullYear()}-${pad(dt.getMonth() + 1)}-${pad(dt.getDate())}`
}

const getRecentDays = (n) => {
  const res = []
  const now = new Date()
  for (let i = n - 1; i >= 0; i -= 1) {
    const d = new Date(now)
    d.setDate(now.getDate() - i)
    res.push(formatDate(d))
  }
  return res
}

const getRecentMonths = (n) => {
  const res = []
  const now = new Date()
  for (let i = n - 1; i >= 0; i -= 1) {
    const d = new Date(now.getFullYear(), now.getMonth() - i, 1)
    res.push(`${d.getFullYear()}-${pad(d.getMonth() + 1)}`)
  }
  return res
}

const buildSeriesByKeys = (source, keys, valueKey) => {
  const dict = new Map()
  ;(source || []).forEach((item) => {
    const key = String(item?.date ?? item?.month ?? item?.hour ?? '')
    dict.set(key, toNumber(item?.[valueKey]))
  })
  return keys.map((k) => dict.get(String(k)) ?? 0)
}

const getNoDataGraphic = () => ({
  type: 'text',
  left: 'center',
  top: 'middle',
  style: {
    text: '暂无数据',
    fill: '#A0AEC0',
    fontSize: 14
  }
})

const withNoData = (option, hasData) => {
  if (hasData) return option
  return {
    ...option,
    graphic: getNoDataGraphic()
  }
}

const loadData = async () => {
  try {
    const [statsRes, chartsRes] = await Promise.all([
      getDashboardStatistics(),
      getDashboardCharts()
    ])
    if (statsRes.code === 200) {
      const s = statsRes.data || {}
      stats.value = {
        todayRegistration: toNumber(s.todayRegistration),
        todayIncome: toNumber(s.todayIncome),
        totalPatient: toNumber(s.totalPatient ?? s.patientCount),
        totalDrug: toNumber(s.totalDrug ?? s.drugCount),
        totalDoctor: toNumber(s.totalDoctor ?? s.doctorCount),
        totalDepartment: toNumber(s.totalDepartment ?? s.departmentCount)
      }
    }
    if (chartsRes.code === 200) {
      const d = chartsRes.data || {}
      renderCharts(d)
    }
  } catch (e) {
    console.error('加载仪表盘数据失败', e)
  }
}

const renderCharts = (d) => {
  // 1. 今日门诊量趋势 - 折线图
  const hourly = d.todayHourly || []
  const hours = Array.from({ length: 24 }, (_, i) => i)
  const hourlyData = buildSeriesByKeys(hourly, hours, 'count')
  initChart(chartRef1, withNoData({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: hours.map(i => `${pad(i)}:00`), boundaryGap: false },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      data: hourlyData,
      type: 'line',
      smooth: true,
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: 'rgba(43,108,176,0.3)' },
        { offset: 1, color: 'rgba(43,108,176,0.02)' }
      ])},
      lineStyle: { color: '#2B6CB0', width: 2 },
      itemStyle: { color: '#2B6CB0' }
    }]
  }, hourlyData.some(v => v > 0)))

  // 2. 科室就诊分布 - 饼图
  const deptData = d.departmentRegistration || d.departmentDistribution || []
  initChart(chartRef2, withNoData({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { type: 'scroll', bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['35%', '60%'],
      center: ['50%', '45%'],
      data: deptData.map((item, i) => ({
        name: item.name,
        value: toNumber(item.count ?? item.value),
        itemStyle: { color: COLORS[i % COLORS.length] }
      })),
      label: { formatter: '{b}\n{d}%', fontSize: 12 },
      emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.2)' } }
    }]
  }, deptData.length > 0))

  // 3. 近7天挂号量 - 柱状图
  const regDays = d.last7DaysRegistration || []
  const recentDays = getRecentDays(7)
  const regDayData = buildSeriesByKeys(regDays, recentDays, 'count')
  initChart(chartRef3, withNoData({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: recentDays },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      data: regDayData,
      type: 'bar',
      barWidth: '40%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#2B6CB0' },
          { offset: 1, color: '#63B3ED' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  }, regDayData.some(v => v > 0)))

  // 4. 近7天收入趋势 - 折线图
  const incomeDays = d.last7DaysIncome || []
  const incomeDayData = buildSeriesByKeys(incomeDays, recentDays, 'amount')
  initChart(chartRef4, withNoData({
    tooltip: { trigger: 'axis', formatter: '{b}<br/>收入: ¥{c}' },
    grid: { left: 70, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: recentDays, boundaryGap: false },
    yAxis: { type: 'value' },
    series: [{
      data: incomeDayData,
      type: 'line',
      smooth: true,
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: 'rgba(56,161,105,0.3)' },
        { offset: 1, color: 'rgba(56,161,105,0.02)' }
      ])},
      lineStyle: { color: '#38A169', width: 2 },
      itemStyle: { color: '#38A169' }
    }]
  }, incomeDayData.some(v => v > 0)))

  // 5. 收费方式分布 - 饼图
  const payTypes = d.payTypeDistribution || []
  initChart(chartRef5, withNoData({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: '55%',
      center: ['50%', '45%'],
      data: payTypes.map((item, i) => ({
        name: item.name,
        value: toNumber(item.count ?? item.value),
        itemStyle: { color: COLORS[i % COLORS.length] }
      })),
      emphasis: { itemStyle: { shadowBlur: 10 } }
    }]
  }, payTypes.length > 0))

  // 6. 药品库存预警 - 横向柱状图
  const drugWarning = d.drugStockWarning || d.drugWarning || []
  initChart(chartRef6, withNoData({
    tooltip: { trigger: 'axis' },
    grid: { left: 100, right: 30, top: 10, bottom: 20 },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: drugWarning.map(i => i.name), inverse: true },
    series: [{
      data: drugWarning.map(i => ({
        value: i.stock,
        itemStyle: { color: i.stock < 50 ? '#E53E3E' : i.stock < 100 ? '#D69E2E' : '#38A169' }
      })),
      type: 'bar',
      barWidth: '50%',
      label: { show: true, position: 'right' }
    }]
  }, drugWarning.length > 0))

  // 7. 月度收入趋势 - 柱状图
  const monthlyIncome = d.monthlyIncome || []
  const recentMonths = getRecentMonths(6)
  const monthIncomeData = buildSeriesByKeys(monthlyIncome, recentMonths, 'amount')
  initChart(chartRef7, withNoData({
    tooltip: { trigger: 'axis', formatter: '{b}<br/>¥{c}' },
    grid: { left: 60, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: recentMonths },
    yAxis: { type: 'value' },
    series: [{
      data: monthIncomeData,
      type: 'bar',
      barWidth: '50%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#805AD5' },
          { offset: 1, color: '#B794F4' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  }, monthIncomeData.some(v => v > 0)))
}

const handleResize = () => {
  charts.forEach(c => c.resize())
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
})
</script>

<style scoped lang="scss">
.dashboard-container {
  .stat-cards {
    margin-bottom: 20px;
  }
  .stat-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    border-top: 3px solid;
    box-shadow: 0 1px 3px rgba(0,0,0,0.06);
    transition: transform 0.2s;
    &:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
  }
  .stat-icon {
    width: 52px;
    height: 52px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }
  .stat-value {
    font-size: 24px;
    font-weight: 700;
    color: #1a202c;
  }
  .stat-label {
    font-size: 13px;
    color: #718096;
    margin-top: 2px;
  }
  .chart-row {
    margin-bottom: 20px;
  }
  .chart-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  }
  .chart-title {
    font-size: 15px;
    font-weight: 600;
    color: #2d3748;
    margin-bottom: 10px;
    padding-left: 10px;
    border-left: 3px solid #2B6CB0;
  }
  .chart-body {
    height: 280px;
  }
}
</style>
