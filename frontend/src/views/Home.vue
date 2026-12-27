<template>
  <div class="home">
    <!-- Hero -->
    <section class="hero" id="top">
      <div class="container hero__grid">
        <div class="hero__copy">
          <div class="hero__badge">
            <span class="hero__badge-dot"></span>
            医疗级专业 · 家庭式照护
          </div>
          <h1>把专业照护，<br /><em>请到家。</em></h1>
          <p class="hero__lead">
            从术后伤口护理、康复训练，到母婴照护与日常保洁，我们把持证服务者带到您身边，让照护这件事更专业，也更从容。
          </p>

          <form class="hero-search" role="search" @submit.prevent="search">
            <Search :size="19" :stroke-width="1.8" />
            <input v-model.trim="searchText" type="search" placeholder="搜索伤口护理、月嫂、陪诊、深度保洁…" aria-label="搜索康护服务" />
            <button type="submit" class="btn btn-coral">查找服务 <ArrowRight :size="16" /></button>
          </form>
          <div class="hero__quick">
            <span>大家都在找</span>
            <button v-for="word in quickWords" :key="word" type="button" @click="searchQuick(word)">{{ word }}</button>
          </div>

          <div class="hero__proof">
            <div class="hero__faces" aria-hidden="true">
              <span>护</span><span>康</span><span>家</span><span>育</span>
            </div>
            <div class="hero__proof-text">
              <strong>4.9 <small>/ 5.0</small></strong>
              <span>来自真实服务评价 · {{ home?.stats.serviceCount || 14 }} 项专业上门服务</span>
            </div>
          </div>
        </div>

        <div class="hero__visual" aria-hidden="true">
          <div class="hero__backdrop"></div>
          <div class="hero__halo hero__halo--one"></div>
          <div class="hero__halo hero__halo--two"></div>
          <svg class="hero__scene" viewBox="0 0 520 560" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="394" cy="114" r="56" fill="#e5b985" opacity="0.88" />
            <circle cx="394" cy="114" r="78" stroke="#f7eddc" stroke-opacity="0.23" stroke-width="1.5" />
            <ellipse cx="260" cy="492" rx="194" ry="22" fill="#0b2622" opacity="0.48" />

            <!-- chimney -->
            <rect x="332" y="173" width="27" height="74" rx="8" fill="#c58a69" transform="rotate(13 345 210)" />
            <!-- house -->
            <path d="M126 274 260 157l134 117" stroke="#fff8e9" stroke-width="10" stroke-linecap="round" stroke-linejoin="round" />
            <path d="M151 269v173c0 12 9 20 21 20h176c12 0 21-8 21-20V269" fill="#f8f0df" stroke="#fff8e9" stroke-width="8" stroke-linejoin="round" />

            <!-- door -->
            <path d="M222 462V354c0-15 10-25 25-25h26c15 0 25 10 25 25v108Z" fill="#1e554a" />
            <rect x="254" y="362" width="12" height="42" rx="4" fill="#fff8e9" />
            <rect x="239" y="377" width="42" height="12" rx="4" fill="#e38260" />
            <circle cx="279" cy="416" r="3" fill="#d5b072" />

            <!-- windows -->
            <circle cx="188" cy="330" r="21" fill="#d9e8df" stroke="#fff8e9" stroke-width="6" />
            <path d="M188 309v42m-21-21h42" stroke="#fff8e9" stroke-width="4" />
            <circle cx="332" cy="330" r="21" fill="#f1d8c7" stroke="#fff8e9" stroke-width="6" />
            <path d="M332 309v42m-21-21h42" stroke="#fff8e9" stroke-width="4" />

            <!-- heart -->
            <path d="M260 203c-10-10-26-4-26 11 0 17 26 32 26 32s26-15 26-32c0-15-16-21-26-11Z" fill="#e38260" />

            <!-- plant left -->
            <g stroke-linecap="round">
              <path d="M103 463c3-38-3-71-14-103" stroke="#9bbda9" stroke-width="5" />
              <path d="M106 420c-14-7-23-20-27-34 17 1 28 13 31 27Z" fill="#80aa94" />
              <path d="M109 397c14-8 24-18 29-33-18 2-29 13-33 27Z" fill="#6f9c86" />
              <path d="M99 444c-14-8-24-20-27-34 17 3 28 15 30 28Z" fill="#a3c2ae" />
            </g>
            <!-- plant right -->
            <g stroke-linecap="round">
              <path d="M419 463c4-38 14-68 29-94" stroke="#9bbda9" stroke-width="5" />
              <path d="M434 420c12-7 19-18 22-31-15 2-24 12-26 25Z" fill="#80aa94" />
              <path d="M430 399c-14-7-22-17-26-30 16 1 26 11 29 24Z" fill="#6f9c86" />
              <path d="M423 442c13-7 22-17 26-30-16 2-26 12-29 25Z" fill="#a3c2ae" />
            </g>
            <!-- sparkles -->
            <path d="m139 126 5 13 13 5-13 5-5 13-5-13-13-5 13-5Z" fill="#f6e8cf" opacity="0.9" />
            <path d="m74 228 3 8 8 3-8 3-3 8-3-8-8-3 8-3Z" fill="#e5b985" opacity="0.8" />
            <circle cx="438" cy="242" r="4" fill="#f6e8cf" opacity="0.75" />
            <circle cx="116" cy="310" r="3" fill="#e5b985" opacity="0.8" />
            <path d="M50 442c22-15 44-15 66 0" stroke="#f6e8cf" stroke-opacity="0.26" stroke-width="1.4" stroke-linecap="round" />
            <path d="M415 502c26-16 52-16 78 0" stroke="#f6e8cf" stroke-opacity="0.2" stroke-width="1.4" stroke-linecap="round" />
          </svg>

          <div class="hero__float hero__float--top">
            <span class="hero__float-icon"><ShieldCheck :size="20" :stroke-width="1.7" /></span>
            <div>
              <strong>持证服务者</strong>
              <small>资质透明 · 平台审核</small>
            </div>
          </div>
          <div class="hero__float hero__float--bottom">
            <span class="hero__float-icon hero__float-icon--coral"><CalendarCheck :size="20" :stroke-width="1.7" /></span>
            <div>
              <strong>服务全程有记录</strong>
              <small>从预约到回访，每一步可追溯</small>
            </div>
          </div>
          <div class="hero__seal">
            <HeartHandshake :size="19" :stroke-width="1.6" />
            <span>安心<br />到家</span>
          </div>
        </div>
      </div>
    </section>

    <!-- Trust strip -->
    <div class="container trust-wrap">
      <div class="trust-strip">
        <div v-for="item in trustItems" :key="item.title" class="trust-item">
          <span class="trust-item__icon"><component :is="item.icon" :size="20" :stroke-width="1.7" /></span>
          <div>
            <strong>{{ item.title }}</strong>
            <small>{{ item.desc }}</small>
          </div>
        </div>
      </div>
    </div>

    <!-- Categories -->
    <section class="section categories-section">
      <div class="container">
        <SectionHeading
          eyebrow="CARE CATEGORIES"
          title="六种日常需要，一支专业团队"
          description="医疗照护与生活服务不再是两套系统。在颐护到家，从专业护理到家务整理，都能按同一套标准被认真对待。"
        />
        <div v-if="loading" class="category-grid">
          <div v-for="n in 6" :key="n" class="category-card skeleton category-skeleton"></div>
        </div>
        <div v-else class="category-grid">
          <button
            v-for="(category, index) in home?.categories || []"
            :key="category.id"
            type="button"
            class="category-card"
            :class="`category-card--${index % 3}`"
            @click="goCategory(category.id)"
          >
            <span class="category-card__icon"><component :is="categoryIcon(category.icon)" :size="27" :stroke-width="1.5" /></span>
            <span class="category-card__content">
              <strong>{{ category.name }}</strong>
              <small>{{ category.description }}</small>
            </span>
            <span class="category-card__arrow"><ArrowUpRight :size="18" /></span>
          </button>
        </div>
      </div>
    </section>

    <!-- Popular services -->
    <section class="section services-section">
      <div class="container">
        <SectionHeading
          eyebrow="MOST BOOKED"
          title="把医院的照护，延伸到家里"
          description="术后换药不必来回奔波，康复训练可以从床边开始。严选高频居家康护服务，价格透明，预约灵活。"
          action-text="查看全部服务"
          action-to="/services"
        />
        <div v-if="loading" class="service-grid">
          <div v-for="n in 6" :key="n" class="service-skeleton skeleton"></div>
        </div>
        <div v-else-if="(home?.featuredServices.length || 0) > 0" class="service-grid">
          <ServiceCard v-for="service in home?.featuredServices" :key="service.id" :service="service" />
        </div>
        <EmptyState v-else title="服务列表正在整理中" description="请稍后刷新，或联系康护顾问了解可预约服务。" action-text="重新加载" action-to="/services" />
      </div>
    </section>

    <!-- Packages -->
    <section class="section package-section">
      <div class="container">
        <SectionHeading
          eyebrow="CARE BUNDLES"
          title="把复杂的照护，打包成一份安心"
          description="围绕术后恢复、月子期、父母养老与换季焕新，把真正需要的服务组合在一起，少操心，也更省心。"
          action-text="查看全部套餐"
          action-to="/packages"
          light
        />
        <div v-if="loading" class="package-grid">
          <div v-for="n in 3" :key="n" class="package-skeleton skeleton"></div>
        </div>
        <div v-else class="package-grid">
          <PackageCard v-for="pack in (home?.packages || []).slice(0, 3)" :key="pack.id" :pack="pack" />
        </div>
        <div class="package-footnote">
          <Sparkles :size="16" />
          <span>套餐内项目由专属康护顾问统一预约、协调上门时间；未使用的项目可在有效期内申请延期或按规则退款。</span>
        </div>
      </div>
    </section>

    <!-- Store -->
    <section class="section store-section">
      <div class="container">
        <SectionHeading
          eyebrow="HOME HEALTH STORE"
          title="居家康护好物，少一点临时慌张"
          description="从康复辅具、监测设备到护理耗材，精选真正会在家里派上用场的物件，把日常照护准备得更从容。"
          action-text="逛逛健康商城"
          action-to="/store"
        />
        <div v-if="loading" class="product-grid">
          <div v-for="n in 4" :key="n" class="product-skeleton skeleton"></div>
        </div>
        <div v-else class="product-grid">
          <ProductCard v-for="product in home?.featuredProducts" :key="product.id" :product="product" />
        </div>
      </div>
    </section>

    <!-- Caregivers -->
    <section class="section team-section">
      <div class="container">
        <SectionHeading
          eyebrow="PEOPLE BEHIND THE CARE"
          title="专业，是一群人的认真"
          description="他们不只是上门完成一项服务，更愿意耐心听您说完，把每一步照护讲清楚，让家人也能安心参与。"
          action-text="认识全部康护团队"
          action-to="/caregivers"
        />
        <div class="team-grid">
          <article v-for="(member, index) in caregivers.slice(0, 4)" :key="member.id" class="team-card">
            <div class="team-card__top">
              <div class="team-card__avatar" :style="{ background: member.avatarColor }">
                {{ member.name.slice(0, 1) }}
                <span class="team-card__verified"><BadgeCheck :size="17" /></span>
              </div>
              <div class="team-card__name">
                <h3>{{ member.name }}</h3>
                <p>{{ member.title }}</p>
              </div>
              <span class="team-card__years">{{ member.years }} 年</span>
            </div>
            <div class="team-card__specialties">
              <span v-for="text in splitText(member.specialties).slice(0, 3)" :key="text">{{ text }}</span>
            </div>
            <p class="team-card__intro line-clamp-3">{{ member.intro }}</p>
            <div class="team-card__foot">
              <span><Star :size="13" fill="currentColor" /> {{ Number(member.rating).toFixed(1) }}</span>
              <span>已服务 {{ member.ordersCount.toLocaleString('zh-CN') }} 人次</span>
            </div>
            <span class="team-card__index">0{{ index + 1 }}</span>
          </article>
        </div>
      </div>
    </section>

    <!-- Promise & process -->
    <section class="section promise-section" id="service-promise">
      <div class="container">
        <div class="promise-layout">
          <div class="promise-copy">
            <span class="eyebrow">HOW IT WORKS</span>
            <h2>每一次上门，<br />都有章法。</h2>
            <p>
              从您提交预约开始，康护顾问会先了解实际需要，再由平台匹配具备相应资质的服务者。服务过程留痕，完成后有回访，让安心不只停留在一次上门。
            </p>
            <div class="promise-badges">
              <span><ShieldCheck :size="16" /> 服务者资质审核</span>
              <span><ClipboardCheck :size="16" /> 服务记录留存</span>
              <span><Headphones :size="16" /> 专属售后跟进</span>
            </div>
            <router-link to="/services" class="btn btn-primary">开始预约服务 <ArrowRight :size="16" /></router-link>
          </div>

          <ol class="step-list">
            <li v-for="(step, index) in steps" :key="step.title" class="step-item">
              <span class="step-item__num">0{{ index + 1 }}</span>
              <div class="step-item__body">
                <h3>{{ step.title }}</h3>
                <p>{{ step.desc }}</p>
              </div>
              <div class="step-item__icon"><component :is="step.icon" :size="21" :stroke-width="1.6" /></div>
            </li>
          </ol>
        </div>
      </div>
    </section>

    <!-- Reviews -->
    <section v-if="featuredReviews.length > 0" class="section review-section">
      <div class="container">
        <SectionHeading
          eyebrow="REAL STORIES"
          title="被真实托付的日常"
          description="这些评价来自已经完成服务的家庭。每一条真实反馈，都会成为我们把照护做得更好的依据。"
        />
        <div class="review-grid">
          <article v-for="(review, index) in featuredReviews" :key="review.id" class="review-card">
            <div class="review-card__quote">“</div>
            <div class="review-card__stars">
              <Star v-for="n in 5" :key="n" :size="14" :fill="n <= review.rating ? 'currentColor' : 'none'" />
            </div>
            <p>{{ review.content }}</p>
            <div class="review-card__service">{{ review.itemName }}</div>
            <div class="review-card__author">
              <span class="review-card__avatar" :class="`avatar-${index % 3}`">{{ review.userName.slice(0, 1) }}</span>
              <div>
                <strong>{{ review.userName }}</strong>
                <small>已完成的真实订单用户</small>
              </div>
            </div>
          </article>
        </div>
      </div>
    </section>

    <!-- CTA -->
    <section class="cta-section">
      <div class="container">
        <div class="cta-band">
          <div class="cta-band__pattern" aria-hidden="true"></div>
          <div class="cta-band__copy">
            <span class="eyebrow light">HERE TO HELP</span>
            <h2>不确定需要哪项服务？<br />先和康护顾问聊一聊。</h2>
            <p>告诉我们家人的年龄、身体情况和您最在意的事，我们会一起梳理出合适的照护安排。</p>
          </div>
          <div class="cta-band__actions">
            <a href="tel:4008002026" class="btn btn-coral btn-lg"><PhoneCall :size="17" /> 400-800-2026</a>
            <router-link to="/services" class="btn btn-light btn-lg">自己看看服务 <ArrowRight :size="16" /></router-link>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  Activity,
  ArrowRight,
  ArrowUpRight,
  Baby,
  BadgeCheck,
  CalendarCheck,
  ClipboardCheck,
  ClipboardList,
  HeartHandshake,
  Headphones,
  House,
  Search,
  ShieldCheck,
  Sparkles,
  Star,
  Stethoscope,
  WashingMachine,
} from 'lucide-vue-next'
import SectionHeading from '@/components/SectionHeading.vue'
import ServiceCard from '@/components/ServiceCard.vue'
import ProductCard from '@/components/ProductCard.vue'
import PackageCard from '@/components/PackageCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { Caregiver, HomeData, Review } from '@/types'
import { splitText } from '@/utils/format'

