<template>
  <div class="login-page">
    <canvas id="loginThreeBg" style="position:fixed;inset:0;pointer-events:none;z-index:0"></canvas>
    <div class="cursor" ref="cursorRef"></div>
    <div class="cursor-dot" ref="cursorDotRef"></div>
    <div class="film-grain"></div>
    <div class="bg-dots"></div>
    <div class="bg-cinema" ref="bgRef">
      <div class="bg-orb" v-for="i in 3" :key="'orb'+i" :style="{animationDelay:-i*5+'s'}"></div>
      <div class="light-beam" v-for="i in 3" :key="'beam'+i" :style="{left:(18+i*32)+'%',animationDelay:-i*7+'s'}"></div>
      <div class="bg-geo" v-for="i in 3" :key="'geo'+i" :style="{animationDelay:-i*8+'s'}"></div>
    </div>

    <div class="login-card">
      <div class="card-left">
        <div class="brand-block">
          <div class="brand-mark">S·C</div>
          <h1>SmartCity</h1>
          <div class="brand-line"></div>
          <p class="brand-tagline">城市智能配送系统</p>
          <p class="brand-sub">Digital Twin Delivery Platform</p>
        </div>
      </div>
      <div class="card-right">
        <div class="form-block">
          <div class="form-eyebrow">WELCOME BACK</div>
          <h2>登录</h2>
          <p class="form-desc">进入您的管理后台</p>
          <el-form :model="form" :rules="rules" ref="formRef" @submit.prevent="handleLogin" class="cinema-form">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" size="large" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <el-form-item>
              <el-button class="cinema-btn" size="large" :loading="loading" native-type="submit" data-hover>
                <span v-if="!loading">登 录</span>
              </el-button>
            </el-form-item>
          </el-form>
          <p class="form-footer">还没有账号？<router-link to="/register">立即注册</router-link></p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import * as THREE from 'three'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const bgRef = ref(null)
const cursorRef = ref(null)
const cursorDotRef = ref(null)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    console.error('Login failed:', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const bg = bgRef.value
  if (!bg) return
  for (let i = 0; i < 30; i++) {
    const d = document.createElement('div')
    d.style.cssText = `position:absolute;border-radius:50%;background:rgba(184,148,79,0.1);left:${Math.random()*100}%;width:${Math.random()*3+1}px;height:${Math.random()*16+5}px;animation:moteFloat ${Math.random()*18+10}s linear infinite;animation-delay:${Math.random()*10}s`
    bg.appendChild(d)
  }

  initThreeBg()

  const c = cursorRef.value
  const cd = cursorDotRef.value
  if (!c || !cd) return
  let mx = 0, my = 0, cx = 0, cy = 0
  document.addEventListener('mousemove', e => {
    mx = e.clientX
    my = e.clientY
    cd.style.left = mx + 'px'
    cd.style.top = my + 'px'
  })
  function anim() {
    cx += (mx - cx) * 0.15
    cy += (my - cy) * 0.15
    c.style.left = cx + 'px'
    c.style.top = cy + 'px'
    requestAnimationFrame(anim)
  }
  anim()

  let tt = 0
  document.addEventListener('mousemove', e => {
    const n = Date.now()
    if (n - tt < 40) return
    tt = n
    const t = document.createElement('div')
    t.style.cssText = `position:fixed;width:5px;height:5px;background:#b8944f;border-radius:50%;pointer-events:none;z-index:9999;left:${e.clientX}px;top:${e.clientY}px;animation:trailFade 0.7s ease-out forwards`
    document.body.appendChild(t)
    setTimeout(() => t.remove(), 700)
  })

  document.querySelectorAll('a,button,[data-hover]').forEach(el => {
    el.addEventListener('mouseenter', () => c.classList.add('hover'))
    el.addEventListener('mouseleave', () => c.classList.remove('hover'))
  })

  document.addEventListener('click', e => {
    const b = document.createElement('div')
    b.style.cssText = `position:fixed;pointer-events:none;z-index:9996;left:${e.clientX}px;top:${e.clientY}px`
    for (let i = 0; i < 10; i++) {
      const d = document.createElement('div')
      const a = Math.random() * Math.PI * 2
      const r = Math.random() * 35 + 15
      d.style.cssText = `position:absolute;width:3px;height:3px;background:#b8944f;border-radius:50%;animation:burstOut 1s ease-out forwards;--bx:${Math.cos(a)*r}px;--by:${Math.sin(a)*r}px`
      b.appendChild(d)
    }
    document.body.appendChild(b)
    setTimeout(() => b.remove(), 1000)
  })
})

