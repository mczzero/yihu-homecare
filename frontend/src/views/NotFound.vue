<template>
  <div class="not-found">
    <div class="container">
      <div class="not-found__art">
        <span class="not-found__code">404</span>
        <div class="not-found__icon"><Compass :size="36" :stroke-width="1.3" /></div>
      </div>
      <span class="eyebrow center">LOST, BUT NOT ALONE</span>
      <h1>这条走廊暂时没有通向页面</h1>
      <p>可能是地址写错了，或者页面已经调整。没关系，回到首页，我们继续为您安排需要的照护。</p>
      <div class="not-found__actions">
        <router-link to="/" class="btn btn-primary btn-lg">回到首页 <ArrowRight :size="17" /></router-link>
        <router-link to="/services" class="btn btn-outline btn-lg">浏览康护服务</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ArrowRight, Compass } from 'lucide-vue-next'
</script>

<style scoped>
.not-found {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 40px 0;
  text-align: center;
  background:
    radial-gradient(circle at 50% 30%, rgba(223, 237, 228, 0.95), transparent 35%),
    var(--cream);
}

.not-found__art {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 250px;
  height: 180px;
  margin-bottom: 18px;
  border-radius: 48% 52% 45% 55% / 55% 45% 55% 45%;
  background: linear-gradient(145deg, #e0eee5, #f2efe4);
}

.not-found__code {
  color: var(--pine);
  font-family: var(--font-display);
  font-size: 92px;
  font-weight: 600;
  letter-spacing: -0.05em;
  line-height: 1;
}

.not-found__icon {
  position: absolute;
  right: 34px;
  bottom: 25px;
  display: inline-grid;
  place-items: center;
  width: 68px;
  height: 68px;
  border: 4px solid var(--cream);
  border-radius: 50%;
  background: var(--coral);
  color: #fffaf1;
  transform: rotate(12deg);
  box-shadow: 0 12px 26px rgba(186, 93, 66, 0.22);
}

.not-found h1 {
  margin: 11px 0 11px;
  font-size: clamp(28px, 4vw, 43px);
}

.not-found p {
  max-width: 510px;
  margin: 0 auto;
  color: var(--muted);
  font-size: 14px;
  line-height: 1.9;
}

.not-found__actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 10px;
  margin-top: 27px;
}

.eyebrow.center {
  justify-content: center;
}
</style>
