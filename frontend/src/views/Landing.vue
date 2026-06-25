<template>
  <div class="landing-page">
    <!-- Three.js 交互背景 -->
    <canvas id="landingThreeBg" style="position:fixed;inset:0;pointer-events:none;z-index:0"></canvas>

    <!-- 倒计时 -->
    <div class="countdown-overlay" id="landingCountdown">
      <div class="countdown-num" id="landingCountNum">3</div>
    </div>

    <!-- 光标 -->
    <div class="cursor" id="landingCursor"></div>
    <div class="cursor-dot" id="landingCursorDot"></div>

    <!-- 胶片颗粒 -->
    <div class="film-grain"></div>
    <div class="film-scratch"></div>
    <div class="light-leak" id="landingLightLeak"></div>
    <div class="cinema-mask" id="landingCinemaMask"></div>

    <!-- 投影机光锥 -->
    <div class="projector-beam"></div>

    <!-- 动态背景 -->
    <div class="bg-cinema">
      <div class="bg-orb"></div>
      <div class="bg-orb"></div>
      <div class="bg-orb"></div>
      <div class="bg-dots"></div>
      <div class="bg-frame"></div>
      <div class="bg-frame"></div>
    </div>

    <!-- 导航 -->
    <nav class="navbar" id="landingNavbar">
      <div class="nav-logo">SmartCity</div>
      <ul class="nav-links">
        <li><a href="#features">核心功能</a></li>
        <li><a href="#stats">数据统计</a></li>
        <li><a href="#showcase">系统展示</a></li>
        <li><a href="#contact">联系我们</a></li>
      </ul>
    </nav>

    <!-- Hero -->
    <section class="hero">
      <div class="hero-inner">
        <div class="clapper">
          <div class="clapper-line"></div>
          SCENE 01 — CITY DELIVERY
          <div class="clapper-line"></div>
        </div>
        <p class="hero-eyebrow">INTELLIGENT CITY DISTRIBUTION</p>
        <h1>Smart<em>City</em></h1>
        <div class="hero-line"></div>
        <p class="hero-desc">基于AI的智能城市配送系统，重新定义最后一公里物流体验。实时追踪、智能调度、无人配送，让城市生活更便捷。</p>
        <div class="hero-actions">
          <a href="/login" class="btn-cinema btn-cinema-primary"><span>立即体验</span></a>
          <a href="#features" class="btn-cinema btn-cinema-ghost">了解更多</a>
        </div>
        <div class="subtitle-bar"><p>SCROLL TO EXPLORE — 向下滚动探索</p></div>
      </div>
      <div class="scroll-hint" @click="scrollToFeatures">
        <span>SCROLL</span>
        <div class="scroll-line"></div>
      </div>
    </section>

    <!-- 特性 -->
    <section id="features">
      <div class="section-number">01</div>
      <div class="container">
        <div class="section-header cinema-reveal up">
          <p class="section-eyebrow">CORE FEATURES</p>
          <h2>核心功能特性</h2>
          <p>融合人工智能与物联网技术，打造高效、安全、便捷的智能配送体验</p>
        </div>
        <div class="features-grid">
          <div class="feature-item cinema-reveal up delay-1" @mousemove="updateFeatureGrad($event, $el)">
            <div class="feature-num">01</div>
            <h3>AI智能调度</h3>
            <p>基于深度学习的路径优化算法，实时分析交通状况，动态调整配送路线，确保最优配送效率。</p>
          </div>
          <div class="feature-item cinema-reveal up delay-2" @mousemove="updateFeatureGrad($event, $el)">
            <div class="feature-num">02</div>
            <h3>实时追踪</h3>
            <p>全方位物流追踪系统，精准定位配送员与包裹位置，配送状态实时推送，提升用户信任感。</p>
          </div>
          <div class="feature-item cinema-reveal up delay-3" @mousemove="updateFeatureGrad($event, $el)">
            <div class="feature-num">03</div>
            <h3>智能柜网络</h3>
            <p>覆盖全城的智能自提柜网络，24小时自助取件，无人值守高效运转，解决最后一百米难题。</p>
          </div>
          <div class="feature-item cinema-reveal up delay-4" @mousemove="updateFeatureGrad($event, $el)">
            <div class="feature-num">04</div>
            <h3>数据分析</h3>
            <p>可视化数据看板，实时监控运营指标，洞察业务趋势，辅助决策优化资源配置。</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 统计 -->
    <section id="stats">
      <div class="section-number">02</div>
      <div class="numbers-row">
        <div class="num-item cinema-reveal scale delay-1">
          <div class="num-value">99.8%</div>
          <div class="num-label">配送准确率</div>
        </div>
        <div class="num-item cinema-reveal scale delay-2">
          <div class="num-value">30min</div>
          <div class="num-label">平均配送时间</div>
        </div>
        <div class="num-item cinema-reveal scale delay-3">
          <div class="num-value">500+</div>
          <div class="num-label">覆盖网点</div>
        </div>
        <div class="num-item cinema-reveal scale delay-4">
          <div class="num-value">7×24</div>
          <div class="num-label">全天候服务</div>
        </div>
      </div>
    </section>

    <!-- 展示 -->
    <section id="showcase">
      <div class="section-number">03</div>
      <div class="container">
        <div class="section-header cinema-reveal up">
          <p class="section-eyebrow">SYSTEM SHOWCASE</p>
          <h2>系统功能展示</h2>
          <p>从下单到签收，全流程智能化的配送体验</p>
        </div>
        <div class="split-row">
          <div class="split-visual cinema-reveal left">
            <div class="inner-glow"></div>
            <div class="corner corner-tl"></div>
            <div class="corner corner-tr"></div>
            <div class="corner corner-bl"></div>
            <div class="corner corner-br"></div>
            <div class="floating-icon">📦</div>
            <div class="floating-icon">🚚</div>
            <div class="floating-icon">📍</div>
            <div class="floating-icon">📱</div>
            <div class="scene-tag">SMART DISPATCH</div>
          </div>
          <div class="split-text cinema-reveal right">
            <h3>智能调度中心</h3>
            <p>系统自动接收订单，实时分析订单分布、交通状况、配送员位置，智能分配最优配送任务。</p>
            <ul class="cinema-list">
              <li>订单自动聚合与拆分</li>
              <li>多配送员协同路径规划</li>
              <li>实时动态任务调整</li>
              <li>配送效率最优化</li>
            </ul>
          </div>
        </div>
        <div class="split-row" style="margin-top:80px">
          <div class="split-text cinema-reveal left">
            <h3>实时数据看板</h3>
            <p>可视化运营大屏，实时展示订单量、配送进度、资源利用率等核心指标。</p>
            <ul class="cinema-list">
              <li>订单趋势实时分析</li>
              <li>配送资源热力图</li>
              <li>异常情况实时预警</li>
              <li>历史数据对比洞察</li>
            </ul>
          </div>
          <div class="split-visual cinema-reveal right">
            <div class="inner-glow"></div>
            <div class="corner corner-tl"></div>
            <div class="corner corner-tr"></div>
            <div class="corner corner-bl"></div>
            <div class="corner corner-br"></div>
            <div class="floating-icon">📊</div>
            <div class="floating-icon">📈</div>
            <div class="floating-icon">🎯</div>
            <div class="floating-icon">⚡</div>
            <div class="scene-tag">DATA INSIGHTS</div>
          </div>
        </div>
      </div>
    </section>

    <!-- CTA -->
    <section class="cta-section" id="contact">
      <h2 class="cinema-reveal up">开启智能配送新体验</h2>
      <p class="cinema-reveal up delay-1">立即注册体验完整功能，感受AI赋能的城市配送系统</p>
      <div class="hero-actions cinema-reveal up delay-2" style="justify-content:center">
        <a href="/login" class="btn-cinema btn-cinema-primary"><span>开始使用</span></a>
      </div>
    </section>

    <!-- Footer -->
    <footer>
      <div class="footer-reel">
        <div class="reel-dot"></div>
        <div class="reel-dot"></div>
        <div class="reel-dot"></div>
      </div>
      <div class="footer-logo">SmartCity</div>
      <div class="footer-text">INTELLIGENT CITY DISTRIBUTION SYSTEM</div>
      <p>© 2024 城市智能配送系统 — 让配送更高效</p>
    </footer>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import '@/assets/landing.css'