function initThreeBg() {
  const canvas = document.getElementById('loginThreeBg')
  if (!canvas) return
  const renderer = new THREE.WebGLRenderer({ canvas, antialias: true, alpha: true })
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
  renderer.setSize(window.innerWidth, window.innerHeight)
  const scene = new THREE.Scene()
  const camera = new THREE.PerspectiveCamera(60, window.innerWidth / window.innerHeight, 0.1, 100)
  camera.position.z = 28

  const goldR = 0.722, goldG = 0.58, goldB = 0.31
  const warmR = 0.753, warmG = 0.416, warmB = 0.29
  const models = []

  const knot = new THREE.Mesh(
    new THREE.TorusKnotGeometry(3, 0.5, 150, 16),
    new THREE.MeshBasicMaterial({ color: 0xb8944f, wireframe: true, transparent: true, opacity: 0.28 })
  )
  knot.position.set(-9, 2, -4)
  scene.add(knot)
  models.push({ mesh: knot, orig: knot.position.clone(), rs: { x: 0.007, y: 0.01, z: 0.004 }, mat: knot.material, pulse: 0 })

  const ico = new THREE.Mesh(
    new THREE.IcosahedronGeometry(2.5, 2),
    new THREE.MeshBasicMaterial({ color: 0xc06a4a, wireframe: true, transparent: true, opacity: 0.22 })
  )
  ico.position.set(9, -4, -6)
  scene.add(ico)
  models.push({ mesh: ico, orig: ico.position.clone(), rs: { x: 0.009, y: 0.013, z: 0.006 }, mat: ico.material, pulse: 1.5 })

  const oct = new THREE.Mesh(
    new THREE.OctahedronGeometry(2.2, 0),
    new THREE.MeshBasicMaterial({ color: 0xb8944f, wireframe: true, transparent: true, opacity: 0.28 })
  )
  oct.position.set(11, 5, -9)
  scene.add(oct)
  models.push({ mesh: oct, orig: oct.position.clone(), rs: { x: 0.011, y: 0.007, z: 0.009 }, mat: oct.material, pulse: 3 })

  const torus = new THREE.Mesh(
    new THREE.TorusGeometry(3.5, 0.2, 40, 100),
    new THREE.MeshBasicMaterial({ color: 0xc06a4a, wireframe: true, transparent: true, opacity: 0.22 })
  )
  torus.position.set(-8, -6, -8)
  scene.add(torus)
  models.push({ mesh: torus, orig: torus.position.clone(), rs: { x: 0.005, y: 0.016, z: 0.003 }, mat: torus.material, pulse: 2 })

  for (let i = 0; i < 14; i++) {
    const s = Math.random() * 0.9 + 0.3
    const g = Math.random() > 0.5 ? new THREE.IcosahedronGeometry(s, 0) : new THREE.OctahedronGeometry(s, 0)
    const m = new THREE.Mesh(g, new THREE.MeshBasicMaterial({ color: Math.random() > 0.5 ? 0xb8944f : 0xc06a4a, transparent: true, opacity: 0.07 }))
    m.position.set((Math.random() - 0.5) * 24, (Math.random() - 0.5) * 18, (Math.random() - 0.5) * 18 - 4)
    scene.add(m)
    models.push({ mesh: m, orig: m.position.clone(), rs: { x: Math.random() * 0.018, y: Math.random() * 0.018, z: Math.random() * 0.018 }, mat: m.material, pulse: Math.random() * 3 })
  }

  const COUNT = 5000
  const geo = new THREE.BufferGeometry()
  const pos = new Float32Array(COUNT * 3)
  const colors = new Float32Array(COUNT * 3)
  const origs = new Float32Array(COUNT * 3)
  for (let i = 0; i < COUNT; i++) {
    const r = Math.random() * 22 + 3
    const th = Math.random() * Math.PI * 2
    const ph = Math.acos(2 * Math.random() - 1)
    pos[i * 3] = r * Math.sin(ph) * Math.cos(th)
    pos[i * 3 + 1] = r * Math.sin(ph) * Math.sin(th)
    pos[i * 3 + 2] = r * Math.cos(ph)
    origs[i * 3] = pos[i * 3]
    origs[i * 3 + 1] = pos[i * 3 + 1]
    origs[i * 3 + 2] = pos[i * 3 + 2]
    const t = Math.random()
    colors[i * 3] = goldR + (warmR - goldR) * t
    colors[i * 3 + 1] = goldG + (warmG - goldG) * t
    colors[i * 3 + 2] = goldB + (warmB - goldB) * t
  }
  geo.setAttribute('position', new THREE.BufferAttribute(pos, 3))
  geo.setAttribute('color', new THREE.BufferAttribute(colors, 3))

  const pm = new THREE.PointsMaterial({
    size: 0.11,
    vertexColors: true,
    blending: THREE.AdditiveBlending,
    depthWrite: false,
    transparent: true,
    opacity: 0.55,
    map: (() => {
      const c = document.createElement('canvas')
      c.width = 20
      c.height = 20
      const ctx = c.getContext('2d')
      const g = ctx.createRadialGradient(10, 10, 0, 10, 10, 10)
      g.addColorStop(0, 'rgba(255,255,255,1)')
      g.addColorStop(0.2, 'rgba(255,255,255,0.7)')
      g.addColorStop(0.5, 'rgba(255,220,180,0.3)')
      g.addColorStop(1, 'rgba(255,255,255,0)')
      ctx.fillStyle = g
      ctx.fillRect(0, 0, 20, 20)
      return new THREE.CanvasTexture(c)
    })()
  })
  const pts = new THREE.Points(geo, pm)
  scene.add(pts)

  const m3 = new THREE.Vector3()
  let mn = { x: 0, y: 0 }, msx = 0, msy = 0
  document.addEventListener('mousemove', e => {
    mn.x = (e.clientX / window.innerWidth) * 2 - 1
    mn.y = -(e.clientY / window.innerHeight) * 2 + 1
  })

  function animate() {
    requestAnimationFrame(animate)
    msx += (mn.x - msx) * 0.06
    msy += (mn.y - msy) * 0.06
    m3.set(msx * 16, msy * 11, 0)

    const pa = geo.attributes.position.array
    const ca = geo.attributes.color.array
    for (let i = 0; i < COUNT; i++) {
      const ix = i * 3, iy = i * 3 + 1, iz = i * 3 + 2
      const ox = origs[ix], oy = origs[iy], oz = origs[iz]
      const dx = pa[ix] - m3.x, dy = pa[iy] - m3.y, dz = pa[iz] - m3.z
      const dist = Math.sqrt(dx * dx + dy * dy + dz * dz)
      if (dist < 6) {
        const force = (1 - dist / 6)
        const pf = force * force * 12
        const nx = dx / (dist + 0.001), ny = dy / (dist + 0.001), nz = dz / (dist + 0.001)
        pa[ix] += (ox + nx * pf - pa[ix]) * 0.25
        pa[iy] += (oy + ny * pf - pa[iy]) * 0.25
        pa[iz] += (oz + nz * pf - pa[iz]) * 0.25
        const b = force * 0.5 + 0.5
        ca[ix] = goldR * b + warmR * (1 - b)
        ca[iy] = goldG * b + warmG * (1 - b)
        ca[iz] = goldB * b + warmB * (1 - b)
      } else {
        pa[ix] += (ox - pa[ix]) * 0.05
        pa[iy] += (oy - pa[iy]) * 0.05
        pa[iz] += (oz - pa[iz]) * 0.05
      }
    }
    geo.attributes.position.needsUpdate = true
    geo.attributes.color.needsUpdate = true
    pts.rotation.y += 0.0005
    pts.rotation.x += 0.0002

    models.forEach((m, i) => {
      m.mesh.rotation.x += m.rs.x
      m.mesh.rotation.y += m.rs.y
      m.mesh.rotation.z += m.rs.z
      const t = Date.now() * 0.001
      m.mesh.position.y = m.orig.y + Math.sin(t * 0.8 + i * 0.7) * 1.3 + Math.cos(t * 1.2 + i) * 0.7
      m.mesh.position.x = m.orig.x + Math.cos(t * 0.6 + i * 0.5) * 0.6
      const dx = m.mesh.position.x - m3.x, dy = m.mesh.position.y - m3.y, dz = m.mesh.position.z - m3.z
      const d = Math.sqrt(dx * dx + dy * dy + dz * dz)
      if (d < 8) {
        const f = (1 - d / 8)
        m.mesh.position.x += (dx / (d + 0.001)) * f * 0.07
        m.mesh.position.y += (dy / (d + 0.001)) * f * 0.07
        m.mesh.rotation.x += f * 0.03
        m.mesh.rotation.y += f * 0.03
        if (m.mat.opacity !== undefined) m.mat.opacity = Math.min(0.5, 0.07 + f * 0.16)
      } else {
        m.mesh.position.x += (m.orig.x - m.mesh.position.x) * 0.03
        m.mesh.position.y += (m.orig.y - m.mesh.position.y) * 0.03
        if (m.mat.opacity !== undefined && m.mat.opacity > 0.07) m.mat.opacity *= 0.97
      }
      m.mesh.scale.setScalar(1 + Math.sin(t * 2 + m.pulse) * 0.07)
    })
    renderer.render(scene, camera)
  }
  animate()

  window.addEventListener('resize', () => {
    renderer.setSize(window.innerWidth, window.innerHeight)
    camera.aspect = window.innerWidth / window.innerHeight
    camera.updateProjectionMatrix()
  })
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Noto+Serif+SC:wght@300;400;600;700&family=Playfair+Display:wght@400;600;700;900&display=swap');

.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #faf7f2;
  overflow: hidden;
  position: relative;
  font-family: 'Noto Serif SC', 'SimSun', serif;
  cursor: none;
}

