<template>
  <div class="dashboard">
    <!-- 概览卡片 -->
    <el-row :gutter="20" class="overview-cards">
      <el-col :span="6" v-for="card in cards" :key="card.label">
        <el-card shadow="hover">
          <div class="card-inner">
            <div class="card-icon" :style="{ background: card.color }">
              <el-icon :size="28"><component :is="card.icon" /></el-icon>
            </div>
            <div class="card-info">
              <p class="card-value">{{ card.value }}</p>
              <p class="card-label">{{ card.label }}</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>菜谱分类分布</template>
          <div ref="chartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import request from '@/api/request'
import * as echarts from 'echarts'
import {
  DataAnalysis, Document, UserFilled, Apple,
} from '@element-plus/icons-vue'

const chartRef = ref(null)
let chart = null

const cards = ref([
  { label: '菜谱总数', value: 0, icon: Document, color: '#2D8B5E' },
  { label: '用户总数', value: 0, icon: UserFilled, color: '#409eff' },
  { label: '食材总数', value: 0, icon: Apple, color: '#67c23a' },
  { label: '分类总数', value: 0, icon: DataAnalysis, color: '#e6a23c' },
])

async function fetchOverview() {
  try {
    const res = await request.get('/stats/overview')
    const data = res.data
    cards.value[0].value = data.recipeCount
    cards.value[1].value = data.userCount
    cards.value[2].value = data.ingredientCount
    cards.value[3].value = data.categoryCount
  } catch {
    // 拦截器已提示
  }
}

async function initChart() {
  try {
    const res = await request.get('/stats/category')
    const data = res.data || []

    if (!chartRef.value) return
    chart = echarts.init(chartRef.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie',
        radius: ['45%', '75%'],
        center: ['50%', '45%'],
        itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        data: data.map(item => ({ name: item.name, value: item.value })),
        emphasis: {
          label: { show: true, fontSize: 16, fontWeight: 'bold' },
        },
      }],
    })
  } catch {
    // 拦截器已提示
  }
}

onMounted(() => {
  fetchOverview()
  initChart()
})

onUnmounted(() => {
  chart?.dispose()
})
</script>

<style scoped>
.overview-cards .el-card {
  border-radius: 12px;
}

.card-inner {
  display: flex;
  align-items: center;
  gap: 16px;
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.card-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.card-label {
  font-size: 14px;
  color: #999;
  margin-top: 4px;
}
</style>
