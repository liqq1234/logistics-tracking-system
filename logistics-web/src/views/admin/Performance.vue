<template>
  <div class="admin-performance animate-fade">
    <div class="page-header mb-6">
      <h2 class="text-gradient">全网服务质量与履约反馈中心</h2>
      <p class="text-muted">基于消费者真实评价的网点绩效考核大盘</p>
    </div>

    <el-row :gutter="24" class="mb-6">
      <el-col :span="16">
        <el-card class="glass-card">
          <template #header><span class="font-bold">网点服务质量排行榜 (Top 10)</span></template>
          <div id="radar-chart" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="glass-card" style="height: 100%;">
          <div class="medal-board">
            <div class="medal-title"><el-icon><Trophy /></el-icon> 本月金牌服务网点</div>
            <div class="winner">{{ tableData[0]?.stationName || '评选加载中...' }}</div>
            <div class="scores" v-if="tableData[0]">
              <div>综合时效感知：<span class="text-green-500 font-bold">{{ tableData[0].avgSpeed.toFixed(1) }} 分</span></div>
              <div>异常阻断率：<span class="text-green-500 font-bold">仅 {{ tableData[0].exceptionRate.toFixed(1) }}%</span></div>
            </div>
            <el-button type="warning" round class="mt-4 w-full">一键发放绩效奖金</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="glass-card">
      <template #header>
        <div class="flex-between">
          <span class="font-bold">网点绩效考核明细榜单</span>
          <el-button type="success" plain size="small"><el-icon><Download /></el-icon> 导出考核 Excel</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column type="index" label="排名" width="80" align="center" />
        <el-table-column prop="stationName" label="营业网点/枢纽名称" min-width="180" />
        <el-table-column label="平均时效感知 (满分5)" width="160" align="center">
          <template #default="{ row }">
            <el-rate v-model="row.avgSpeed" disabled show-score text-color="#ff9900" />
          </template>
        </el-table-column>
        <el-table-column label="平均服务态度 (满分5)" width="160" align="center">
          <template #default="{ row }">
            <el-rate v-model="row.avgService" disabled show-score text-color="#ff9900" />
          </template>
        </el-table-column>
        <el-table-column label="运单异常率" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.exceptionRate > 1 ? 'danger' : 'success'">{{ row.exceptionRate }}%</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="complaintCount" label="投诉客诉件数" width="120" align="center">
          <template #default="{ row }">
            <span :class="{'text-red-500 font-bold': row.complaintCount > 0}">{{ row.complaintCount }} 件</span>
          </template>
        </el-table-column>
        <el-table-column label="绩效操作" width="140" align="center">
          <template #default="{ row }">
            <el-button v-if="row.complaintCount > 0" type="danger" link size="small">生成扣款单</el-button>
            <el-button v-else type="primary" link size="small" @click="viewReviews(row)">查看好评</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 网点好评详情弹窗 -->
    <el-dialog v-model="reviewsVisible" :title="`【${currentStation}】消费者真实评价`" width="600px" class="glass-dialog">
      <div v-loading="reviewsLoading" style="min-height: 200px;">
        <div v-if="reviews.length > 0" class="reviews-container">
          <div v-for="rev in reviews" :key="rev.id" class="review-item p-4 mb-3 border-rounded">
            <div class="flex-between mb-2">
              <div class="rev-order mono-font text-sm text-primary">单号: {{ rev.orderNo }}</div>
              <div class="rev-time text-xs text-muted">{{ formatDate(rev.updateTime) }}</div>
            </div>
            <div class="flex-start gap-4 mb-2">
              <div class="rate-item">
                <span class="text-xs text-muted mr-1">时效:</span>
                <el-rate v-model="rev.scoreSpeed" disabled size="small" />
              </div>
              <div class="rate-item">
                <span class="text-xs text-muted mr-1">服务:</span>
                <el-rate v-model="rev.scoreService" disabled size="small" />
              </div>
            </div>
            <div class="rev-content p-2 bg-light border-rounded text-sm italic">
              “ {{ rev.reviewContent || '该用户未填写具体评价内容，默认给予五星好评。' }} ”
            </div>
          </div>
        </div>
        <el-empty v-else description="该网点暂无详细评价记录" />
      </div>
      <template #footer>
        <el-button @click="reviewsVisible = false" type="primary" plain round>返回考核大盘</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import request from '../../api/request'