const router = useRouter()

let mouseX = 0, mouseY = 0, cursorX = 0, cursorY = 0, dotX = 0, dotY = 0
let animFrameId = null
let threeScene, threeCamera, threeRenderer, threeParticles, threeMouse = { x: 0, y: 0 }

function scrollToFeatures() {
  document.getElementById('features')?.scrollIntoView({ behavior: 'smooth' })
}

function updateFeatureGrad(e, el) {
  const r = el.getBoundingClientRect()
  el.style.setProperty('--mx', ((e.clientX - r.left) / r.width * 100) + '%')
  el.style.setProperty('--my', ((e.clientY - r.top) / r.height * 100) + '%')
}

function initCursor() {
  const cursor = document.getElementById('landingCursor')
  const cursorDot = document.getElementById('landingCursorDot')
  if (!cursor || !cursorDot) return

  document.addEventListener('mousemove', e => {
    mouseX = e.clientX
    mouseY = e.clientY
  })

  function animate() {
    cursorX += (mouseX - cursorX) * 0.15
    cursorY += (mouseY - cursorY) * 0.15
    dotX += (mouseX - dotX) * 0.35
    dotY += (mouseY - dotY) * 0.35
    cursor.style.left = cursorX + 'px'
    cursor.style.top = cursorY + 'px'
    cursorDot.style.left = dotX + 'px'
    cursorDot.style.top = dotY + 'px'
    animFrameId = requestAnimationFrame(animate)
  }
  animate()

  document.addEventListener('mousemove', e => {
    const trail = document.createElement('div')
    trail.className = 'trail'
    trail.style.left = e.clientX + 'px'
    trail.style.top = e.clientY + 'px'
    document.body.appendChild(trail)
    setTimeout(() => trail.remove(), 700)

    for (let i = 0; i < 3; i++) {
      const p = document.createElement('div')
      p.style.cssText = `position:fixed;left:${e.clientX}px;top:${e.clientY}px;width:4px;height:4px;background:var(--gold);border-radius:50%;pointer-events:none;z-index:9999;--bx:${(Math.random()-0.5)*80}px;--by:${(Math.random()-0.5)*80}px;animation:burstOut 0.5s ease-out forwards`
      document.body.appendChild(p)
      setTimeout(() => p.remove(), 500)
    }
  })
}

