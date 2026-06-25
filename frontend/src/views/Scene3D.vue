<template>
  <div class="scene3d-container">
    <div ref="containerRef" class="city-scene"></div>
    <div class="control-panel">
      <div class="panel-section">
        <h3>配送追踪</h3>
        <div class="order-list">
          <div v-for="order in activeOrders" :key="order.id" class="order-item" :class="order.status.toLowerCase()">
            <div class="order-info">
              <span class="order-no">{{ order.orderNo }}</span>
              <span class="order-status">{{ order.status }}</span>
            </div>
            <div class="order-route">
              {{ order.sourceName }} → {{ order.targetName }}
            </div>
            <div class="order-actions">
              <button v-if="order.status === 'PENDING' || order.status === 'DELIVERING'" 
                      class="btn-cancel" 
                      @click="handleCancelOrder(order.id)">
                取消订单
              </button>
            </div>
          </div>
          <div v-if="activeOrders.length === 0" class="no-orders">
            暂无进行中的配送
          </div>
        </div>
      </div>
      <div class="panel-section">
        <h3>路线规划</h3>
        <div class="form-group">
          <label>配送方式</label>
          <div class="radio-group">
            <label><input type="radio" v-model="deliveryType" value="AGV" /><span>AGV 地面配送</span></label>
            <label><input type="radio" v-model="deliveryType" value="UAV" /><span>UAV 无人机配送</span></label>
          </div>
        </div>
        <div class="form-group">
          <label>起点仓库</label>
          <div class="fixed-warehouse">
            <span>CBD配送中心</span>
          </div>
        </div>
        <div class="form-group">
          <label>终点建筑</label>
          <select v-model="selectedTarget" class="select-input">
            <option value="">选择目的地</option>
            <option v-for="b in buildings" :key="b.id" :value="b.id">{{ b.name }}</option>
          </select>
        </div>
        <div class="btn-group">
          <button class="btn btn-secondary" @click="handleRoutePlanning" :disabled="!selectedTarget">
            路线规划
          </button>
          <button class="btn btn-primary" @click="handleStartDelivery" :disabled="!selectedTarget || !plannedRoute">
            开始配送
          </button>
        </div>
        <div v-if="plannedRoute" class="route-info">
          <div class="route-distance">路线距离: {{ routeDistance }} 米</div>
          <div class="route-steps">途经 {{ plannedRoute.length }} 个节点</div>
        </div>
      </div>
      <div class="panel-section">
        <h3>建筑列表</h3>
        <ul class="warehouse-list">
          <li v-for="b in buildings" :key="b.id" @click="focusBuilding(b)">
            <span class="building-name">{{ b.name }}</span>
            <span class="building-type">{{ b.type }}</span>
          </li>
        </ul>
      </div>
      <div class="connection-status" :class="{ connected: wsConnected }">
        {{ wsConnected ? '实时连接已建立' : '连接中...' }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { CitySceneManager } from '../scene/CitySceneManager.js'
import { buildingApi, orderApi, roadNetworkApi } from '@/api'

const containerRef = ref(null)
let sceneManager = null
let ws = null
let reconnectTimer = null

const deliveryType = ref('AGV')
const warehouses = ref([])
const buildings = ref([])
const activeOrders = ref([])
const selectedTarget = ref('')
const wsConnected = ref(false)
const plannedRoute = ref(null)
const routeDistance = ref(0)
const warehouseId = ref(1)

const loadBuildings = async () => {
  try {
    const res = await buildingApi.list(1, 100)
    const allBuildings = res.data.records || res.data.list || []
    buildings.value = allBuildings
    warehouses.value = allBuildings.filter(b => b.isWarehouse)
    const warehouse = warehouses.value.find(w => w.name.includes('CBD') || w.name.includes('配送中心'))
    if (warehouse) {
      warehouseId.value = warehouse.id
    }
  } catch (e) {
    console.error('Failed to load buildings:', e)
  }
}

const loadActiveOrders = async () => {
  try {
    const res = await orderApi.list()
    const orders = res.data || []
    activeOrders.value = orders.filter(o => o.status !== 'COMPLETED' && o.status !== 'CANCELLED')
    
    activeOrders.value.forEach(order => {
      const source = buildings.value.find(b => b.id === order.sourceBuildingId)
      const target = buildings.value.find(b => b.id === order.targetBuildingId)
      order.sourceName = source?.name || '仓库'
      order.targetName = target?.name || '目的地'
    })
  } catch (e) {
    console.error('Failed to load orders:', e)
  }
}

const connectWebSocket = () => {
  const wsUrl = `ws://${window.location.host}/ws/delivery`
  ws = new WebSocket(wsUrl)
  
  ws.onopen = () => {
    console.log('WebSocket connected')
    wsConnected.value = true
    if (reconnectTimer) {
      clearTimeout(reconnectTimer)
      reconnectTimer = null
    }
  }
  
  ws.onmessage = (event) => {
    try {
      const msg = JSON.parse(event.data)
      handleWebSocketMessage(msg)
    } catch (e) {
      console.error('Failed to parse WebSocket message:', e)
    }
  }
  
  ws.onclose = () => {
    console.log('WebSocket disconnected')
    wsConnected.value = false
    reconnectTimer = setTimeout(connectWebSocket, 3000)
  }
  
  ws.onerror = (error) => {
    console.error('WebSocket error:', error)
  }
}

const vehiclePaths = {}

const handleWebSocketMessage = (msg) => {
  if (msg.type === 'RESOURCE_LOCATION') {
    const { resourceId, x, y, z, type } = msg.data
    const vehicleId = `resource-${resourceId}`
    
    if (!sceneManager.vehicles[vehicleId]) {
      sceneManager.addVehicle(vehicleId, type, { x, y, z })
    } else {
      sceneManager.updateVehiclePosition(vehicleId, { x, y, z })
    }
  } else if (msg.type === 'ORDER_STATUS') {
    const { orderId, status } = msg.data
    const order = activeOrders.value.find(o => o.id === orderId)
    if (order) {
      order.status = status
    }
    if (status === 'COMPLETED' || status === 'CANCELLED') {
      loadActiveOrders()
    }
  } else if (msg.type === 'DELIVERY_PATH') {
    const { orderId, path, type } = msg.data
    const vehicleId = `resource-order-${orderId}`
    
    // 确保路径点格式正确
    if (path && path.length > 0) {
      vehiclePaths[orderId] = path
      sceneManager.addVehicle(vehicleId, type, path[0])
      // AGV速度较慢，无人机较快
      const speed = type === 'UAV' ? 0.002 : 0.001
      sceneManager.animateVehicle(vehicleId, path, speed)
    }
  }
}

const handleRoutePlanning = async () => {
  if (!selectedTarget.value || !warehouseId.value) return
  
  try {
    const res = await orderApi.planRoute({
      sourceBuildingId: warehouseId.value,
      targetBuildingId: selectedTarget.value,
      deliveryType: deliveryType.value
    })
    
    plannedRoute.value = res.data.path
    routeDistance.value = res.data.distance || 0
    
    if (sceneManager && plannedRoute.value) {
      sceneManager.renderRoute(plannedRoute.value)
    }
  } catch (e) {
    console.error('Failed to plan route:', e)
  }
}

const handleStartDelivery = async () => {
  if (!selectedTarget.value || !warehouseId.value || !plannedRoute.value) return
  
  try {
    const res = await orderApi.create({
      sourceBuildingId: warehouseId.value,
      targetBuildingId: selectedTarget.value,
      warehouseId: warehouseId.value,
      deliveryType: deliveryType.value
    })
    
    const order = res.data
    const vehicleId = `resource-order-${order.id}`
    
    if (sceneManager && plannedRoute.value) {
      sceneManager.addVehicle(vehicleId, deliveryType.value, plannedRoute.value[0])
      const speed = deliveryType.value === 'UAV' ? 0.002 : 0.001
      sceneManager.animateVehicle(vehicleId, plannedRoute.value, speed)
    }
    
    plannedRoute.value = null
    routeDistance.value = 0
    await loadActiveOrders()
  } catch (e) {
    console.error('Failed to start delivery:', e)
  }
}

const handleCancelOrder = async (orderId) => {
  if (!confirm('确定要取消这个订单吗？')) return
  
  try {
    await orderApi.status(orderId, 'CANCELLED')
    await loadActiveOrders()
    
    const vehicleId = `resource-order-${orderId}`
    if (sceneManager) {
      sceneManager.removeVehicle(vehicleId)
    }
  } catch (e) {
    console.error('Failed to cancel order:', e)
    alert('取消订单失败，请稍后重试')
  }
}

const focusBuilding = (building) => {
  if (sceneManager) {
    sceneManager.focusBuilding(building)
  }
}

onMounted(async () => {
  sceneManager = new CitySceneManager(containerRef.value)
  
  // 加载3D城市模型
  try {
    await sceneManager.loadGLBModel('/models/city_model.glb')
  } catch (e) {
    console.error('Failed to load city model:', e)
  }
  
  // 加载道路网络 - 使用本地JSON文件
  try {
    const res = await fetch('/road_network_v2.json')
    const data = await res.json()
    sceneManager.renderRoadNetworkFromJSON(data)
  } catch (e) {
    console.error('Failed to load road network:', e)
  }
  
  await loadBuildings()
  await loadActiveOrders()
  connectWebSocket()
})

onUnmounted(() => {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
  }
  if (ws) {
    ws.close()
  }
  if (sceneManager) {
    sceneManager.dispose()
  }
})
</script>