const router = useRouter()
const loading = ref(true)
const home = ref<HomeData | null>(null)
const caregivers = ref<Caregiver[]>([])
const featuredReviews = ref<Review[]>([])
const searchText = ref('')
const quickWords = ['伤口换药', '就医陪诊', '居家保洁', '月嫂']

const categoryIcons: Record<string, typeof Stethoscope> = {
  Stethoscope,
  Activity,
  Baby,
  HeartHandshake,
  Sparkles,
  WashingMachine,
}

const trustItems = [
  { title: '持证服务者', desc: '资质审核与平台备案', icon: BadgeCheck },
  { title: '医疗级流程', desc: '评估、服务、记录、回访', icon: ShieldCheck },
  { title: '价格透明', desc: '下单前看清每一项费用', icon: ClipboardCheck },
  { title: '售后有回应', desc: '专属顾问跟进退款与反馈', icon: Headphones },
]

const steps = [
  { title: '在线预约', desc: '选好服务与上门时间，补充家人的健康信息与照护备注。', icon: ClipboardList },
  { title: '匹配与派单', desc: '平台根据服务类型与需求匹配合适的服务者，由康护顾问确认安排。', icon: HeartHandshake },
  { title: '专业上门', desc: '服务者按约定时间到达，规范完成服务并记录健康观察与照护建议。', icon: House },
  { title: '完成与回访', desc: '确认服务完成，可查看服务记录并评价；如有问题，平台持续跟进。', icon: Sparkles },
]

