<template>
  <footer class="site-footer">
    <div class="container footer-top">
      <div class="footer-brand">
        <BrandMark light to="/" />
        <p>把专业照护，请到家。<br />让医疗护理与生活服务，在一个平台被安心安排。</p>
        <div class="footer-phone">
          <PhoneCall :size="18" />
          <div>
            <span>康护咨询热线</span>
            <strong>400-800-2026</strong>
          </div>
        </div>
        <small>服务时间 08:00 - 22:00</small>
      </div>

      <div class="footer-col">
        <h4>康护服务</h4>
        <router-link to="/services?categoryId=1">医疗护理</router-link>
        <router-link to="/services?categoryId=2">康复理疗</router-link>
        <router-link to="/services?categoryId=3">母婴护理</router-link>
        <router-link to="/services?categoryId=4">养老照护</router-link>
        <router-link to="/services?categoryId=5">家政服务</router-link>
      </div>

      <div class="footer-col">
        <h4>安心保障</h4>
        <router-link to="/packages">康护套餐</router-link>
        <router-link to="/caregivers">康护团队</router-link>
        <router-link to="/orders">订单与售后</router-link>
        <router-link to="/account/family">家庭健康档案</router-link>
        <a href="#service-promise">服务流程</a>
      </div>

      <div class="footer-col">
        <h4>关于我们</h4>
        <a href="#top">品牌故事</a>
        <a href="#service-promise">服务承诺</a>
        <a href="#privacy">隐私保护</a>
        <a href="tel:4008002026">联系我们</a>
        <span class="footer-address">武汉市洪山区珞南街道 · 颐护康护服务中心</span>
      </div>
    </div>

    <div class="container footer-note">
      <p>
        <ShieldCheck :size="15" />
        本平台提供居家照护与生活服务，不替代医疗机构的诊断与治疗；如遇急危重症，请立即拨打 120。
      </p>
    </div>

    <div class="container footer-bottom">
      <span>© 2026 颐护到家 YIHU HOME CARE. 保留所有权利。</span>
      <span>鄂ICP备2026000000号-1 · 医疗家政一体化服务平台</span>
    </div>
  </footer>
</template>

<script setup lang="ts">
import { PhoneCall, ShieldCheck } from 'lucide-vue-next'
import BrandMark from '@/components/BrandMark.vue'
</script>

<style scoped>
.site-footer {
  position: relative;
  margin-top: 20px;
  padding: 64px 0 24px;
  background:
    radial-gradient(circle at 12% 10%, rgba(67, 108, 94, 0.38), transparent 32%),
    var(--pine-deep);
  color: rgba(250, 246, 237, 0.76);
  overflow: hidden;
}

.footer-top {
  display: grid;
  grid-template-columns: 1.7fr 1fr 1fr 1.15fr;
  gap: 48px;
  padding-bottom: 44px;
}

.footer-brand p {
  margin: 22px 0;
  font-family: var(--font-display);
  font-size: 17px;
  line-height: 1.85;
  color: rgba(250, 246, 237, 0.86);
}

.footer-phone {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  color: #f6e8d5;
}

.footer-phone span {
  display: block;
  font-size: 11px;
  letter-spacing: 0.08em;
  opacity: 0.62;
  line-height: 1.4;
}

.footer-phone strong {
  font-family: var(--font-display);
  font-size: 23px;
  font-weight: 600;
  letter-spacing: 0.03em;
  line-height: 1.3;
}

.footer-brand > small {
  display: block;
  margin-top: 7px;
  padding-left: 30px;
  color: rgba(250, 246, 237, 0.45);
  font-size: 11px;
}

.footer-col {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
  font-size: 13px;
}

.footer-col h4 {
  margin-bottom: 7px;
  color: #fbf5e9;
  font-family: var(--font-sans);
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.08em;
}

.footer-col a {
  color: rgba(250, 246, 237, 0.65);
  transition: color 0.2s ease, transform 0.2s ease;
}

.footer-col a:hover {
  color: #fffaf1;
  transform: translateX(2px);
}

.footer-address {
  margin-top: 4px;
  color: rgba(250, 246, 237, 0.4);
  font-size: 12px;
  line-height: 1.75;
}

.footer-note {
  padding: 15px 18px;
  border: 1px solid rgba(250, 246, 237, 0.12);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.045);
}

.footer-note p {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  color: rgba(250, 246, 237, 0.6);
  font-size: 12px;
  line-height: 1.7;
}

.footer-note svg {
  flex-shrink: 0;
  margin-top: 2px;
  color: var(--gold);
}

.footer-bottom {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px 24px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid rgba(250, 246, 237, 0.1);
  color: rgba(250, 246, 237, 0.36);
  font-size: 11px;
}

@media (max-width: 980px) {
  .footer-top {
    grid-template-columns: 1.5fr 1fr 1fr;
    gap: 34px;
  }

  .footer-brand {
    grid-column: 1 / -1;
  }
}

@media (max-width: 620px) {
  .site-footer {
    padding-top: 48px;
  }

  .footer-top {
    grid-template-columns: 1fr 1fr;
    gap: 28px;
  }

  .footer-col:last-child {
    grid-column: 1 / -1;
  }
}
</style>