.cursor {
  position: fixed;
  width: 12px;
  height: 12px;
  border: 1.5px solid #b8944f;
  border-radius: 50%;
  pointer-events: none;
  z-index: 10000;
  transform: translate(-50%, -50%);
  mix-blend-mode: difference;
  transition: width 0.3s, height 0.3s;
}

.cursor.hover {
  width: 40px;
  height: 40px;
  border-color: #c06a4a;
  background: rgba(192, 106, 74, 0.08);
}

.cursor-dot {
  position: fixed;
  width: 4px;
  height: 4px;
  background: #b8944f;
  border-radius: 50%;
  pointer-events: none;
  z-index: 10001;
  transform: translate(-50%, -50%);
}

.film-grain {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 9998;
  opacity: 0.016;
  mix-blend-mode: multiply;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)'/%3E%3C/svg%3E");
  animation: grain 0.5s steps(10) infinite;
}

@keyframes grain {
  0% { transform: translate(0, 0); }
  25% { transform: translate(-2px, 1px); }
  50% { transform: translate(1px, -1px); }
  75% { transform: translate(-1px, -2px); }
  100% { transform: translate(2px, 1px); }
}

.bg-dots {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  opacity: 0.025;
  background-image: radial-gradient(circle, #1a1815 1px, transparent 1px);
  background-size: 40px 40px;
  animation: dotsShift 30s linear infinite;
}

@keyframes dotsShift {
  0% { transform: translate(0, 0); }
  100% { transform: translate(40px, 40px); }
}

.bg-cinema {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
}

.bg-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
  animation: orbFloat 14s ease-in-out infinite;
}