function categoryIcon(name?: string) {
  return (name && categoryIcons[name]) || HeartHandshake
}

function goCategory(id: number) {
  router.push({ path: '/services', query: { categoryId: String(id) } })
}

function search() {
  router.push({ path: '/services', query: searchText.value ? { keyword: searchText.value } : {} })
}

function searchQuick(word: string) {
  searchText.value = word
  search()
}

async function load() {
  loading.value = true
  try {
    const [homeData, team, reviews] = await Promise.all([
      api.get<HomeData>('/catalog/home'),
      api.get<Caregiver[]>('/care/caregivers', { limit: 6 }),
      api.get<Review[]>('/trade/reviews/featured', { limit: 3 }),
    ])
    home.value = homeData
    caregivers.value = team
    featuredReviews.value = reviews
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.home {
  overflow: hidden;
}

/* ---------- Hero ---------- */
.hero {
  position: relative;
  padding: 42px 0 62px;
  background:
    radial-gradient(circle at 76% 22%, rgba(219, 234, 224, 0.95), transparent 34%),
    radial-gradient(circle at 4% 92%, rgba(242, 222, 206, 0.58), transparent 28%),
    var(--cream);
}

.hero::before {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  background-image: radial-gradient(rgba(23, 64, 57, 0.11) 0.6px, transparent 0.6px);
  background-size: 18px 18px;
  mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 0.45), transparent 60%);
}

