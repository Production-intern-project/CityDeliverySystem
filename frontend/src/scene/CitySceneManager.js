import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader.js'

export class CitySceneManager {
  constructor(container) {
    this.container = container
    this.scene = null
    this.camera = null
    this.renderer = null
    this.controls = null
    this.cityModel = null
    this.roadNetwork = null
    this.vehicles = {}
    this.paths = {}
    this.markers = {}
    this.animationId = null
    this.modelScale = 1
    
    this.init()
  }

  init() {
    this.scene = new THREE.Scene()
    this.scene.background = new THREE.Color(0x0a0e17)
    
    this.camera = new THREE.PerspectiveCamera(
      60,
      this.container.clientWidth / this.container.clientHeight,
      100,
      20000
    )
    this.camera.position.set(800, 600, 800)
    
    this.renderer = new THREE.WebGLRenderer({ antialias: true, powerPreference: 'high-performance' })
    this.renderer.setSize(this.container.clientWidth, this.container.clientHeight)
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio, 1))
    this.renderer.shadowMap.enabled = false
    this.container.appendChild(this.renderer.domElement)
    
    this.controls = new OrbitControls(this.camera, this.renderer.domElement)
    this.controls.enableDamping = true
    this.controls.dampingFactor = 0.05
    this.controls.maxPolarAngle = Math.PI / 2.2
    this.controls.minDistance = 200
    this.controls.maxDistance = 2000
    
    this.addLighting()
    this.addGround()
    
    window.addEventListener('resize', () => this.onWindowResize())
    
    this.animate()
  }

  addLighting() {
    const ambientLight = new THREE.AmbientLight(0xffffff, 0.6)
    this.scene.add(ambientLight)
    
    const directionalLight = new THREE.DirectionalLight(0xffffff, 0.8)
    directionalLight.position.set(500, 800, 500)
    this.scene.add(directionalLight)
    
    const fillLight = new THREE.DirectionalLight(0x42a5f5, 0.3)
    fillLight.position.set(-300, 400, -300)
    this.scene.add(fillLight)
    
    const rimLight = new THREE.DirectionalLight(0xff6b6b, 0.2)
    rimLight.position.set(0, -200, 500)
    this.scene.add(rimLight)
  }

  addGround() {
    const geometry = new THREE.PlaneGeometry(8000, 8000)
    const material = new THREE.MeshBasicMaterial({ color: 0x0d1117 })
    const ground = new THREE.Mesh(geometry, material)
    ground.rotation.x = -Math.PI / 2
    ground.position.y = -10
    this.scene.add(ground)
    
    const gridHelper = new THREE.GridHelper(8000, 200, 0x1a2a3a, 0x0d1117)
    gridHelper.position.y = -9.9
    this.scene.add(gridHelper)
  }

  loadGLBModel(url) {
    return new Promise((resolve, reject) => {
      const loader = new GLTFLoader()
      loader.load(url, (gltf) => {
        this.cityModel = gltf.scene
        const box = new THREE.Box3().setFromObject(this.cityModel)
        const size = box.getSize(new THREE.Vector3())
        const center = box.getCenter(new THREE.Vector3())
        
        const maxDim = Math.max(size.x, size.y, size.z)
        this.modelScale = 8000 / maxDim * 0.3
        this.cityModel.scale.set(this.modelScale, this.modelScale, this.modelScale)
        
        this.cityModel.position.set(-center.x * this.modelScale, -10, -center.z * this.modelScale)
        
        this.scene.add(this.cityModel)
        resolve(gltf)
      }, undefined, reject)
    })
  }

  renderRoadNetwork(nodes, edges) {
    if (this.roadNetwork) {
      this.scene.remove(this.roadNetwork)
    }
    
    this.roadNetwork = new THREE.Group()
    
    const nodeMap = new Map()
    nodes.forEach(node => {
      const nodeId = String(node.nodeId || node.id)
      nodeMap.set(nodeId, { 
        x: (node.x || 0) * this.modelScale, 
        y: (node.y || 0) * this.modelScale, 
        z: (node.z || 0) * this.modelScale 
      })
    })
    
    const roadPoints = []
    edges.forEach(edge => {
      const fromNodeId = String(edge.fromNode || edge.from)
      const toNodeId = String(edge.toNode || edge.to)
      const from = nodeMap.get(fromNodeId)
      const to = nodeMap.get(toNodeId)
      if (from && to) {
        roadPoints.push(new THREE.Vector3(from.x, -5, from.y))
        roadPoints.push(new THREE.Vector3(to.x, -5, to.y))
      }
    })
    
    if (roadPoints.length === 0) {
      console.warn('No road points generated, road network might be empty')
      return
    }
    
    const geometry = new THREE.BufferGeometry().setFromPoints(roadPoints)
    const material = new THREE.LineBasicMaterial({ color: 0x42a5f5, transparent: true, opacity: 0.8 })
    const roadLines = new THREE.LineSegments(geometry, material)
    this.roadNetwork.add(roadLines)
    
    this.scene.add(this.roadNetwork)
  }

  renderRoadNetworkFromJSON(data) {
    if (this.roadNetwork) {
      this.scene.remove(this.roadNetwork)
    }
    
    this.roadNetwork = new THREE.Group()
    
    let nodesObj = null
    
    if (data.nodes && typeof data.nodes === 'object' && !Array.isArray(data.nodes)) {
      nodesObj = data.nodes
    } else if (typeof data === 'object' && !Array.isArray(data)) {
      nodesObj = data
    }
    
    if (!nodesObj) {
      console.warn('No valid road network data found')
      return
    }
    
    const nodes = Object.values(nodesObj)
    const nodeMap = new Map()
    
    nodes.forEach(node => {
      if (!node) return
      const id = String(node.id)
      const pos = node.pos || [node.x, node.y, node.z]
      nodeMap.set(id, { x: pos[0] * this.modelScale, y: pos[1] * this.modelScale, z: (pos[2] || 0) * this.modelScale })
    })
    
    const roadPoints = []
    
    nodes.forEach(node => {
      if (!node) return
      const fromId = String(node.id)
      const from = nodeMap.get(fromId)
      if (!from) return
      
      const neighbors = node.neighbors || node.connections || []
      neighbors.forEach(neighborId => {
        const toId = String(neighborId)
        const to = nodeMap.get(toId)
        if (to && fromId < toId) {
          roadPoints.push(new THREE.Vector3(from.x, -5, from.y))
          roadPoints.push(new THREE.Vector3(to.x, -5, to.y))
        }
      })
    })
    
    if (roadPoints.length === 0) {
      console.warn('No road points generated')
      return
    }
    
    const geometry = new THREE.BufferGeometry().setFromPoints(roadPoints)
    const material = new THREE.LineBasicMaterial({ color: 0x42a5f5, transparent: true, opacity: 0.8 })
    const roadLines = new THREE.LineSegments(geometry, material)
    this.roadNetwork.add(roadLines)
    
    this.scene.add(this.roadNetwork)
  }

  createMarker(position, color, size = 10) {
    const geometry = new THREE.ConeGeometry(size, size * 2, 8)
    const material = new THREE.MeshBasicMaterial({ color })
    const marker = new THREE.Mesh(geometry, material)
    marker.position.set(position.x, position.y + size, position.z)
    marker.rotation.x = Math.PI
    return marker
  }

  addMarker(id, position, color) {
    this.removeMarker(id)
    const marker = this.createMarker(position, color)
    this.markers[id] = marker
    this.scene.add(marker)
  }

  removeMarker(id) {
    if (this.markers[id]) {
      this.scene.remove(this.markers[id])
      this.markers[id].geometry.dispose()
      this.markers[id].material.dispose()
      delete this.markers[id]
    }
  }

  createPath(points, color, isRoute = false) {
    const pathPoints = points.map(p => new THREE.Vector3(p.x * this.modelScale, -5, p.y * this.modelScale))
    
    if (isRoute) {
      const curve = new THREE.CatmullRomCurve3(pathPoints)
      const geometry = new THREE.TubeGeometry(curve, 100, 5, 8, false)
      const material = new THREE.MeshBasicMaterial({ 
        color: color, 
        transparent: true, 
        opacity: 0.9,
        side: THREE.DoubleSide
      })
      return new THREE.Mesh(geometry, material)
    }
    
    const geometry = new THREE.BufferGeometry().setFromPoints(pathPoints)
    const material = new THREE.LineBasicMaterial({ color, transparent: true, opacity: 0.9 })
    return new THREE.Line(geometry, material)
  }

  addPath(id, points, color) {
    this.removePath(id)
    const isRoute = id === 'planned-route'
    const path = this.createPath(points, color, isRoute)
    this.paths[id] = path
    this.scene.add(path)
  }

  removePath(id) {
    if (this.paths[id]) {
      this.scene.remove(this.paths[id])
      this.paths[id].geometry.dispose()
      this.paths[id].material.dispose()
      delete this.paths[id]
    }
  }

  createVehicle(type) {
    let geometry, material
    
    if (type === 'AGV') {
      geometry = new THREE.BoxGeometry(6, 3, 10)
      material = new THREE.MeshBasicMaterial({ color: 0x4ade80 })
    } else {
      geometry = new THREE.CylinderGeometry(2, 2, 4, 8)
      material = new THREE.MeshBasicMaterial({ color: 0x60a5fa })
    }
    
    const vehicle = new THREE.Mesh(geometry, material)
    return vehicle
  }

  addVehicle(id, type, position) {
    this.removeVehicle(id)
    const vehicle = this.createVehicle(type)
    
    // 位置已经经过modelScale处理
    const x = position.x * (typeof position.x === 'number' && position.x > 100 ? 1 : this.modelScale)
    const y = position.y * (typeof position.y === 'number' && position.y > 100 ? 1 : this.modelScale)
    const z = position.z || 0
    
    if (type === 'AGV') {
      vehicle.position.set(x, 10, y)
    } else {
      vehicle.position.set(x, z * this.modelScale + 50, y)
    }
    
    this.vehicles[id] = { mesh: vehicle, type, path: null, progress: 0 }
    this.scene.add(vehicle)
  }

  removeVehicle(id) {
    if (this.vehicles[id]) {
      this.scene.remove(this.vehicles[id].mesh)
      this.vehicles[id].mesh.geometry.dispose()
      this.vehicles[id].mesh.material.dispose()
      delete this.vehicles[id]
    }
  }

  updateVehiclePosition(id, position) {
    if (this.vehicles[id]) {
      this.vehicles[id].mesh.position.set(position.x, position.y, position.z)
    }
  }

  renderRoute(pathPoints) {
    this.removePath('planned-route')
    this.removeMarker('route-start')
    this.removeMarker('route-end')
    
    if (!pathPoints || pathPoints.length === 0) {
      return
    }
    
    const points = pathPoints.map(p => ({
      x: typeof p.x === 'number' ? p.x : (p[0] || 0),
      y: typeof p.y === 'number' ? p.y : (p[1] || 0),
      z: typeof p.z === 'number' ? p.z : (p[2] || 0)
    }))
    
    this.addPath('planned-route', points, 0xff6b6b)
    
    const startPoint = points[0]
    const endPoint = points[points.length - 1]
    
    this.addMarker('route-start', { x: startPoint.x * this.modelScale, y: 0, z: startPoint.y * this.modelScale }, 0x4ade80)
    this.addMarker('route-end', { x: endPoint.x * this.modelScale, y: 0, z: endPoint.y * this.modelScale }, 0xf87171)
  }

  animateVehicle(id, pathPoints, speed = 0.001) {
    if (!this.vehicles[id]) return
    
    const vehicleData = this.vehicles[id]
    vehicleData.path = pathPoints
    vehicleData.progress = 0
    
    const animateStep = () => {
      if (!vehicleData.path || vehicleData.progress >= 1) {
        return
      }
      
      vehicleData.progress += speed
      
      const totalPoints = vehicleData.path.length
      const rawIndex = vehicleData.progress * (totalPoints - 1)
      const idx = Math.min(Math.floor(rawIndex), totalPoints - 1)
      const t = rawIndex - idx
      
      const p1 = vehicleData.path[idx]
      const p2 = vehicleData.path[Math.min(idx + 1, totalPoints - 1)]
      
      if (!p1 || !p2) {
        return
      }
      
      const x = p1.x + (p2.x - p1.x) * t
      const y = p1.y + (p2.y - p1.y) * t
      const z = p1.z + (p2.z - p1.z) * t
      
      // AGV沿地面移动，无人机在空中飞行
      if (vehicleData.type === 'AGV') {
        vehicleData.mesh.position.set(x * this.modelScale, 10, y * this.modelScale)
      } else {
        vehicleData.mesh.position.set(x * this.modelScale, z * this.modelScale + 50, y * this.modelScale)
      }
      
      if (vehicleData.progress < 1) {
        requestAnimationFrame(animateStep)
      }
    }
    
    animateStep()
  }

  focusBuilding(building) {
    if (!building) return
    
    const targetPos = new THREE.Vector3(building.x * this.modelScale, building.height * this.modelScale / 2, building.y * this.modelScale)
    
    const startPos = this.camera.position.clone()
    const startTarget = this.controls.target.clone()
    
    const duration = 1000
    const startTime = Date.now()
    
    const animate = () => {
      const elapsed = Date.now() - startTime
      const progress = Math.min(elapsed / duration, 1)
      
      this.camera.position.lerpVectors(startPos, targetPos.clone().add(new THREE.Vector3(200 * this.modelScale, 150 * this.modelScale, 200 * this.modelScale)), progress)
      this.controls.target.lerpVectors(startTarget, targetPos, progress)
      this.controls.update()
      
      if (progress < 1) {
        requestAnimationFrame(animate)
      }
    }
    
    animate()
  }

  onWindowResize() {
    this.camera.aspect = this.container.clientWidth / this.container.clientHeight
    this.camera.updateProjectionMatrix()
    this.renderer.setSize(this.container.clientWidth, this.container.clientHeight)
  }

  animate() {
    this.animationId = requestAnimationFrame(() => this.animate())
    this.controls.update()
    this.renderer.render(this.scene, this.camera)
  }

  dispose() {
    cancelAnimationFrame(this.animationId)
    window.removeEventListener('resize', () => this.onWindowResize())
    
    if (this.controls) {
      this.controls.dispose()
    }
    
    if (this.renderer) {
      this.renderer.dispose()
      this.container.removeChild(this.renderer.domElement)
    }
    
    Object.values(this.markers).forEach(m => {
      m.geometry.dispose()
      m.material.dispose()
    })
    
    Object.values(this.paths).forEach(p => {
      p.geometry.dispose()
      p.material.dispose()
    })
    
    Object.values(this.vehicles).forEach(v => {
      v.mesh.geometry.dispose()
      v.mesh.material.dispose()
    })
    
    if (this.roadNetwork) {
      this.roadNetwork.traverse(obj => {
        if (obj.geometry) obj.geometry.dispose()
        if (obj.material) obj.material.dispose()
      })
    }
  }
}