function initCountdown() {
  const overlay = document.getElementById('landingCountdown')
  const numEl = document.getElementById('landingCountNum')
  if (!overlay || !numEl) return

  let count = 3

  overlay.classList.add('show')

  const timer = setInterval(() => {
    count--
    if (count > 0) {
      numEl.textContent = count
      numEl.style.animation = 'none'
      void numEl.offsetWidth
      numEl.style.animation = 'countPop 0.6s ease-out'
    } else {
      clearInterval(timer)
      numEl.textContent = 'GO'
      setTimeout(() => {
        overlay.style.opacity = '0'
        setTimeout(() => overlay.remove(), 300)
      }, 400)
    }
  }, 800)
}

function initScrollEffects() {
  const reveals = document.querySelectorAll('.cinema-reveal')
  const obs = new IntersectionObserver(entries => {
    entries.forEach(e => { if (e.isIntersecting) e.target.classList.add('visible') })
  }, { threshold: 0.12 })
  reveals.forEach(el => obs.observe(el))

  const navbar = document.getElementById('landingNavbar')
  window.addEventListener('scroll', () => {
    navbar?.classList.toggle('scrolled', window.scrollY > 80)
  })
}

function initThree() {
  const canvas = document.getElementById('landingThreeBg')
  if (!canvas || typeof THREE === 'undefined') return

  threeScene = new THREE.Scene()
  threeCamera = new THREE.PerspectiveCamera(60, window.innerWidth / window.innerHeight, 0.1, 800)
  threeCamera.position.z = 180
  threeRenderer = new THREE.WebGLRenderer({ canvas, alpha: true, antialias: true })
  threeRenderer.setSize(window.innerWidth, window.innerHeight)
  threeRenderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))

  const geo = new THREE.BufferGeometry()
  const cnt = 500
  const pos = new Float32Array(cnt * 3)
  const siz = new Float32Array(cnt)
  for (let i = 0; i < cnt; i++) {
    pos[i * 3] = (Math.random() - 0.5) * 400
    pos[i * 3 + 1] = (Math.random() - 0.5) * 300
    pos[i * 3 + 2] = (Math.random() - 0.5) * 200
    siz[i] = Math.random() * 3 + 1
  }
  geo.setAttribute('position', new THREE.BufferAttribute(pos, 3))
  geo.setAttribute('size', new THREE.BufferAttribute(siz, 1))

  const mat = new THREE.PointsMaterial({
    color: 0xb8944f, size: 1.5, transparent: true, opacity: 0.55,
    blending: THREE.AdditiveBlending, depthWrite: false
  })
  threeParticles = new THREE.Points(geo, mat)
  threeScene.add(threeParticles)

  const lineMat = new THREE.LineBasicMaterial({ color: 0xb8944f, transparent: true, opacity: 0.04 })
  for (let i = 0; i < 40; i++) {
    const pts = [new THREE.Vector3((Math.random()-0.5)*350,(Math.random()-0.5)*250,0), new THREE.Vector3((Math.random()-0.5)*350,(Math.random()-0.5)*250,0)]
    const li = new THREE.Line(new THREE.BufferGeometry().setFromPoints(pts), lineMat)
    threeScene.add(li)
  }

  const glowGeo = new THREE.SphereGeometry(30, 16, 16)
  const glowMat = new THREE.MeshBasicMaterial({ color: 0xb8944f, transparent: true, opacity: 0.02 })
  for (let i = 0; i < 3; i++) {
    const m = new THREE.Mesh(glowGeo, glowMat.clone())
    m.position.set((Math.random()-0.5)*200,(Math.random()-0.5)*150,0)
    threeScene.add(m)
  }

  document.addEventListener('mousemove', e => {
    threeMouse.x = (e.clientX / window.innerWidth) * 2 - 1
    threeMouse.y = -(e.clientY / window.innerHeight) * 2 + 1
  })

  function animateThree() {
    const t = Date.now() * 0.0003
    if (threeParticles) {
      threeParticles.rotation.y = t * 0.15
      threeParticles.rotation.x = threeMouse.y * 0.05
      threeParticles.rotation.z = threeMouse.x * 0.03
      threeScene.children.forEach((c, i) => {
        if (c.type === 'Line') c.rotation.z = t * (0.02 + i * 0.002)
      })
    }
    threeRenderer.render(threeScene, threeCamera)
    requestAnimationFrame(animateThree)
  }
  animateThree()

  window.addEventListener('resize', () => {
    threeCamera.aspect = window.innerWidth / window.innerHeight
    threeCamera.updateProjectionMatrix()
    threeRenderer.setSize(window.innerWidth, window.innerHeight)
  })
}

function createDust() {
  const bgCinema = document.querySelector('.bg-cinema')
  if (!bgCinema) return
  const d = document.createElement('div')
  d.className = 'dust-mote'
  const size = Math.random() * 6 + 2
  d.style.cssText = `left:${Math.random()*100}%;width:${size}px;height:${size}px;animation-duration:${Math.random()*12+10}s;animation-delay:${Math.random()*5}s`
  bgCinema.appendChild(d)
  setTimeout(() => d.remove(), 22000)
}

onMounted(() => {
  initCursor()
  initCountdown()
  initScrollEffects()
  initThree()
  
  setInterval(createDust, 1500)
  for (let i = 0; i < 12; i++) setTimeout(createDust, i * 300)
})

onUnmounted(() => {
  if (animFrameId) cancelAnimationFrame(animFrameId)
  if (threeRenderer) threeRenderer.dispose()
})
</script>

<style scoped>
/* Landing 页面专用样式 */
.landing-page {
  min-height: 100vh;
  background: var(--cream);
  overflow-x: hidden;
}
</style>