.hero__grid {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1.04fr) minmax(380px, 0.96fr);
  align-items: center;
  gap: 42px;
}

.hero__copy {
  padding: 34px 0 18px;
  animation: rise 0.7s cubic-bezier(0.2, 0.7, 0.2, 1) both;
}

.hero__badge {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  padding: 6px 13px 6px 10px;
  border: 1px solid rgba(23, 64, 57, 0.13);
  border-radius: 999px;
  background: rgba(255, 253, 248, 0.62);
  color: var(--pine-soft);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.hero__badge-dot {
  position: relative;
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--coral);
}

.hero__badge-dot::after {
  content: '';
  position: absolute;
  inset: -4px;
  border: 1px solid var(--coral);
  border-radius: 50%;
  opacity: 0.35;
}

.hero h1 {
  margin: 22px 0 22px;
  color: var(--ink);
  font-size: clamp(46px, 5.8vw, 76px);
  font-weight: 600;
  line-height: 1.17;
  letter-spacing: 0.015em;
}

.hero h1 em {
  position: relative;
  display: inline-block;
  color: var(--coral-deep);
  font-style: normal;
}

.hero h1 em::after {
  content: '';
  position: absolute;
  left: 6%;
  right: -4%;
  bottom: -5px;
  height: 9px;
  border-radius: 50%;
  border-top: 2px solid var(--coral);
  opacity: 0.55;
  transform: rotate(-1.5deg);
}

.hero__lead {
  max-width: 500px;
  color: var(--ink-2);
  font-size: 16px;
  line-height: 1.95;
}

.hero-search {
  display: flex;
  align-items: center;
  gap: 10px;
  max-width: 540px;
  margin: 30px 0 14px;
  padding: 7px 7px 7px 17px;
  border: 1px solid rgba(23, 64, 57, 0.11);
  border-radius: 16px;
  background: #fffdf8;
  box-shadow: 0 14px 36px rgba(23, 64, 57, 0.1);
  color: var(--muted);
}

.hero-search input {
  flex: 1;
  min-width: 0;
  height: 42px;
  border: none;
  outline: none;
  background: transparent;
  color: var(--ink);
  font-size: 14px;
}

