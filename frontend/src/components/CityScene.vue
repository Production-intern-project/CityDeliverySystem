<template>
  <div ref="containerRef" class="city-scene"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { CitySceneManager } from '../scene/CitySceneManager.js'

const containerRef = ref(null)
let sceneManager = null

onMounted(async () => {
  sceneManager = new CitySceneManager(containerRef.value)
  await loadGLBModel()
  await loadRoadNetwork()
})

const loadGLBModel = async () => {
  try {
    await sceneManager.loadGLBModel('/models/beijing_city.glb')
  } catch (e) {
    console.error('Failed to load GLB model:', e)
  }
}

const loadRoadNetwork = async () => {
  try {
    const res = await fetch('/road_network_v2.json')
    const data = await res.json()
    sceneManager.renderRoadNetworkFromJSON(data)
  } catch (e) {
    console.error('Failed to load road network:', e)
  }
}

const startDelivery = async (params) => {
  try {
    const res = await fetch('/road_network_v2.json')
    const data = await res.json()
    
    const startNode = findNearestNode(data, params.startX, params.startY)
    const endNode = findNearestNode(data, params.endX, params.endY)
    
    if (!startNode || !endNode) {
      console.error('Cannot find nearest nodes')
      return
    }
    
    const path = findPath(data, startNode.id, endNode.id)
    
    if (!path || path.length === 0) {
      console.error('Path not found')
      return
    }
    
    const pathPoints = []
    pathPoints.push({ x: params.startX, y: params.startY, z: params.startZ })
    
    path.forEach(nodeId => {
      const node = data[nodeId] || Object.values(data).find(n => n.id == nodeId)
      if (node) {
        const pos = node.pos || [node.x, node.y, node.z]
        pathPoints.push({ x: pos[0], y: pos[1], z: params.startZ })
      }
    })
    
    pathPoints.push({ x: params.endX, y: params.endY, z: params.endZ })
    
    sceneManager.addPath('delivery-path', pathPoints, params.type === 'AGV' ? 0x4ade80 : 0x60a5fa)
    sceneManager.addMarker('start', { x: params.startX, y: params.startZ, z: params.startY }, 0xff9f43)
    sceneManager.addMarker('end', { x: params.endX, y: params.endZ, z: params.endY }, 0xff6b6b)
    sceneManager.addVehicle('delivery-vehicle', params.type, { x: params.startX, y: params.startY })
    sceneManager.animateVehicle('delivery-vehicle', pathPoints)
  } catch (e) {
    console.error('Delivery failed:', e)
  }
}

const findNearestNode = (data, x, y) => {
  let nearest = null
  let minDist = Infinity
  
  const nodes = Array.isArray(data) ? data : Object.values(data)
  
  nodes.forEach(node => {
    if (!node) return
    const pos = node.pos || [node.x, node.y, node.z]
    const dist = Math.sqrt(Math.pow(pos[0] - x, 2) + Math.pow(pos[1] - y, 2))
    if (dist < minDist) {
      minDist = dist
      nearest = node
    }
  })
  
  return nearest
}

const findPath = (data, startId, endId) => {
  const nodeMap = new Map()
  const nodes = Array.isArray(data) ? data : Object.values(data)
  
  nodes.forEach(node => {
    if (node) {
      nodeMap.set(String(node.id), node)
    }
  })
  
  const start = String(startId)
  const end = String(endId)
  
  const open = new Set([start])
  const cameFrom = new Map()
  const gScore = new Map()
  const fScore = new Map()
  
  gScore.set(start, 0)
  fScore.set(start, heuristic(nodeMap.get(start), nodeMap.get(end)))
  
  while (open.size > 0) {
    let current = null
    let minF = Infinity
    
    open.forEach(id => {
      const f = fScore.get(id) || Infinity
      if (f < minF) {
        minF = f
        current = id
      }
    })
    
    if (current === end) {
      return reconstructPath(cameFrom, end)
    }
    
    open.delete(current)
    const currentNode = nodeMap.get(current)
    
    if (!currentNode || !currentNode.neighbors) continue
    
    currentNode.neighbors.forEach(neighborId => {
      const neighbor = String(neighborId)
      const neighborNode = nodeMap.get(neighbor)
      
      if (!neighborNode) return
      
      const tentativeG = (gScore.get(current) || Infinity) + distance(currentNode, neighborNode)
      
      if (tentativeG < (gScore.get(neighbor) || Infinity)) {
        cameFrom.set(neighbor, current)
        gScore.set(neighbor, tentativeG)
        fScore.set(neighbor, tentativeG + heuristic(neighborNode, nodeMap.get(end)))
        
        if (!open.has(neighbor)) {
          open.add(neighbor)
        }
      }
    })
  }
  
  return null
}

const heuristic = (a, b) => {
  if (!a || !b) return Infinity
  const posA = a.pos || [a.x, a.y, a.z]
  const posB = b.pos || [b.x, b.y, b.z]
  return Math.sqrt(Math.pow(posA[0] - posB[0], 2) + Math.pow(posA[1] - posB[1], 2))
}

const distance = (a, b) => {
  if (!a || !b) return Infinity
  const posA = a.pos || [a.x, a.y, a.z]
  const posB = b.pos || [b.x, b.y, b.z]
  return Math.sqrt(Math.pow(posA[0] - posB[0], 2) + Math.pow(posA[1] - posB[1], 2))
}

const reconstructPath = (cameFrom, end) => {
  const path = [end]
  let current = end
  
  while (cameFrom.has(current)) {
    current = cameFrom.get(current)
    path.unshift(current)
  }
  
  return path
}

const focusBuilding = (building) => {
  if (sceneManager && building) {
    sceneManager.focusBuilding(building)
  }
}

const updateDeliveryPoints = (position) => {
}

defineExpose({
  startDelivery,
  focusBuilding,
  updateDeliveryPoints
})

onUnmounted(() => {
  if (sceneManager) {
    sceneManager.dispose()
  }
})
</script>

<style scoped>
.city-scene {
  width: 100%;
  height: 100%;
}
</style>