.bg-orb:nth-child(1) {
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(184, 148, 79, 0.1), transparent);
  top: -15%;
  left: -10%;
}

.bg-orb:nth-child(2) {
  width: 450px;
  height: 450px;
  background: radial-gradient(circle, rgba(192, 106, 74, 0.08), transparent);
  bottom: -10%;
  right: -8%;
}

.bg-orb:nth-child(3) {
  width: 350px;
  height: 350px;
  background: radial-gradient(circle, rgba(184, 148, 79, 0.06), transparent);
  top: 55%;
  left: 65%;
}

@keyframes orbFloat {
  0%, 100% { transform: translate(0, 0) scale(1); }
  20% { transform: translate(40px, -30px) scale(1.2); }
  40% { transform: translate(-30px, 20px) scale(0.9); }
  60% { transform: translate(20px, 40px) scale(1.15); }
  80% { transform: translate(-40px, -15px) scale(0.95); }
}

.light-beam {
  position: absolute;
  width: 1px;
  height: 130vh;
  background: linear-gradient(transparent, rgba(184, 148, 79, 0.07), transparent);
  animation: beamSweep 20s ease-in-out infinite;
  transform-origin: top center;
}

@keyframes beamSweep {
  0%, 100% { opacity: 0; transform: rotate(-5deg); }
  25% { opacity: 0.45; transform: rotate(3deg); }
  50% { opacity: 0.06; transform: rotate(-2deg); }
  75% { opacity: 0.35; transform: rotate(4deg); }
}