.hero-search input::placeholder {
  color: var(--faint);
}

.hero-search .btn {
  min-height: 42px;
  padding: 0 18px;
}

.hero__quick {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  color: var(--muted);
  font-size: 12px;
}

.hero__quick button {
  padding: 2px 9px;
  border: none;
  border-radius: 7px;
  background: rgba(23, 64, 57, 0.055);
  color: var(--pine-soft);
  font-size: 12px;
  line-height: 1.8;
  transition: background 0.2s ease;
}

.hero__quick button:hover {
  background: var(--mint);
}

.hero__proof {
  display: flex;
  align-items: center;
  gap: 13px;
  margin-top: 34px;
}

.hero__faces {
  display: flex;
}

.hero__faces span {
  display: inline-grid;
  place-items: center;
  width: 34px;
  height: 34px;
  margin-left: -8px;
  border: 2px solid var(--cream);
  border-radius: 50%;
  background: var(--pine);
  color: #fffaf1;
  font-family: var(--font-display);
  font-size: 12px;
}

.hero__faces span:first-child {
  margin-left: 0;
}

.hero__faces span:nth-child(2) { background: #b9775d; }
.hero__faces span:nth-child(3) { background: #4f7d70; }
.hero__faces span:nth-child(4) { background: #c5a46e; color: #3e3527; }

.hero__proof-text {
  display: flex;
  flex-direction: column;
  line-height: 1.45;
}

.hero__proof-text strong {
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 19px;
  font-weight: 600;
}

.hero__proof-text strong small {
  color: var(--muted);
  font-family: var(--font-sans);
  font-size: 11px;
  font-weight: 400;
}

.hero__proof-text span {
  color: var(--muted);
  font-size: 11px;
}

.hero__visual {
  position: relative;
  width: 100%;
  max-width: 530px;
  aspect-ratio: 1 / 1.04;
  justify-self: end;
  animation: rise 0.8s 0.08s cubic-bezier(0.2, 0.7, 0.2, 1) both;
}

.hero__backdrop {
  position: absolute;
  inset: 3% 2% 3% 10%;
  border-radius: 260px 260px 40px 40px;
  background:
    radial-gradient(circle at 22% 20%, rgba(82, 131, 115, 0.45), transparent 32%),
    linear-gradient(155deg, #225c51 0%, #17433b 46%, #0f2f2a 100%);
  box-shadow: 0 32px 64px rgba(15, 47, 42, 0.23);
}

.hero__backdrop::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  border: 1px solid rgba(255, 250, 241, 0.13);
  mask-image: linear-gradient(to bottom, #000, transparent 80%);
  background-image: radial-gradient(rgba(255, 250, 241, 0.15) 0.65px, transparent 0.65px);
  background-size: 12px 12px;
  opacity: 0.45;
}

.hero__scene {
  position: absolute;
  inset: 3% 1% 3% 4%;
  width: 95%;
  height: 94%;
  z-index: 2;
  filter: drop-shadow(0 16px 22px rgba(6, 25, 20, 0.17));
}

.hero__halo {
  position: absolute;
  border: 1px solid rgba(23, 64, 57, 0.18);
  border-radius: 50%;
  z-index: 0;
}

.hero__halo--one {
  width: 170px;
  height: 170px;
  left: -10px;
  top: 10%;
}

.hero__halo--two {
  width: 90px;
  height: 90px;
  right: -6px;
  bottom: 12%;
  border-color: rgba(217, 120, 88, 0.32);
}

.hero__float {
  position: absolute;
  z-index: 3;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 15px 12px 12px;
  border: 1px solid rgba(255, 253, 248, 0.75);
  border-radius: 16px;
  background: rgba(255, 253, 248, 0.94);
  box-shadow: 0 14px 34px rgba(12, 38, 31, 0.18);
  backdrop-filter: blur(8px);
}

.hero__float strong {
  display: block;
  color: var(--ink);
  font-size: 12px;
  line-height: 1.5;
  white-space: nowrap;
}

.hero__float small {
  display: block;
  color: var(--muted);
  font-size: 10px;
  line-height: 1.5;
  white-space: nowrap;
}

.hero__float-icon {
  display: inline-grid;
  place-items: center;
  width: 36px;
  height: 36px;
  border-radius: 11px;
  background: var(--mint);
  color: var(--pine);
}

.hero__float-icon--coral {
  background: var(--coral-soft);
  color: var(--coral-deep);
}

.hero__float--top {
  top: 18%;
  right: -2%;
  animation: floaty 5.5s ease-in-out infinite;
}

.hero__float--bottom {
  bottom: 11%;
  left: -2%;
  animation: floaty 6s 0.8s ease-in-out infinite;
}

.hero__seal {
  position: absolute;
  z-index: 3;
  left: 9%;
  top: 11%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: var(--coral);
  color: #fff9ef;
  font-family: var(--font-display);
  font-size: 11px;
  line-height: 1.35;
  text-align: center;
  transform: rotate(-8deg);
  box-shadow: 0 8px 20px rgba(166, 78, 52, 0.28);
}

@keyframes floaty {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-9px); }
}

/* ---------- Trust strip ---------- */
.trust-wrap {
  position: relative;
  z-index: 5;
  margin-top: -28px;
}

.trust-strip {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 0;
  padding: 19px 16px;
  border: 1px solid rgba(221, 227, 217, 0.9);
  border-radius: 20px;
  background: rgba(255, 253, 248, 0.96);
  box-shadow: var(--shadow-md);
}

.trust-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 11px;
  padding: 4px 16px;
  border-right: 1px solid var(--line);
}

.trust-item:last-child {
  border-right: none;
}

.trust-item__icon {
  display: inline-grid;
  place-items: center;
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  border-radius: 12px;
  background: var(--mint-2);
  color: var(--pine-soft);
}

.trust-item strong {
  display: block;
  color: var(--ink);
  font-size: 13px;
  font-weight: 600;
  line-height: 1.5;
  white-space: nowrap;
}

.trust-item small {
  display: block;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.5;
  white-space: nowrap;
}

/* ---------- Categories ---------- */
.categories-section {
  padding-top: 68px;
  padding-bottom: 30px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}

.category-card {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 14px;
  width: 100%;
  padding: 21px 19px;
  border: 1px solid var(--line);
  border-radius: 18px;
  background: var(--paper);
  color: var(--ink);
  text-align: left;
  transition: transform 0.25s ease, border-color 0.25s ease, box-shadow 0.25s ease;
}

.category-card:hover {
  transform: translateY(-4px);
  border-color: rgba(23, 64, 57, 0.18);
  box-shadow: var(--shadow-sm);
}

.category-card__icon {
  display: inline-grid;
  place-items: center;
  width: 52px;
  height: 52px;
  flex-shrink: 0;
  border-radius: 15px;
  background: var(--mint);
  color: var(--pine);
  transition: transform 0.25s ease;
}

.category-card:hover .category-card__icon {
  transform: rotate(-5deg) scale(1.04);
}

.category-card--1 .category-card__icon {
  background: var(--gold-soft);
  color: #826234;
}

.category-card--2 .category-card__icon {
  background: var(--coral-soft);
  color: var(--coral-deep);
}

.category-card__content {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
  padding-right: 18px;
}

.category-card__content strong {
  font-family: var(--font-display);
  font-size: 19px;
  font-weight: 600;
  line-height: 1.4;
}

.category-card__content small {
  color: var(--muted);
  font-size: 12px;
  line-height: 1.65;
}

.category-card__arrow {
  position: absolute;
  right: 15px;
  top: 18px;
  color: var(--faint);
  transition: color 0.2s ease, transform 0.2s ease;
}

.category-card:hover .category-card__arrow {
  color: var(--coral-deep);
  transform: translate(2px, -2px);
}

.category-skeleton {
  height: 111px;
  border: none;
}

/* ---------- Sections ---------- */
.services-section {
  padding-top: 40px;
}

.service-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.service-skeleton {
  height: 390px;
  border-radius: 22px;
}

.package-section {
  position: relative;
  overflow: hidden;
  background:
    radial-gradient(circle at 90% 15%, rgba(86, 137, 119, 0.35), transparent 28%),
    radial-gradient(circle at 0% 95%, rgba(217, 120, 88, 0.16), transparent 30%),
    var(--pine-deep);
  color: #fffaf1;
}

.package-section::before {
  content: '';
  position: absolute;
  width: 420px;
  height: 420px;
  right: -140px;
  top: -150px;
  border: 1px solid rgba(250, 246, 237, 0.08);
  border-radius: 50%;
  box-shadow: 0 0 0 46px rgba(250, 246, 237, 0.025), 0 0 0 92px rgba(250, 246, 237, 0.02);
}

.package-section .container {
  position: relative;
  z-index: 1;
}

.package-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.package-skeleton {
  height: 460px;
  border-radius: 24px;
  background: rgba(250, 246, 237, 0.15);
}

.package-footnote {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin-top: 24px;
  color: rgba(250, 246, 237, 0.54);
  font-size: 12px;
  line-height: 1.7;
}

.package-footnote svg {
  flex-shrink: 0;
  margin-top: 2px;
  color: var(--gold);
}

.store-section {
  padding-bottom: 56px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.product-skeleton {
  height: 342px;
  border-radius: 20px;
}

/* ---------- Team ---------- */
.team-section {
  padding-top: 16px;
  padding-bottom: 48px;
}

.team-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.team-card {
  position: relative;
  overflow: hidden;
  padding: 20px 18px 17px;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: var(--paper);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.team-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-sm);
}

.team-card__top {
  display: flex;
  align-items: center;
  gap: 11px;
}

.team-card__avatar {
  position: relative;
  display: inline-grid;
  place-items: center;
  width: 56px;
  height: 56px;
  flex-shrink: 0;
  border-radius: 50%;
  color: var(--pine-deep);
  font-family: var(--font-display);
  font-size: 23px;
  font-weight: 600;
}

.team-card__verified {
  position: absolute;
  right: -3px;
  bottom: -2px;
  display: inline-grid;
  place-items: center;
  width: 22px;
  height: 22px;
  border: 2px solid var(--paper);
  border-radius: 50%;
  background: var(--pine);
  color: #fffaf1;
}

.team-card__name {
  min-width: 0;
}

.team-card__name h3 {
  font-size: 19px;
  line-height: 1.4;
}

.team-card__name p {
  overflow: hidden;
  margin-top: 2px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.5;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.team-card__years {
  margin-left: auto;
  align-self: flex-start;
  padding: 3px 7px;
  border-radius: 6px;
  background: var(--gold-soft);
  color: #896731;
  font-size: 10px;
  font-weight: 600;
  white-space: nowrap;
}

.team-card__specialties {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin: 16px 0 12px;
}

.team-card__specialties span {
  padding: 3px 8px;
  border-radius: 6px;
  background: var(--mint-2);
  color: var(--pine-soft);
  font-size: 11px;
  line-height: 1.6;
}

.team-card__intro {
  min-height: 64px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.8;
}

.team-card__foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--line);
  color: var(--muted);
  font-size: 11px;
}

