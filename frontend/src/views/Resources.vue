<template>
  <div class="resources-page">
    <div class="page-header">
      <h2>配送资源</h2>
    </div>

    <el-card>
      <el-table :data="resources" border :header-cell-style="{ background: '#faf7f2', color: '#4a4540' }">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" width="120" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 'AGV' ? 'success' : 'primary'" size="small">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'IDLE' ? 'success' : 'warning'" size="small">{{ row.status === 'IDLE' ? '空闲' : '工作中' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="x" label="位置" width="160">
          <template #default="{ row }">{{ row.x }}, {{ row.y }}, {{ row.z }}</template>
        </el-table-column>
        <el-table-column prop="speed" label="速度" width="80" />
        <el-table-column prop="warehouseId" label="所属仓库" width="100" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { resourceApi } from '@/api'

const resources = ref([])

onMounted(async () => {
  try {
    const res = await resourceApi.list()
    resources.value = res.data || []
  } catch (e) {
    console.error('Failed to load resources:', e)
  }
})
</script>

<style scoped>
.resources-page {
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
