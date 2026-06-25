<template>
  <div class="dashboard">
    <el-row :gutter="16" class="stat-row">
      <el-col :span="4" v-for="item in statCards" :key="item.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>今日下单趋势</template>
          <v-chart :option="hourlyOption" style="height: 320px" autoresize />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>订单状态分布</template>
          <v-chart :option="statusOption" style="height: 320px" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>资源类型分布</template>
          <v-chart :option="resourceOption" style="height: 280px" autoresize />
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>配送资源状态</template>
          <el-table :data="resourceList" stripe size="small">
            <el-table-column prop="name" label="名称" />
            <el-table-column prop="type" label="类型">
              <template #default="{ row }">{{ typeText(row.type) }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="battery" label="电量">
              <template #default="{ row }">
                <el-progress :percentage="row.battery" :color="batteryColor(row.battery)" :stroke-width="8" />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { getDashboard, getResourcePage } from '@/api'

use([CanvasRenderer, BarChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const dashboard = ref({})
const resourceList = ref([])

const statCards = computed(() => [
  { label: '今日订单', value: dashboard.value.todayOrderCount || 0 },
  { label: '今日营业额', value: `¥${dashboard.value.todayRevenue || 0}` },
  { label: '待配送', value: dashboard.value.pendingDispatchCount || 0 },
  { label: '配送中', value: dashboard.value.activeTaskCount || 0 },
  { label: '空闲资源', value: dashboard.value.resourceIdle || 0 },
  { label: '完成率', value: `${dashboard.value.completionRate || 0}%` },
])

const hourlyOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: (dashboard.value.hourlyOrderTrend || []).map(i => `${i.hour}时`) },
  yAxis: { type: 'value' },
  series: [{ type: 'bar', data: (dashboard.value.hourlyOrderTrend || []).map(i => i.cnt), itemStyle: { color: '#409eff' } }],
}))

const statusOption = computed(() => ({
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie', radius: ['40%', '70%'],
    data: (dashboard.value.orderStatusDistribution || []).map(i => ({ name: i.status, value: i.cnt })),
  }],
}))

const resourceOption = computed(() => ({
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie', radius: '60%',
    data: (dashboard.value.resourceTypeDistribution || []).map(i => ({
      name: typeText(i.type), value: i.count,
    })),
  }],
}))

function typeText(type) {
  return { ROBOT: 'AGV机器人', CAR: '无人车', DRONE: '无人机' }[type] || type
}
function statusText(status) {
  return { PENDING: '待配送', PROCESSING: '处理中', DELIVERING: '配送中', COMPLETED: '已完成', CANCELLED: '已取消', IDLE: '空闲', BUSY: '配送中', CHARGING: '充电中', MAINTENANCE: '维护中', OFFLINE: '离线' }[status] || status
}
function statusType(status) {
  return { PENDING: 'info', PROCESSING: 'warning', DELIVERING: 'warning', COMPLETED: 'success', CANCELLED: 'danger', IDLE: 'success', BUSY: 'warning', CHARGING: 'info', MAINTENANCE: 'danger', OFFLINE: 'info' }[status] || ''
}
function batteryColor(battery) {
  if (battery > 60) return '#67c23a'
  if (battery > 20) return '#e6a23c'
  return '#f56c6c'
}

onMounted(async () => {
  try {
    const res = await getDashboard()
    dashboard.value = res.data
  } catch (e) {}
  try {
    const res = await getResourcePage({ current: 1, size: 10 })
    resourceList.value = res.data?.records || []
  } catch (e) {}
})
</script>

<style scoped>
.stat-row { margin-bottom: 0; }
.stat-card { text-align: center; }
.stat-value { font-size: 28px; font-weight: bold; color: #409eff; }
.stat-label { font-size: 13px; color: #666; margin-top: 4px; }
</style>