.team-card__foot span:first-child {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #a17738;
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
}

.team-card__index {
  position: absolute;
  right: 13px;
  top: 2px;
  color: rgba(23, 64, 57, 0.055);
  font-family: var(--font-display);
  font-size: 56px;
  font-weight: 600;
  line-height: 1;
  pointer-events: none;
}

/* ---------- Promise ---------- */
.promise-section {
  background:
    radial-gradient(circle at 86% 20%, rgba(226, 238, 230, 0.9), transparent 28%),
    #f3f2e9;
  border-top: 1px solid var(--line);
  border-bottom: 1px solid var(--line);
}

.promise-layout {
  display: grid;
  grid-template-columns: 0.9fr 1.1fr;
  align-items: center;
  gap: 60px;
}

.promise-copy h2 {
  margin: 12px 0 18px;
  font-size: clamp(31px, 3.7vw, 44px);
  line-height: 1.32;
}

.promise-copy > p {
  max-width: 450px;
  color: var(--muted);
  font-size: 14px;
  line-height: 1.95;
}

.promise-badges {
  display: flex;
  flex-wrap: wrap;
  gap: 9px 16px;
  margin: 22px 0 26px;
}

.promise-badges span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--ink-2);
  font-size: 12px;
}

.promise-badges svg {
  color: var(--pine-soft);
}

