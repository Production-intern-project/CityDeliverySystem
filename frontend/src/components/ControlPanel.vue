<template>
  <div class="control-panel">
    <div class="panel-header">
      <h2>城市配送控制台</h2>
    </div>
    
    <div class="panel-section">
      <h3>配送设置</h3>
      
      <div class="form-group">
        <label>配送方式</label>
        <div class="radio-group">
          <label>
            <input type="radio" v-model="deliveryType" value="AGV" />
            <span>AGV 地面配送</span>
          </label>
          <label>
            <input type="radio" v-model="deliveryType" value="UAV" />
            <span>UAV 无人机配送</span>
          </label>
        </div>
      </div>
      
      <div class="form-group">
        <label>起点坐标</label>
        <div class="coord-inputs">
          <input type="number" v-model.number="startX" placeholder="X" />
          <input type="number" v-model.number="startY" placeholder="Y" />
          <input type="number" v-model.number="startZ" placeholder="Z" />
        </div>
      </div>
      
      <div class="form-group">
        <label>终点坐标</label>
        <div class="coord-inputs">
          <input type="number" v-model.number="endX" placeholder="X" />
          <input type="number" v-model.number="endY" placeholder="Y" />
          <input type="number" v-model.number="endZ" placeholder="Z" />
        </div>
      </div>
      
      <button class="btn btn-primary" @click="handleStartDelivery">
        开始配送
      </button>
    </div>
    
    <div class="panel-section">
      <h3>建筑搜索</h3>
      <input type="text" v-model="searchName" placeholder="输入建筑名称" class="search-input" />
      <button class="btn btn-secondary" @click="handleSearch">搜索</button>
      
      <div v-if="searchResult" class="search-result">
        <div class="result-item">
          <span>{{ searchResult.name }}</span>
          <span class="result-coord">({{ searchResult.x }}, {{ searchResult.y }}, {{ searchResult.z }})</span>
          <button class="btn btn-small" @click="handleSelectBuilding(searchResult)">选择</button>
        </div>
      </div>
    </div>
    
    <div class="panel-section">
      <h3>仓库列表</h3>
      <ul class="warehouse-list">
        <li v-for="warehouse in warehouses" :key="warehouse.id" @click="handleSelectWarehouse(warehouse)">
          {{ warehouse.name }}
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup>import { ref, onMounted } from 'vue';
import { buildingApi } from '../api/cityDelivery.js';
const emit = defineEmits(['start-delivery', 'select-building', 'update-position']);
const deliveryType = ref('AGV');
const startX = ref(-200);
const startY = ref(-500);
const startZ = ref(0);
const endX = ref(0);
const endY = ref(0);
const endZ = ref(0);
const searchName = ref('');
const searchResult = ref(null);
const warehouses = ref([]);
onMounted(async () => {
 try {
 const res = await buildingApi.warehouses();
 warehouses.value = res.data || [];
 }
 catch (e) {
 console.error('Failed to load warehouses:', e);
 }
});
const handleStartDelivery = () => {
 emit('start-delivery', {
 startX: startX.value,
 startY: startY.value,
 startZ: startZ.value,
 endX: endX.value,
 endY: endY.value,
 endZ: endZ.value,
 type: deliveryType.value
 });
};
const handleSearch = async () => {
 if (!searchName.value)
 return;
 try {
 const res = await buildingApi.search(searchName.value);
 searchResult.value = res.data;
 }
 catch (e) {
 searchResult.value = null;
 }
};
const handleSelectBuilding = (building) => {
 endX.value = building.x;
 endY.value = building.y;
 endZ.value = building.height || 0;
 emit('select-building', building);
};
const handleSelectWarehouse = (warehouse) => {
 startX.value = warehouse.x;
 startY.value = warehouse.y;
 startZ.value = warehouse.height || 0;
};
</script>

<style scoped>
.control-panel {
  position: absolute;
  right: 20px;
  top: 20px;
  width: 320px;
  background: rgba(15, 23, 42, 0.95);
  border-radius: 16px;
  padding: 20px;
  color: #fff;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
}

.panel-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.panel-header h2 {
  font-size: 18px;
  font-weight: 600;
  color: #60a5fa;
}

.panel-section {
  margin-bottom: 20px;
}

.panel-section h3 {
  font-size: 14px;
  font-weight: 500;
  color: #94a3b8;
  margin-bottom: 12px;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  font-size: 13px;
  color: #cbd5e1;
  margin-bottom: 6px;
}

.radio-group {
  display: flex;
  gap: 15px;
}

.radio-group label {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.radio-group input {
  accent-color: #60a5fa;
}

.coord-inputs {
  display: flex;
  gap: 8px;
}

.coord-inputs input {
  flex: 1;
  padding: 8px 10px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
  outline: none;
}

.coord-inputs input:focus {
  border-color: #60a5fa;
}

.search-input {
  width: 100%;
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
  outline: none;
  margin-bottom: 10px;
}

.search-input:focus {
  border-color: #60a5fa;
}

.btn {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-primary {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: #fff;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.15);
}

.btn-small {
  padding: 6px 12px;
  font-size: 12px;
}

.search-result {
  margin-top: 10px;
  padding: 10px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
}

.result-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.result-coord {
  font-size: 11px;
  color: #64748b;
}

.warehouse-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.warehouse-list li {
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s;
}

.warehouse-list li:hover {
  background: rgba(96, 165, 250, 0.2);
  color: #60a5fa;
}
</style>