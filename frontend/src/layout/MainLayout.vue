<template>
  <el-container class="main-layout">
    <!-- Three.js 画布 -->
    <canvas id="layoutThreeBg" style="position:fixed;inset:0;pointer-events:none;z-index:0"></canvas>
    <!-- 胶片 -->
    <div class="film-grain"></div>
    <!-- 背景动画 -->
    <div class="bg-dots"></div>
    <div class="bg-cinema" ref="bgRef">
      <div class="bg-orb" v-for="i in 3" :key="'o'+i" :style="{animationDelay:-i*5+'s'}"></div>
      <div class="light-beam" v-for="i in 3" :key="'b'+i" :style="{left:(18+i*32)+'%',animationDelay:-i*7+'s'}"></div>
    </div>

    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo" @click="$router.push('/dashboard')">
        <span class="logo-mark">S·C</span>
      </div>
      <el-menu :default-active="$route.path" :collapse="isCollapse" router background-color="transparent" text-color="#8a827c" active-text-color="#b8944f" class="side-menu">
        <el-menu-item index="/dashboard"><el-icon><DataBoard /></el-icon><template #title>数据看板</template></el-menu-item>
        <el-menu-item index="/scene3d"><el-icon><Monitor /></el-icon><template #title>3D城市</template></el-menu-item>
        <el-menu-item index="/orders"><el-icon><Document /></el-icon><template #title>订单管理</template></el-menu-item>
        <el-menu-item index="/resources"><el-icon><Van /></el-icon><template #title>配送资源</template></el-menu-item>
        <el-menu-item index="/buildings"><el-icon><OfficeBuilding /></el-icon><template #title>建筑管理</template></el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" /><Expand v-else />
          </el-icon>
          <span class="page-title">{{ pageTitle }}</span>
        </div>
        <div class="header-right">
          <span class="greeting">{{ userStore.userInfo.username }}</span>
          <el-tag size="small" effect="plain" :type="tagType">{{ roleText }}</el-tag>
          <el-button class="logout-btn" text @click="handleLogout">
            <el-icon><SwitchButton /></el-icon><span>退出</span>
          </el-button>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { DataBoard, Monitor, Document, Van, OfficeBuilding, Fold, Expand, SwitchButton } from '@element-plus/icons-vue'
import * as THREE from 'three'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)
const bgRef = ref(null)

const roleText = computed(() => {
  const roleMap = { ADMIN: '管理员', USER: '用户' }
  return roleMap[userStore.userInfo.role] || userStore.userInfo.role || '管理员'
})
const tagType = computed(() => {
  const typeMap = { ADMIN: 'danger', USER: 'primary' }
  return typeMap[userStore.userInfo.role] || 'primary'
})
const pageTitle = computed(() => {
  const titles = {
    '/dashboard': '数据看板', '/scene3d': '3D城市', '/orders': '订单管理',
    '/resources': '配送资源', '/buildings': '建筑管理',
  }
  return titles[route.path] || ''
})
function handleLogout() { userStore.logout(); router.push('/login') }