.step-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.step-item {
  display: flex;
  align-items: center;
  gap: 17px;
  padding: 17px 18px;
  border: 1px solid rgba(221, 226, 216, 0.9);
  border-radius: 17px;
  background: rgba(255, 253, 248, 0.86);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.step-item:hover {
  transform: translateX(4px);
  box-shadow: var(--shadow-sm);
}

.step-item__num {
  color: var(--coral);
  font-family: var(--font-display);
  font-size: 27px;
  font-weight: 600;
  line-height: 1;
  letter-spacing: -0.03em;
}

.step-item__body {
  flex: 1;
  min-width: 0;
}

.step-item__body h3 {
  font-size: 17px;
  line-height: 1.4;
}

.step-item__body p {
  margin-top: 3px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.65;
}

.step-item__icon {
  display: inline-grid;
  place-items: center;
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  border-radius: 12px;
  background: var(--mint-2);
  color: var(--pine-soft);
}

/* ---------- Reviews ---------- */
.review-section {
  padding-bottom: 36px;
}

.review-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}

.review-card {
  position: relative;
  display: flex;
  flex-direction: column;
  padding: 24px 23px 20px;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: var(--paper);
}

.review-card__quote {
  position: absolute;
  right: 18px;
  top: 2px;
  color: rgba(23, 64, 57, 0.085);
  font-family: Georgia, serif;
  font-size: 96px;
  line-height: 1;
}

.review-card__stars {
  display: flex;
  gap: 3px;
  margin-bottom: 13px;
  color: #c69a56;
}

.review-card > p {
  position: relative;
  z-index: 1;
  flex: 1;
  color: var(--ink-2);
  font-family: var(--font-display);
  font-size: 15px;
  line-height: 1.9;
}

.review-card__service {
  margin: 17px 0 15px;
  color: var(--muted);
  font-size: 11px;
}

.review-card__service::before {
  content: '— ';
  color: var(--coral);
}

.review-card__author {
  display: flex;
  align-items: center;
  gap: 9px;
  padding-top: 14px;
  border-top: 1px solid var(--line);
}

.review-card__avatar {
  display: inline-grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: var(--mint);
  color: var(--pine);
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
}