import * as echarts from 'echarts'
import { Trophy, Download } from '@element-plus/icons-vue'

const tableData = ref([])
const loading = ref(false)

// 评价详情相关
const reviewsVisible = ref(false)
const reviewsLoading = ref(false)
const reviews = ref([])
const currentStation = ref('')

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/performance')
    tableData.value = res.data || []
    initChart(res.data)
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const initChart = (data) => {
  if (!data || data.length === 0) return
  const chartDom = document.getElementById('radar-chart')
  const myChart = echarts.init(chartDom)

  // 只取前 10 名展示，保证图表美观不拥挤
  const displayData = data.slice(0, 10)
  const names = displayData.map(item => item.stationName)
  const speedData = displayData.map(item => item.avgSpeed)
  const serviceData = displayData.map(item => item.avgService)

  const option = {
    tooltip: { 
      trigger: 'axis', 
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(255, 255, 255, 0.9)',
      borderWidth: 0,
      shadowBlur: 10,
      shadowColor: 'rgba(0,0,0,0.1)'
    },
    legend: { data: ['时效评分', '服务态度评分'], bottom: 10 },
    grid: { left: '4%', right: '4%', bottom: '20%', top: '10%', containLabel: true },
    xAxis: { 
      type: 'category', 
      data: names, 
      axisLabel: { 
        interval: 0, 
        rotate: 30,
        color: '#64748b',
        fontSize: 11,
        formatter: (val) => val.length > 8 ? val.substring(0, 8) + '...' : val
      },
      axisLine: { lineStyle: { color: '#e2e8f0' } }
    },
    yAxis: { 
      type: 'value', 
      min: 4.0, 
      max: 5.0,
      splitLine: { lineStyle: { type: 'dashed', color: '#f1f5f9' } }
    },
    series: [
      {
        name: '时效评分',
        type: 'bar',
        barWidth: '25%',
        data: speedData,
        itemStyle: { 
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#60a5fa' },
            { offset: 1, color: '#3b82f6' }
          ]),
          borderRadius: [4, 4, 0, 0] 
        }
      },
      {
        name: '服务态度评分',
        type: 'bar',
        barWidth: '25%',
        data: serviceData,
        itemStyle: { 
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#34d399' },
            { offset: 1, color: '#10b981' }
          ]),
          borderRadius: [4, 4, 0, 0] 
        }
      }
    ]
  }
  myChart.setOption(option)
  window.addEventListener('resize', () => myChart.resize())
}

const viewReviews = async (row) => {
  currentStation.value = row.stationName
  reviewsVisible.value = true
  reviewsLoading.value = true
  try {
    const res = await request.get('/admin/stations/reviews', { params: { stationName: row.stationName } })
    reviews.value = res.data || []
  } catch (e) {
  } finally {
    reviewsLoading.value = false
  }
}

const formatDate = (t) => {
  if (!t) return ''
  const d = new Date(t)
  return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`
}

onMounted(() => {
  nextTick(fetchData)
})
</script>

<style scoped>
.admin-performance { padding: 24px; }
.font-bold { font-weight: 700; }
.text-green-500 { color: #10b981; }
.text-red-500 { color: #ef4444; }
.w-full { width: 100%; }
.flex-between { display: flex; justify-content: space-between; align-items: center; }
.mt-4 { margin-top: 16px; }

.medal-board { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100%; padding: 20px; text-align: center; }
.medal-title { font-size: 1.2rem; font-weight: 800; color: #f59e0b; display: flex; align-items: center; gap: 8px; margin-bottom: 16px; }
.winner { font-size: 1.5rem; font-weight: 700; color: var(--primary-color); margin-bottom: 24px; padding: 10px 20px; background: rgba(37, 99, 235, 0.05); border-radius: 12px; }
.scores { display: flex; flex-direction: column; gap: 12px; font-size: 1.1rem; }

.reviews-container { max-height: 400px; overflow-y: auto; }
.review-item { background: rgba(248, 250, 252, 0.8); border: 1px solid #e2e8f0; border-radius: 8px; }
.bg-light { background: #fff; }
.border-rounded { border-radius: 8px; }
.italic { font-style: italic; color: #475569; }
.flex-start { display: flex; align-items: center; justify-content: flex-start; }
.gap-4 { gap: 16px; }

.animate-fade { animation: fadeIn 0.6s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
</style>