let layoutThreeInited = false
function initLayoutThree() {
  if (layoutThreeInited) return; layoutThreeInited = true
  const canvas = document.getElementById('layoutThreeBg')
  if (!canvas) return
  const renderer = new THREE.WebGLRenderer({ canvas, antialias: true, alpha: true })
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
  renderer.setSize(window.innerWidth, window.innerHeight)
  const scene = new THREE.Scene()
  const camera = new THREE.PerspectiveCamera(60, window.innerWidth / window.innerHeight, 0.1, 100)
  camera.position.z = 28

  const models = []
  const mg = new THREE.MeshBasicMaterial({ color: 0xb8944f, wireframe: true, transparent: true, opacity: 0.2 })
  const mw = new THREE.MeshBasicMaterial({ color: 0xc06a4a, wireframe: true, transparent: true, opacity: 0.16 })
  const sg = new THREE.MeshBasicMaterial({ color: 0xb8944f, transparent: true, opacity: 0.05 })
  const sw = new THREE.MeshBasicMaterial({ color: 0xc06a4a, transparent: true, opacity: 0.04 })

  const knot = new THREE.Mesh(new THREE.TorusKnotGeometry(2.8, 0.45, 120, 14), mg.clone())
  knot.position.set(-9, 3, -5); scene.add(knot); models.push({ mesh: knot, orig: knot.position.clone(), rs: { x: 0.006, y: 0.009, z: 0.003 }, mat: knot.material, pulse: 0 })

  const ico = new THREE.Mesh(new THREE.IcosahedronGeometry(2.3, 1), mw.clone())
  ico.position.set(9, -4, -7); scene.add(ico); models.push({ mesh: ico, orig: ico.position.clone(), rs: { x: 0.008, y: 0.011, z: 0.005 }, mat: ico.material, pulse: 1.5 })

  const oct = new THREE.Mesh(new THREE.OctahedronGeometry(2, 0), mg.clone())
  oct.position.set(11, 5, -10); scene.add(oct); models.push({ mesh: oct, orig: oct.position.clone(), rs: { x: 0.01, y: 0.006, z: 0.008 }, mat: oct.material, pulse: 2 })

  for (let i = 0; i < 10; i++) {
    const s = Math.random() * 0.8 + 0.3, g = Math.random() > 0.5 ? new THREE.IcosahedronGeometry(s, 0) : new THREE.OctahedronGeometry(s, 0)
    const m = new THREE.Mesh(g, Math.random() > 0.5 ? sg.clone() : sw.clone())
    m.position.set((Math.random() - 0.5) * 26, (Math.random() - 0.5) * 20, (Math.random() - 0.5) * 20 - 4)
    scene.add(m); models.push({ mesh: m, orig: m.position.clone(), rs: { x: Math.random() * 0.016, y: Math.random() * 0.016, z: Math.random() * 0.016 }, mat: m.material, pulse: Math.random() * 3 })
  }

  const COUNT = 4000, geo = new THREE.BufferGeometry()
  const pos = new Float32Array(COUNT * 3), colors = new Float32Array(COUNT * 3), origs = new Float32Array(COUNT * 3)
  const goldR = 0.722, goldG = 0.58, goldB = 0.31, warmR = 0.753, warmG = 0.416, warmB = 0.29
  for (let i = 0; i < COUNT; i++) {
    const r = Math.random() * 22 + 3, th = Math.random() * Math.PI * 2, ph = Math.acos(2 * Math.random() - 1)
    pos[i * 3] = r * Math.sin(ph) * Math.cos(th); pos[i * 3 + 1] = r * Math.sin(ph) * Math.sin(th); pos[i * 3 + 2] = r * Math.cos(ph)
    origs[i * 3] = pos[i * 3]; origs[i * 3 + 1] = pos[i * 3 + 1]; origs[i * 3 + 2] = pos[i * 3 + 2]
    const t = Math.random(); colors[i * 3] = goldR + (warmR - goldR) * t; colors[i * 3 + 1] = goldG + (warmG - goldG) * t; colors[i * 3 + 2] = goldB + (warmB - goldB) * t
  }
  geo.setAttribute('position', new THREE.BufferAttribute(pos, 3)); geo.setAttribute('color', new THREE.BufferAttribute(colors, 3))
  const pm = new THREE.PointsMaterial({ size: 0.09, vertexColors: true, blending: THREE.AdditiveBlending, depthWrite: false, transparent: true, opacity: 0.4, map: (() => { const c = document.createElement('canvas'); c.width = 20; c.height = 20; const ctx = c.getContext('2d'); const g = ctx.createRadialGradient(10, 10, 0, 10, 10, 10); g.addColorStop(0, 'rgba(255,255,255,1)'); g.addColorStop(0.2, 'rgba(255,255,255,0.7)'); g.addColorStop(0.5, 'rgba(255,220,180,0.3)'); g.addColorStop(1, 'rgba(255,255,255,0)'); ctx.fillStyle = g; ctx.fillRect(0, 0, 20, 20); return new THREE.CanvasTexture(c) })() })
  const pts = new THREE.Points(geo, pm); scene.add(pts)

  const m3 = new THREE.Vector3(); let mn = { x: 0, y: 0 }, msx = 0, msy = 0
  document.addEventListener('mousemove', e => { mn.x = (e.clientX / window.innerWidth) * 2 - 1; mn.y = -(e.clientY / window.innerHeight) * 2 + 1 })
  function anim() {
    requestAnimationFrame(anim)
    msx += (mn.x - msx) * 0.05; msy += (mn.y - msy) * 0.05; m3.set(msx * 16, msy * 11, 0)
    const pa = geo.attributes.position.array, ca = geo.attributes.color.array
    for (let i = 0; i < COUNT; i++) {
      const ix = i * 3, iy = i * 3 + 1, iz = i * 3 + 2, ox = origs[ix], oy = origs[iy], oz = origs[iz]
      const dx = pa[ix] - m3.x, dy = pa[iy] - m3.y, dz = pa[iz] - m3.z, dist = Math.sqrt(dx * dx + dy * dy + dz * dz)
      if (dist < 5) {
        const force = (1 - dist / 5), pf = force * force * 10, nx = dx / (dist + 0.001), ny = dy / (dist + 0.001), nz = dz / (dist + 0.001)
        pa[ix] += (ox + nx * pf - pa[ix]) * 0.2; pa[iy] += (oy + ny * pf - pa[iy]) * 0.2; pa[iz] += (oz + nz * pf - pa[iz]) * 0.2
        const b = force * 0.5 + 0.5; ca[ix] = goldR * b + warmR * (1 - b); ca[iy] = goldG * b + warmG * (1 - b); ca[iz] = goldB * b + warmB * (1 - b)
      } else { pa[ix] += (ox - pa[ix]) * 0.04; pa[iy] += (oy - pa[iy]) * 0.04; pa[iz] += (oz - pa[iz]) * 0.04 }
    }
    geo.attributes.position.needsUpdate = true; geo.attributes.color.needsUpdate = true; pts.rotation.y += 0.0004; pts.rotation.x += 0.00015
    models.forEach((m, i) => {
      m.mesh.rotation.x += m.rs.x; m.mesh.rotation.y += m.rs.y; m.mesh.rotation.z += m.rs.z
      const t = Date.now() * 0.001; m.mesh.position.y = m.orig.y + Math.sin(t * 0.7 + i * 0.6) * 1.2; m.mesh.position.x = m.orig.x + Math.cos(t * 0.5 + i * 0.4) * 0.6
      const dx = m.mesh.position.x - m3.x, dy = m.mesh.position.y - m3.y, dz = m.mesh.position.z - m3.z, d = Math.sqrt(dx * dx + dy * dy + dz * dz)
      if (d < 7) { const f = (1 - d / 7); m.mesh.position.x += (dx / (d + 0.001)) * f * 0.06; m.mesh.position.y += (dy / (d + 0.001)) * f * 0.06; m.mesh.rotation.x += f * 0.03; m.mesh.rotation.y += f * 0.03; if (m.mat.opacity !== undefined) m.mat.opacity = Math.min(0.4, 0.05 + f * 0.14) }
      else { if (m.mat.opacity !== undefined && m.mat.opacity > 0.05) m.mat.opacity *= 0.97 }
      m.mesh.scale.setScalar(1 + Math.sin(t * 2 + m.pulse) * 0.06)
    })
    renderer.render(scene, camera)
  }
  anim()
  window.addEventListener('resize', () => { renderer.setSize(window.innerWidth, window.innerHeight); camera.aspect = window.innerWidth / window.innerHeight; camera.updateProjectionMatrix() })
}

