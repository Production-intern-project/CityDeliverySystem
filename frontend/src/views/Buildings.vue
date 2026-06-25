<template>
  <div class="buildings-page">
    <div class="page-header">
      <h2>建筑管理</h2>
      <el-input v-model="searchName" placeholder="搜索建筑名称" style="width: 200px" @keyup.enter="loadBuildings" />
    </div>

    <el-card>
      <el-table :data="buildings" border :header-cell-style="{ background: '#faf7f2', color: '#4a4540' }" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" width="180" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="x" label="位置" width="180">
          <template #default="{ row }">{{ row.x }}, {{ row.y }}, {{ row.z }}</template>
        </el-table-column>
        <el-table-column prop="height" label="高度" width="80" />
        <el-table-column prop="isWarehouse" label="配送中心" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isWarehouse ? 'danger' : 'info'" size="small">{{ row.isWarehouse ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isLandmark" label="地标" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isLandmark ? 'warning' : 'info'" size="small">{{ row.isLandmark ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-if="total > 0"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="page"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; float: right;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { buildingApi } from '@/api'

const buildings = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)
const searchName = ref('')

onMounted(async () => {
  await loadBuildings()
})

const loadBuildings = async () => {
  loading.value = true
  try {
    const res = await buildingApi.list(page.value, pageSize.value, searchName.value)
    buildings.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('Failed to load buildings:', e)
    buildings.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  page.value = 1
  loadBuildings()
}

const handleCurrentChange = (val) => {
  page.value = val
  loadBuildings()
}

const getTypeTag = (type) => {
  const map = { warehouse: 'danger', commercial: 'primary', residential: 'success', office: 'warning' }
  return map[type] || 'info'
}

const getTypeText = (type) => {
  const map = { warehouse: '仓库', commercial: '商业', residential: '住宅', office: '办公' }
  return map[type] || type
}
</script>

<style scoped>
.buildings-page {
  padding: 16px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: #1a1815;
}
</style>