<style scoped>
.scene3d-container {
  width: 100%;
  height: 100%;
  display: flex;
}

.city-scene {
  flex: 1;
}

.control-panel {
  width: 320px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  padding: 20px;
  overflow-y: auto;
}

.panel-section {
  margin-bottom: 24px;
}

.panel-section h3 {
  font-size: 14px;
  font-weight: 600;
  color: #1a1815;
  margin-bottom: 12px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  font-size: 12px;
  color: #8a827c;
  margin-bottom: 8px;
}

.radio-group {
  display: flex;
  gap: 16px;
}

.radio-group label {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.radio-group input[type="radio"] {
  accent-color: #b8944f;
}

.coord-inputs {
  display: flex;
  gap: 8px;
}

.coord-inputs input {
  flex: 1;
  padding: 8px 10px;
  border: 1px solid #d4cfc7;
  border-radius: 6px;
  font-size: 13px;
}

.coord-inputs input:focus {
  outline: none;
  border-color: #b8944f;
}

.btn {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-primary {
  background: linear-gradient(135deg, #b8944f, #c06a4a);
  color: #fff;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(184, 148, 79, 0.3);
}

.btn-secondary {
  background: #e8e4de;
  color: #5a524c;
}

.btn-secondary:hover {
  background: #d4cfc7;
}

.btn-group {
  display: flex;
  gap: 8px;
}

.btn-group .btn {
  flex: 1;
}

.fixed-warehouse {
  padding: 10px 12px;
  background: #f0f7ff;
  border: 1px solid #b8d4ff;
  border-radius: 6px;
  font-size: 13px;
  color: #1a56db;
}

.route-info {
  margin-top: 12px;
  padding: 10px 12px;
  background: #f0fdf4;
  border: 1px solid #bbf7d0;
  border-radius: 6px;
}

.route-distance, .route-steps {
  font-size: 12px;
  color: #166534;
  margin-bottom: 4px;
}

.route-steps {
  margin-bottom: 0;
}

.warehouse-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.warehouse-list li {
  padding: 10px 12px;
  background: #faf7f2;
  border-radius: 6px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.warehouse-list li:hover {
  background: rgba(184, 148, 79, 0.15);
}

.select-input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d4cfc7;
  border-radius: 6px;
  font-size: 13px;
  background: #fff;
  cursor: pointer;
}

.select-input:focus {
  outline: none;
  border-color: #b8944f;
}

.order-list {
  max-height: 200px;
  overflow-y: auto;
}

.order-item {
  padding: 10px 12px;
  background: #faf7f2;
  border-radius: 6px;
  margin-bottom: 8px;
  border-left: 3px solid #d4cfc7;
}

.order-item.pending {
  border-left-color: #ff9800;
}

.order-item.delivering {
  border-left-color: #4caf50;
}

.order-item.completed {
  border-left-color: #2196f3;
}

.order-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.order-no {
  font-weight: 600;
  font-size: 12px;
  color: #1a1815;
}

.order-status {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 4px;
  background: #e0e0e0;
  color: #666;
}

.order-item.delivering .order-status {
  background: #4caf50;
  color: #fff;
}

.order-item.completed .order-status {
  background: #2196f3;
  color: #fff;
}

.order-route {
  font-size: 12px;
  color: #666;
}

.order-actions {
  margin-top: 8px;
}

.btn-cancel {
  padding: 4px 10px;
  font-size: 11px;
  background: #fff;
  border: 1px solid #ef5350;
  color: #ef5350;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel:hover {
  background: #ef5350;
  color: #fff;
}

.no-orders {
  text-align: center;
  color: #999;
  padding: 20px;
  font-size: 13px;
}

.connection-status {
  position: fixed;
  bottom: 20px;
  right: 20px;
  padding: 8px 16px;
  background: rgba(0, 0, 0, 0.7);
  color: #fff;
  border-radius: 20px;
  font-size: 12px;
}

.connection-status.connected {
  background: rgba(76, 175, 80, 0.9);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.building-name {
  font-weight: 500;
}

.building-type {
  font-size: 11px;
  color: #999;
  margin-left: 8px;
}
</style>