onMounted(() => {
  const bg = bgRef.value; if (!bg) return
  for (let i = 0; i < 20; i++) {
    const d = document.createElement('div')
    d.style.cssText = `position:absolute;border-radius:50%;background:rgba(184,148,79,0.08);left:${Math.random()*100}%;width:${Math.random()*2+1}px;height:${Math.random()*14+4}px;animation:moteFloat ${Math.random()*18+10}s linear infinite;animation-delay:${Math.random()*10}s`
    bg.appendChild(d)
  }
  initLayoutThree()
  document.addEventListener('click', e => {
    if (e.target.closest('.sidebar,.header')) return
    const b = document.createElement('div')
    b.style.cssText = `position:fixed;pointer-events:none;z-index:9996;left:${e.clientX}px;top:${e.clientY}px`
    for (let i = 0; i < 8; i++) {
      const d = document.createElement('div')
      const a = Math.random() * Math.PI * 2, r = Math.random() * 25 + 10
      d.style.cssText = `position:absolute;width:2px;height:2px;background:#b8944f;border-radius:50%;animation:burstOut 0.8s ease-out forwards;--bx:${Math.cos(a)*r}px;--by:${Math.sin(a)*r}px`
      b.appendChild(d)
    }
    document.body.appendChild(b); setTimeout(() => b.remove(), 800)
  })
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Noto+Serif+SC:wght@300;400;600;700&family=Playfair+Display:wght@400;600;700;900&display=swap');

.main-layout { height: 100vh; font-family: 'Noto Serif SC', 'SimSun', serif; position: relative }

/* 背景动画 */
.film-grain { position: fixed; inset: 0; pointer-events: none; z-index: 9998; opacity: 0.012; mix-blend-mode: multiply; background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)'/%3E%3C/svg%3E"); animation: grain 0.5s steps(10) infinite }
@keyframes grain { 0%{transform:translate(0,0)} 25%{transform:translate(-2px,1px)} 50%{transform:translate(1px,-1px)} 75%{transform:translate(-1px,-2px)} 100%{transform:translate(2px,1px)} }
.bg-dots { position: fixed; inset: 0; pointer-events: none; z-index: 0; opacity: 0.02; background-image: radial-gradient(circle, #1a1815 1px, transparent 1px); background-size: 36px 36px; animation: dotsShift 30s linear infinite }
@keyframes dotsShift { 0%{transform:translate(0,0)} 100%{transform:translate(36px,36px)} }
.bg-cinema { position: fixed; inset: 0; pointer-events: none; z-index: 0; overflow: hidden }
.bg-orb { position: absolute; border-radius: 50%; filter: blur(100px); animation: orbFloat 16s ease-in-out infinite; opacity: 0.3 }
.bg-orb:nth-child(1) { width: 500px; height: 500px; background: radial-gradient(circle, rgba(184,148,79,0.06), transparent); top: -10%; left: -5% }
.bg-orb:nth-child(2) { width: 400px; height: 400px; background: radial-gradient(circle, rgba(192,106,74,0.05), transparent); bottom: -10%; right: -5% }
.bg-orb:nth-child(3) { width: 300px; height: 300px; background: radial-gradient(circle, rgba(184,148,79,0.04), transparent); top: 55%; left: 60% }
@keyframes orbFloat { 0%,100%{transform:translate(0,0) scale(1)} 25%{transform:translate(30px,-20px) scale(1.15)} 50%{transform:translate(-20px,15px) scale(0.9)} 75%{transform:translate(-30px,-10px) scale(1.1)} }
.light-beam { position: absolute; width: 1px; height: 130vh; background: linear-gradient(transparent, rgba(184,148,79,0.04), transparent); animation: beamSweep 22s ease-in-out infinite; transform-origin: top center }
@keyframes beamSweep { 0%,100%{opacity:0;transform:rotate(-5deg)} 25%{opacity:0.3;transform:rotate(3deg)} 50%{opacity:0.04;transform:rotate(-2deg)} 75%{opacity:0.25;transform:rotate(4deg)} }

/* 侧边栏 */
.sidebar { background: #fff; border-right: 1px solid rgba(0,0,0,0.05); transition: width 0.5s cubic-bezier(0.16,1,0.3,1); overflow: hidden; position: relative; z-index: 1 }
.logo { height: 64px; display: flex; align-items: center; justify-content: center; cursor: pointer; border-bottom: 1px solid rgba(0,0,0,0.03); transition: background 0.3s }
.logo:hover { background: #faf7f2 }
.logo-mark { font-family: 'Playfair Display', serif; font-size: 20px; font-weight: 900; letter-spacing: 4px; background: linear-gradient(180deg, #b8944f, #c06a4a); -webkit-background-clip: text; -webkit-text-fill-color: transparent }
.side-menu { border-right: none !important }
.side-menu :deep(.el-menu-item) { margin: 2px 8px; border-radius: 0; height: 42px; line-height: 42px; font-size: 13px; letter-spacing: 1px; font-weight: 300; transition: all 0.4s }
.side-menu :deep(.el-menu-item:hover) { background: #faf7f2; color: #b8944f }
.side-menu :deep(.el-menu-item.is-active) { background: transparent; color: #b8944f; font-weight: 600 }
.side-menu :deep(.el-menu-item.is-active::after) { content: ''; position: absolute; right: 0; top: 50%; transform: translateY(-50%); width: 2px; height: 18px; background: #b8944f }

/* 顶栏 */
.header { display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid rgba(0,0,0,0.03); background: rgba(255,255,255,0.95); backdrop-filter: blur(20px); padding: 0 24px; height: 56px; position: relative; z-index: 1 }
.header-left { display: flex; align-items: center; gap: 12px }
.collapse-btn { font-size: 18px; cursor: pointer; color: #8a827c; padding: 6px; border-radius: 4px; transition: all 0.3s }
.collapse-btn:hover { color: #1a1815 }
.page-title { font-size: 14px; font-weight: 400; color: #1a1815; letter-spacing: 2px }
.header-right { display: flex; align-items: center; gap: 12px }
.greeting { font-size: 12px; color: #8a827c; letter-spacing: 1px }
.logout-btn { color: #8a827c !important; font-size: 12px; padding: 4px 10px; letter-spacing: 1px; transition: all 0.3s }
.logout-btn:hover { color: #c06a4a !important }

/* 内容 */
.main-content { background: #faf7f2; overflow-y: auto; padding: 24px; position: relative; z-index: 1 }

.fade-slide-enter-active, .fade-slide-leave-active { transition: all 0.35s cubic-bezier(0.16,1,0.3,1) }
.fade-slide-enter-from { opacity: 0; transform: translateY(10px) }
.fade-slide-leave-to { opacity: 0; transform: translateY(-6px) }
</style>