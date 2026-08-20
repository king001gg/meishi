<template>
  <footer class="app-footer">
    <!-- 山峰剪影分隔线 -->
    <div class="footer-mountains">
      <svg viewBox="0 0 1200 60" preserveAspectRatio="none" class="mountains-svg">
        <!-- 远山 (浅色) -->
        <path d="M0,60 L0,30 Q60,15 120,28 Q180,10 260,25 Q340,8 420,22 Q480,12 560,20 Q640,5 720,18 Q800,10 880,22 Q960,6 1040,20 Q1120,14 1200,26 L1200,60 Z"
          fill="var(--gl-primary)" opacity="0.1"/>
        <!-- 近山 (深色) -->
        <path d="M0,60 L0,40 Q80,25 160,38 Q240,20 340,35 Q420,18 500,32 Q580,15 680,28 Q760,22 840,32 Q920,12 1020,28 Q1100,22 1200,35 L1200,60 Z"
          fill="var(--gl-primary)" opacity="0.2"/>
      </svg>
    </div>

    <!-- 主体 -->
    <div class="footer-main">
      <div class="footer-content">
        <div class="footer-brand">
          <div class="footer-logo">
            <svg viewBox="0 0 40 40" width="28" height="28" fill="none">
              <path d="M4 32 L14 10 L20 22 L28 6 L36 32" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
              <path d="M2 34 Q10 32 18 34 Q26 36 38 33" stroke="currentColor" stroke-width="1.2" stroke-linecap="round" fill="none" opacity="0.5"/>
            </svg>
            <span>Delicious</span>
          </div>
          <p>山水之间，寻味桂林</p>
        </div>

        <div class="footer-links">
          <router-link to="/">首页</router-link>
          <router-link to="/search">探索美食</router-link>
          <router-link to="/publish">发布菜谱</router-link>
        </div>
      </div>

      <div class="footer-bottom">
        <p>© {{ year }} Delicious · Made with ❤️ in Guilin</p>
        <p class="footer-verse">桂林山水甲天下，美食文化传四方</p>
      </div>
    </div>
  </footer>
</template>

<script setup>
const year = new Date().getFullYear()
</script>

<style scoped>
.app-footer {
  margin-top: 60px;
}

/* 山峰剪影 */
.footer-mountains {
  line-height: 0;
  margin-bottom: -1px;
}

.mountains-svg {
  width: 100%;
  height: 50px;
}

/* 主体 */
.footer-main {
  background: var(--gl-bg-dark);
  color: rgba(255, 255, 255, 0.85);
  padding: 40px 20px 24px;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.footer-brand {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: bold;
  color: #fff;
}

.footer-brand p {
  font-size: 14px;
  opacity: 0.7;
  font-style: italic;
}

.footer-links {
  display: flex;
  gap: 24px;
}

.footer-links a {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  transition: color 0.3s;
}

.footer-links a:hover {
  color: var(--gl-primary-light);
}

.footer-bottom {
  max-width: 1200px;
  margin: 0 auto;
  padding-top: 16px;
  text-align: center;
  font-size: 13px;
  opacity: 0.6;
}

.footer-verse {
  margin-top: 4px;
  font-family: 'STKaiti', 'KaiTi', serif;
  font-size: 14px;
  letter-spacing: 2px;
}
</style>
