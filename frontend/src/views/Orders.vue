<template>
  <div class="orders-page">
    <div class="page-header">
      <h2>订单管理</h2>
      <el-button type="primary" @click="showCreateDialog = true">创建订单</el-button>
    </div>

    <el-card>
      <el-table :data="orders" border :header-cell-style="{ background: '#faf7f2', color: '#4a4540' }" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="warehouseName" label="起点" width="150">
          <template #default="{ row }">{{ row.warehouseName || row.sourceName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="destinationName" label="终点" width="150">
          <template #default="{ row }">{{ row.destinationName || row.targetName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="deliveryType" label="配送方式" width="100">
          <template #default="{ row }">{{ row.deliveryType === 'UAV' ? '无人机' : '地面AGV' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="primary" v-if="row.status === 'PENDING'" @click="startDelivery(row.id)">开始配送</el-button>
            <el-button size="small" type="success" v-if="row.status === 'DELIVERING'" @click="completeDelivery(row.id)">完成配送</el-button>
            <el-button size="small" type="danger" @click="cancelOrder(row.id)">取消订单</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog title="创建订单" v-model="showCreateDialog" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="配送方式" prop="deliveryType">
          <el-radio-group v-model="form.deliveryType">
            <el-radio label="AGV">地面AGV</el-radio>
            <el-radio label="UAV">无人机</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="配送中心" prop="warehouseId">
          <el-select v-model="form.warehouseId" placeholder="请选择配送中心">
            <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标建筑" prop="targetBuildingId">
          <el-select v-model="form.targetBuildingId" placeholder="请选择目标建筑" filterable>
            <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi, buildingApi } from '@/api'

const orders = ref([])
const loading = ref(false)
const showCreateDialog = ref(false)
const formRef = ref()
const warehouses = ref([])
const buildings = ref([])

const form = reactive({ 
  warehouseId: null, 
  sourceBuildingId: null,
  targetBuildingId: null, 
  deliveryType: 'AGV' 
})
const rules = {
  warehouseId: [{ required: true, message: '请选择配送中心', trigger: 'change' }],
  targetBuildingId: [{ required: true, message: '请选择目标建筑', trigger: 'change' }],
}

onMounted(async () => {
  await loadOrders()
  await loadWarehouses()
  await loadBuildings()
})

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await orderApi.list()
    orders.value = res.data || []
  } catch (e) {
    console.error('Failed to load orders:', e)
    orders.value = []
  } finally {
    loading.value = false
  }
}

const loadWarehouses = async () => {
  try {
    const res = await buildingApi.warehouses()
    warehouses.value = res.data || []
    if (warehouses.value.length > 0) {
      form.warehouseId = warehouses.value[0].id
      form.sourceBuildingId = warehouses.value[0].id
    }
  } catch (e) {
    console.error('Failed to load warehouses:', e)
  }
}

const loadBuildings = async () => {
  try {
    const res = await buildingApi.list(1, 100)
    buildings.value = res.data.records || res.data.list || []
  } catch (e) {
    console.error('Failed to load buildings:', e)
  }
}

const handleCreate = async () => {
  try {
    await formRef.value.validate()
    form.sourceBuildingId = form.warehouseId
    
    await orderApi.create(form)
    ElMessage.success('创建成功')
    showCreateDialog.value = false
    form.warehouseId = warehouses.value.length > 0 ? warehouses.value[0].id : null
    form.sourceBuildingId = form.warehouseId
    form.targetBuildingId = null
    form.deliveryType = 'AGV'
    await loadOrders()
  } catch (e) {
    console.error('Failed to create order:', e)
  }
}

const startDelivery = async (id) => {
  try {
    await orderApi.status(id, 'DELIVERING')
    ElMessage.success('开始配送')
    await loadOrders()
  } catch (e) {
    console.error('Failed to start delivery:', e)
  }
}

const completeDelivery = async (id) => {
  try {
    await orderApi.status(id, 'COMPLETED')
    ElMessage.success('配送完成')
    await loadOrders()
  } catch (e) {
    console.error('Failed to complete delivery:', e)
  }
}

const cancelOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' })
    await orderApi.status(id, 'CANCELLED')
    ElMessage.success('订单已取消')
    await loadOrders()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('Failed to cancel order:', e)
    }
  }
}

const getStatusType = (status) => {
  const map = { PENDING: 'info', DELIVERING: 'warning', COMPLETED: 'success', CANCELLED: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { PENDING: '待配送', DELIVERING: '配送中', COMPLETED: '已完成', CANCELLED: '已取消' }
  return map[status] || status
}
</script>

<style scoped>
.orders-page {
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