.bg-geo {
  position: absolute;
  border: 1px solid rgba(184, 148, 79, 0.07);
  animation: geoDrift 25s ease-in-out infinite;
}

.bg-geo:nth-child(7) {
  width: 180px;
  height: 180px;
  border-radius: 40%;
  top: 18%;
  left: 8%;
}

.bg-geo:nth-child(8) {
  width: 140px;
  height: 140px;
  border-radius: 30%;
  top: 58%;
  right: 12%;
  border-color: rgba(192, 106, 74, 0.05);
}

.bg-geo:nth-child(9) {
  width: 110px;
  height: 110px;
  border-radius: 50%;
  bottom: 22%;
  left: 28%;
}

@keyframes geoDrift {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  25% { transform: translate(60px, -40px) rotate(90deg); }
  50% { transform: translate(-30px, 50px) rotate(180deg); }
  75% { transform: translate(-50px, -20px) rotate(270deg); }
}

.login-card {
  display: flex;
  width: 860px;
  min-height: 500px;
  background: #fff;
  position: relative;
  z-index: 1;
  box-shadow: 0 4px 80px rgba(0, 0, 0, 0.06);
  animation: cardIn 1s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes cardIn {
  from { opacity: 0; transform: translateY(40px) rotateX(5deg); }
  to { opacity: 1; transform: translateY(0) rotateX(0); }
}

.card-left {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #faf7f2;
  position: relative;
}

.brand-block {
  text-align: center;
}

.brand-mark {
  font-family: 'Playfair Display', serif;
  font-size: 64px;
  font-weight: 900;
  letter-spacing: 8px;
  background: linear-gradient(180deg, #b8944f, #c06a4a);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: 12px;
  animation: logoGlow 4s ease-in-out infinite;
}

@keyframes logoGlow {
  0%, 100% { filter: drop-shadow(0 0 0 transparent); }
  50% { filter: drop-shadow(0 0 12px rgba(184, 148, 79, 0.2)); }
}

.brand-block h1 {
  font-family: 'Playfair Display', serif;
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 4px;
  color: #1a1815;
  margin-bottom: 16px;
}

.brand-line {
  width: 36px;
  height: 1px;
  background: #b8944f;
  margin: 0 auto 20px;
  animation: lineGrow 1.5s ease both;
}

@keyframes lineGrow {
  from { width: 0; opacity: 0; }
  to { width: 36px; opacity: 1; }
}

.brand-tagline {
  font-size: 13px;
  color: #4a4540;
  letter-spacing: 2px;
  margin-bottom: 4px;
}

.brand-sub {
  font-size: 11px;
  color: #8a827c;
  letter-spacing: 1px;
}

.card-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.form-block {
  width: 100%;
  max-width: 320px;
}

.form-eyebrow {
  font-size: 10px;
  letter-spacing: 4px;
  color: #b8944f;
  margin-bottom: 10px;
  animation: charReveal 1s steps(40) both;
}

@keyframes charReveal {
  from { opacity: 0; clip-path: inset(0 100% 0 0); }
  to { opacity: 1; clip-path: inset(0 0 0 0); }
}

.form-block h2 {
  font-size: 26px;
  font-weight: 600;
  color: #1a1815;
  margin-bottom: 4px;
  letter-spacing: 1px;
}

.form-desc {
  font-size: 13px;
  color: #8a827c;
  margin-bottom: 28px;
}

.cinema-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.cinema-form :deep(.el-input__wrapper) {
  border-radius: 0;
  border: none;
  border-bottom: 1px solid #d4cfc7;
  box-shadow: none;
  background: transparent;
  padding: 4px 8px;
  transition: all 0.4s;
}

.cinema-form :deep(.el-input__wrapper:hover) {
  border-bottom-color: #b8944f;
}

.cinema-form :deep(.el-input__wrapper.is-focus) {
  border-bottom-color: #b8944f;
  box-shadow: none;
}

.cinema-form :deep(.el-input__inner) {
  font-size: 14px;
  color: #1a1815;
  font-family: 'Noto Serif SC', serif;
}

.cinema-form :deep(.el-input__inner::placeholder) {
  color: #c4beb6;
}

.cinema-btn {
  width: 100%;
  height: 48px;
  margin-top: 10px;
  background: #1a1815 !important;
  border: none !important;
  font-size: 13px;
  font-weight: 300;
  letter-spacing: 6px;
  color: #faf7f2;
  transition: all 0.5s;
  position: relative;
  overflow: hidden;
}

.cinema-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #b8944f, #c06a4a);
  opacity: 0;
  transition: opacity 0.5s;
}

.cinema-btn:hover::before {
  opacity: 1;
}

.cinema-btn span {
  position: relative;
  z-index: 1;
}

.cinema-btn:hover {
  letter-spacing: 8px;
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.cinema-btn:active {
  transform: scale(0.97);
}

.form-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 12px;
  color: #8a827c;
  letter-spacing: 1px;
}

.form-footer a {
  color: #b8944f;
  text-decoration: none;
  font-weight: 600;
  transition: color 0.3s;
}

.form-footer a:hover {
  color: #c06a4a;
}

@media (max-width: 768px) {
  .login-card {
    flex-direction: column;
    width: 90%;
    min-height: auto;
  }
  .card-left {
    padding: 36px 20px;
  }
  .brand-mark {
    font-size: 48px;
  }
  .card-right {
    padding: 28px 24px;
  }
  .cursor, .cursor-dot {
    display: none;
  }
  .login-page {
    cursor: auto;
  }
}
</style>