.review-card__avatar.avatar-1 { background: var(--coral-soft); color: var(--coral-deep); }
.review-card__avatar.avatar-2 { background: var(--gold-soft); color: #826234; }

.review-card__author strong {
  display: block;
  color: var(--ink);
  font-size: 12px;
  line-height: 1.4;
}

.review-card__author small {
  display: block;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.4;
}

/* ---------- CTA ---------- */
.cta-section {
  padding: 26px 0 76px;
}

.cta-band {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 36px;
  overflow: hidden;
  padding: 42px 48px;
  border-radius: 28px;
  background:
    radial-gradient(circle at 90% 0%, rgba(100, 151, 132, 0.45), transparent 30%),
    var(--pine);
  box-shadow: 0 24px 54px rgba(15, 47, 42, 0.2);
  color: #fffaf1;
}

.cta-band__pattern {
  position: absolute;
  right: -80px;
  top: -100px;
  width: 330px;
  height: 330px;
  border: 1px solid rgba(255, 250, 241, 0.13);
  border-radius: 50%;
  box-shadow: 0 0 0 36px rgba(255, 250, 241, 0.03), 0 0 0 72px rgba(255, 250, 241, 0.025);
  pointer-events: none;
}

.cta-band__copy {
  position: relative;
  z-index: 1;
  max-width: 610px;
}

.cta-band__copy h2 {
  margin: 10px 0 10px;
  color: #fffaf1;
  font-size: clamp(27px, 3.3vw, 38px);
  line-height: 1.4;
}

.cta-band__copy p {
  color: rgba(255, 250, 241, 0.65);
  font-size: 13px;
  line-height: 1.8;
}

.cta-band__actions {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
  flex-shrink: 0;
}

.cta-band__actions .btn {
  min-width: 190px;
}

/* ---------- Responsive ---------- */
@media (max-width: 1080px) {
  .hero__grid {
    grid-template-columns: minmax(0, 1fr) minmax(330px, 0.82fr);
    gap: 20px;
  }

  .hero h1 {
    font-size: clamp(42px, 5.4vw, 62px);
  }

  .hero__float--top { right: -2%; }
  .hero__float--bottom { left: -2%; }

  .team-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 900px) {
  .hero {
    padding-top: 24px;
  }

  .hero__grid {
    grid-template-columns: 1fr;
  }

  .hero__copy {
    padding-top: 16px;
  }

  .hero__visual {
    justify-self: center;
    max-width: 450px;
    margin-top: 8px;
  }

  .trust-strip {
    grid-template-columns: repeat(2, 1fr);
    padding: 10px;
  }

  .trust-item {
    justify-content: flex-start;
    padding: 10px 12px;
    border-right: none;
  }

  .trust-item:nth-child(odd) {
    border-right: 1px solid var(--line);
  }

  .trust-item:nth-child(-n + 2) {
    border-bottom: 1px solid var(--line);
  }

  .category-grid,
  .service-grid,
  .package-grid,
  .review-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .promise-layout {
    grid-template-columns: 1fr;
    gap: 30px;
  }

  .promise-copy > p {
    max-width: none;
  }

  .cta-band {
    flex-direction: column;
    align-items: flex-start;
    padding: 32px 28px;
  }

  .cta-band__actions {
    flex-direction: row;
    flex-wrap: wrap;
    width: 100%;
  }

  .cta-band__actions .btn {
    flex: 1;
    min-width: 170px;
  }
}

@media (max-width: 640px) {
  .hero h1 {
    margin: 18px 0 16px;
    font-size: 43px;
  }

  .hero__lead {
    font-size: 14px;
    line-height: 1.85;
  }

  .hero-search {
    flex-wrap: wrap;
    padding: 10px 12px;
    gap: 4px 9px;
  }

  .hero-search input {
    width: calc(100% - 34px);
    flex: none;
    height: 36px;
  }

  .hero-search .btn {
    width: 100%;
  }

  .hero__proof {
    margin-top: 24px;
  }

  .hero__visual {
    max-width: 340px;
    margin-top: 0;
  }

  .hero__float {
    padding: 9px 10px 9px 8px;
    border-radius: 13px;
    gap: 7px;
  }

  .hero__float strong { font-size: 10px; }
  .hero__float small { font-size: 8px; }
  .hero__float-icon { width: 29px; height: 29px; border-radius: 9px; }
  .hero__float-icon svg { width: 16px; height: 16px; }
  .hero__float--top { top: 14%; right: -5%; }
  .hero__float--bottom { bottom: 8%; left: -4%; }
  .hero__seal { width: 48px; height: 48px; left: 6%; top: 8%; font-size: 9px; }
  .hero__seal svg { width: 15px; height: 15px; }

  .trust-wrap {
    margin-top: -16px;
  }

  .trust-item {
    padding: 8px 7px;
    gap: 8px;
  }

  .trust-item__icon {
    width: 32px;
    height: 32px;
    border-radius: 9px;
  }

  .trust-item__icon svg { width: 16px; height: 16px; }
  .trust-item strong { font-size: 11px; }
  .trust-item small { font-size: 9px; white-space: normal; line-height: 1.4; }

  .category-grid,
  .service-grid,
  .package-grid,
  .review-grid {
    grid-template-columns: 1fr;
  }

  .category-card {
    align-items: center;
    padding: 16px;
  }

  .category-card__icon {
    width: 44px;
    height: 44px;
    border-radius: 13px;
  }

  .category-card__content strong {
    font-size: 17px;
  }

  .team-grid {
    grid-template-columns: 1fr;
  }

  .product-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 11px;
  }

  .product-grid :deep(.product-card__art) {
    height: 124px;
  }

  .product-grid :deep(.product-card__body) {
    padding: 12px;
  }

  .product-grid :deep(.product-card h3) {
    font-size: 15px;
  }

  .product-grid :deep(.product-card p) {
    display: none;
  }

  .product-grid :deep(.product-card .price strong) {
    font-size: 19px;
  }

  .product-grid :deep(.product-card .price del) {
    display: none;
  }

  .step-item {
    gap: 12px;
    padding: 14px 13px;
    align-items: flex-start;
  }

  .step-item__num {
    font-size: 23px;
  }

  .step-item__icon {
    display: none;
  }

  .cta-section {
    padding-bottom: 48px;
  }

  .cta-band {
    padding: 28px 22px;
    border-radius: 22px;
  }
}
</style>
