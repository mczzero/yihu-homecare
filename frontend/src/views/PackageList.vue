<template>
  <div class="page package-page">
    <section class="page-hero package-hero">
      <div class="container package-hero__inner">
        <div>
          <div class="breadcrumb">
            <router-link to="/">首页</router-link><span class="sep">/</span><span>康护套餐</span>
          </div>
          <span class="eyebrow">CARE BUNDLES</span>
          <h1>把复杂的照护，<br />打包成一份安心</h1>
          <p>把恢复期、月子期、父母养老与换季焕新中真正需要的服务组合在一起，由专属顾问统一协调，少操心，也更省心。</p>
        </div>
        <div class="package-hero__aside">
          <div class="hero-stat">
            <strong>4</strong>
            <span>大高频照护场景</span>
          </div>
          <div class="hero-stat">
            <strong>1 对 1</strong>
            <span>康护顾问协调跟进</span>
          </div>
          <div class="hero-stat">
            <strong>全程</strong>
            <span>服务记录有迹可循</span>
          </div>
        </div>
      </div>
    </section>

    <div class="container">
      <div class="bundle-benefits">
        <div v-for="item in benefits" :key="item.title" class="bundle-benefit">
          <span><component :is="item.icon" :size="21" :stroke-width="1.6" /></span>
          <div>
            <strong>{{ item.title }}</strong>
            <small>{{ item.desc }}</small>
          </div>
        </div>
      </div>

      <div v-if="loading" class="package-grid">
        <div v-for="n in 4" :key="n" class="skeleton package-skeleton"></div>
      </div>
      <div v-else class="package-grid">
        <PackageCard v-for="pack in packages" :key="pack.id" :pack="pack" />
      </div>

      <div class="package-notes">
        <div class="package-notes__icon"><Sparkles :size="24" :stroke-width="1.6" /></div>
        <div>
          <h3>预约前，请先了解</h3>
          <ul>
            <li>套餐下单后，康护顾问会在服务时间内联系您确认首次上门时间与服务细节。</li>
            <li>套餐内服务需在标注的有效期内预约使用；如遇身体情况变化，可先联系顾问调整安排。</li>
            <li>套餐内项目由平台协调安排，实际服务者根据服务类型与档期匹配，并在订单中展示。</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { BadgeCheck, CalendarRange, ClipboardCheck, Sparkles, UsersRound } from 'lucide-vue-next'
import PackageCard from '@/components/PackageCard.vue'
import { api } from '@/api/http'
import type { CarePackage } from '@/types'

const loading = ref(true)
const packages = ref<CarePackage[]>([])

const benefits = [
  { title: '一份方案，覆盖关键需要', desc: '把高频服务合理组合，不用自己逐项研究和预约。', icon: ClipboardCheck },
  { title: '专属顾问统一协调', desc: '从首次预约到每次上门，由康护顾问协助确认安排。', icon: UsersRound },
  { title: '有效期内灵活预约', desc: '按恢复节奏与家庭时间安排，不必在同一天用完。', icon: CalendarRange },
  { title: '平台审核与记录', desc: '服务者资质经审核，每次服务完成情况可查可评价。', icon: BadgeCheck },
]

onMounted(async () => {
  try {
    packages.value = await api.get<CarePackage[]>('/catalog/packages')
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.package-hero {
  background:
    radial-gradient(circle at 83% 12%, rgba(225, 238, 230, 0.9), transparent 31%),
    radial-gradient(circle at 12% 92%, rgba(240, 222, 204, 0.62), transparent 27%),
    var(--cream);
}

.package-hero__inner {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 32px;
}

.package-hero h1 {
  line-height: 1.3;
}

.package-hero__aside {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
}

.hero-stat {
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 110px;
  padding: 16px 15px;
  border: 1px solid rgba(23, 64, 57, 0.1);
  border-radius: 17px;
  background: rgba(255, 253, 248, 0.66);
}

.hero-stat strong {
  color: var(--pine);
  font-family: var(--font-display);
  font-size: 25px;
  font-weight: 600;
  line-height: 1.3;
}

.hero-stat span {
  color: var(--muted);
  font-size: 11px;
  line-height: 1.5;
}

.bundle-benefits {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 30px;
}

.bundle-benefit {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 16px 14px;
  border: 1px solid var(--line);
  border-radius: 16px;
  background: var(--paper);
}

.bundle-benefit > span {
  display: inline-grid;
  place-items: center;
  width: 38px;
  height: 38px;
  flex-shrink: 0;
  border-radius: 11px;
  background: var(--mint-2);
  color: var(--pine-soft);
}

.bundle-benefit strong {
  display: block;
  color: var(--ink);
  font-size: 12px;
  line-height: 1.5;
}

.bundle-benefit small {
  display: block;
  margin-top: 2px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.65;
}

.package-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 22px;
}

.package-skeleton {
  height: 465px;
  border-radius: 24px;
}

.package-notes {
  display: flex;
  gap: 15px;
  margin-top: 28px;
  padding: 24px 26px;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: #f1f4ed;
}

.package-notes__icon {
  display: inline-grid;
  place-items: center;
  width: 44px;
  height: 44px;
  flex-shrink: 0;
  border-radius: 13px;
  background: var(--paper);
  color: var(--coral-deep);
}

.package-notes h3 {
  margin-bottom: 7px;
  font-size: 18px;
}

.package-notes ul {
  display: flex;
  flex-direction: column;
  gap: 5px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.75;
}

.package-notes li::before {
  content: '· ';
  color: var(--coral);
  font-weight: 700;
}

@media (max-width: 980px) {
  .package-hero__inner {
    flex-direction: column;
    align-items: flex-start;
  }

  .bundle-benefits {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 700px) {
  .package-grid {
    grid-template-columns: 1fr;
  }

  .package-hero__aside {
    width: 100%;
    overflow-x: auto;
    padding-bottom: 2px;
  }

  .hero-stat {
    min-width: 106px;
    flex-shrink: 0;
  }
}

@media (max-width: 520px) {
  .bundle-benefits {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .bundle-benefit {
    padding: 12px 13px;
  }

  .package-notes {
    padding: 18px;
    gap: 11px;
  }
}
</style>
