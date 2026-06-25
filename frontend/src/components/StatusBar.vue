<template>
  <div class="status-bar">
    <div class="status-item">
      <span class="status-icon">🌐</span>
      <span>场景状态:</span>
      <span class="status-value" :class="sceneStatus">{{ sceneStatusText }}</span>
    </div>
    
    <div class="status-item">
      <span class="status-icon">🛤️</span>
      <span>道路节点:</span>
      <span class="status-value">{{ nodeCount.toLocaleString() }}</span>
    </div>
    
    <div class="status-item">
      <span class="status-icon">📦</span>
      <span>配送订单:</span>
      <span class="status-value">{{ orderCount }}</span>
    </div>
    
    <div class="status-item">
      <span class="status-icon">⚡</span>
      <span>实时连接:</span>
      <span class="status-value" :class="wsConnected ? 'connected' : 'disconnected'">
        {{ wsConnected ? '已连接' : '未连接' }}
      </span>
    </div>
    
    <div class="status-item">
      <span class="status-icon">⏱️</span>
      <span>运行时间:</span>
      <span class="status-value">{{ formatTime(runTime) }}</span>
    </div>
  </div>
</template>

<script setup>import { ref, onMounted, onUnmounted } from 'vue';
import { WebSocketClient } from '../utils/WebSocketClient.js';
const sceneStatus = ref('loading');
const sceneStatusText = ref('加载中...');
const nodeCount = ref(0);
const orderCount = ref(0);
const wsConnected = ref(false);
const runTime = ref(0);
let timer = null;
let wsClient = null;
onMounted(() => {
 timer = setInterval(() => {
 runTime.value++;
 }, 1000);
 wsClient = new WebSocketClient('ws://localhost:8080/ws/delivery');
 wsClient.connect().then(() => {
 wsConnected.value = true;
 }).catch(() => {
 wsConnected.value = false;
 });
 wsClient.on('RESOURCE_LOCATION', (data) => {
 console.log('Resource location update:', data);
 });
 wsClient.on('ORDER_STATUS', (data) => {
 console.log('Order status update:', data);
 });
 setTimeout(() => {
 sceneStatus.value = 'ready';
 sceneStatusText.value = '就绪';
 nodeCount.value = 35932;
 }, 2000);
});
const formatTime = (seconds) => {
 const hrs = Math.floor(seconds / 3600);
 const mins = Math.floor((seconds % 3600) / 60);
 const secs = seconds % 60;
 return `${hrs.toString().padStart(2, '0')}:${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
};
onUnmounted(() => {
 if (timer)
 clearInterval(timer);
 if (wsClient)
 wsClient.disconnect();
});
</script>

<style scoped>
.status-bar {
  position: absolute;
  bottom: 20px;
  left: 20px;
  right: 20px;
  display: flex;
  gap: 20px;
  padding: 15px 25px;
  background: rgba(15, 23, 42, 0.9);
  border-radius: 12px;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.status-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #94a3b8;
}

.status-icon {
  font-size: 16px;
}

.status-value {
  font-weight: 600;
  color: #fff;
}

.status-value.loading {
  color: #f59e0b;
}

.status-value.ready {
  color: #22c55e;
}

.status-value.connected {
  color: #22c55e;
}

.status-value.disconnected {
  color: #ef4444;
}
</style>