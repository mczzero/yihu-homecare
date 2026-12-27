<template>
  <div class="detail-page">
    <div class="container">
      <div class="breadcrumb detail-breadcrumb">
        <router-link to="/">首页</router-link><span class="sep">/</span>
        <router-link to="/services">康护服务</router-link><span class="sep">/</span>
        <span>{{ service?.name || '服务详情' }}</span>
      </div>

      <div v-if="loading" class="detail-loading">
        <div class="skeleton detail-art-skeleton"></div>
        <div class="detail-main">
          <div class="skeleton" style="height: 30px; width: 36%"></div>
          <div class="skeleton" style="height: 56px; width: 78%; margin-top: 20px"></div>
          <div class="skeleton" style="height: 90px; width: 100%; margin-top: 20px"></div>
          <div class="skeleton" style="height: 200px; width: 100%; margin-top: 20px"></div>
        </div>
      </div>

      <EmptyState v-else-if="error || !service" title="这项服务暂时找不到" description="它可能已经下架或调整，去看看其他专业上门服务吧。" action-text="返回服务列表" action-to="/services" />

      <template v-else>
        <div class="detail-grid">
          <div class="detail-main">
            <div class="detail-art">
              <ArtPanel :cover-key="service.coverKey" :label="service.categoryName" size="lg" />
              <div class="detail-art__stats">
                <span><Star :size="14" fill="currentColor" /> {{ Number(service.rating).toFixed(1) }} 分</span>
                <i></i>
                <span>已服务 {{ service.sales.toLocaleString('zh-CN') }} 人次</span>
                <i></i>
                <span>约 {{ durationText(service.duration) }}</span>
              </div>
            </div>

            <section class="info-card service-intro">
              <span class="eyebrow">CARE SERVICE</span>
              <h1>{{ service.name }}</h1>
              <p class="service-intro__lead">{{ service.subtitle }}</p>
              <div class="tag-row">
                <span v-for="tag in splitText(service.tags)" :key="tag" class="tag">{{ tag }}</span>
              </div>
              <p class="service-intro__desc">{{ service.description }}</p>
            </section>

            <section class="info-card">
              <div class="info-card__head">
                <div>
                  <span class="eyebrow">WHAT'S INCLUDED</span>
                  <h2>服务内容</h2>
                </div>
                <span class="info-card__hint"><BadgeCheck :size="16" /> 按服务规范执行</span>
              </div>
              <ul class="scope-list">
                <li v-for="(item, index) in scopeItems" :key="item">
                  <span class="scope-list__num">0{{ index + 1 }}</span>
                  <span>{{ item }}</span>
                  <Check :size="17" :stroke-width="2.2" />
                </li>
              </ul>
            </section>

            <div class="info-columns">
              <section class="info-card">
                <span class="eyebrow">SUITABLE FOR</span>
                <h2>适合人群</h2>
                <div class="suitable-box">
                  <HeartHandshake :size="24" :stroke-width="1.5" />
                  <p>{{ service.suitableFor }}</p>
                </div>
              </section>
              <section class="info-card">
                <span class="eyebrow">SERVICE PROCESS</span>
                <h2>服务流程</h2>
                <ol class="process-list">
                  <li v-for="(step, index) in processSteps" :key="step">
                    <span>{{ index + 1 }}</span>
                    <p>{{ step }}</p>
                  </li>
                </ol>
              </section>
            </div>

            <section v-if="recommendedTeam.length > 0" class="info-card team-recommend">
              <div class="info-card__head">
                <div>
                  <span class="eyebrow">YOUR CARE TEAM</span>
                  <h2>可能为您服务的康护师</h2>
                </div>
                <router-link to="/caregivers" class="text-link">认识全部团队 <ArrowRight :size="14" /></router-link>
              </div>
              <div class="mini-team-grid">
                <div v-for="member in recommendedTeam" :key="member.id" class="mini-team">
                  <span class="mini-team__avatar" :style="{ background: member.avatarColor }">{{ member.name.slice(0, 1) }}</span>
                  <div class="mini-team__body">
                    <strong>{{ member.name }} <BadgeCheck :size="15" /></strong>
                    <small>{{ member.title }}</small>
                    <p>{{ splitText(member.specialties).slice(0, 2).join(' · ') }}</p>
                  </div>
                  <span class="mini-team__years">{{ member.years }} 年经验</span>
                </div>
              </div>
              <p class="team-note">实际服务者由平台根据服务类型、档期与您的需求匹配，并在派单后于订单详情中展示。</p>
            </section>
          </div>

          <aside class="detail-aside">
            <div class="booking-card">
              <div class="booking-card__top">
                <span class="pill pill-soft">{{ service.categoryName }}</span>
                <button type="button" class="fav-btn" :class="{ active: isFav }" :aria-label="isFav ? '取消收藏' : '收藏服务'" @click="toggleFavorite">
                  <Heart :size="19" :fill="isFav ? 'currentColor' : 'none'" />
                </button>
              </div>
              <span class="booking-card__label">预约这项服务</span>
              <div class="booking-price">
                <div class="price">
                  <span class="yen">¥</span>
                  <strong>{{ numberText(service.price) }}</strong>
                  <small>/{{ service.unit }}</small>
                </div>
                <del v-if="service.originalPrice > service.price">门市价 ¥{{ numberText(service.originalPrice) }}</del>
              </div>

              <div class="booking-row">
                <div>
                  <strong>预约数量</strong>
                  <small>可按需增加次数</small>
                </div>
                <QuantityStepper v-model="quantity" :min="1" :max="99" />
              </div>

              <div class="booking-total">
                <span>预计合计</span>
                <strong>{{ money(service.price * quantity) }}</strong>
              </div>

              <button type="button" class="btn btn-coral btn-lg btn-block" @click="buyNow">
                立即预约 <ArrowRight :size="17" />
              </button>
              <button type="button" class="btn btn-outline btn-block" :disabled="adding" @click="addToCart">
                <LoaderCircle v-if="adding" :size="16" class="spin" />
                <ShoppingBag v-else :size="16" />
                加入预约清单
              </button>

              <div class="booking-guarantees">
                <span><ShieldCheck :size="15" /> 服务者资质经平台审核</span>
                <span><ClipboardCheck :size="15" /> 服务完成有记录，可评价与售后</span>
                <span><HeartHandshake :size="15" /> 康护顾问协助确认服务细节</span>
              </div>
            </div>
          </aside>
        </div>

        <section class="reviews-block">
          <SectionHeading eyebrow="REAL REVIEWS" title="来自已完成订单的评价" description="只展示真实完成服务的用户评价，每一条反馈都会被认真看见。" />

          <div class="reviews-layout">
            <div class="review-summary">
              <strong>{{ reviews.count > 0 ? Number(reviews.average).toFixed(1) : '—' }}</strong>
              <div class="review-summary__stars">
                <Star v-for="n in 5" :key="n" :size="16" :fill="n <= Math.round(reviews.average) ? 'currentColor' : 'none'" />
              </div>
              <span>综合评分</span>
              <small>{{ reviews.count }} 条真实评价</small>
            </div>

            <div v-if="reviews.records.length > 0" class="review-list">
              <article v-for="review in reviews.records.slice(0, 6)" :key="review.id" class="review-item">
                <div class="review-item__head">
                  <span class="review-item__avatar">{{ review.userName.slice(0, 1) }}</span>
                  <div>
                    <strong>{{ review.userName }}</strong>
                    <small>{{ formatDateTime(review.createdAt) }}</small>
                  </div>
                  <span class="review-item__stars">
                    <Star v-for="n in review.rating" :key="n" :size="13" fill="currentColor" />
                  </span>
                </div>
                <p>{{ review.content }}</p>
                <div v-if="splitText(review.tags).length > 0" class="review-item__tags">
                  <span v-for="tag in splitText(review.tags)" :key="tag">{{ tag }}</span>
                </div>
                <div v-if="review.reply" class="review-reply">
                  <strong>颐护到家回复</strong>
                  <p>{{ review.reply }}</p>
                </div>
              </article>
            </div>
            <div v-else class="review-empty">
              <MessageCircle :size="25" :stroke-width="1.5" />
              <p>这项服务还没有评价，成为第一个分享真实体验的人吧。</p>
            </div>
          </div>
        </section>

        <section v-if="related.length > 0" class="related-block">
          <SectionHeading eyebrow="YOU MAY ALSO LIKE" title="同类服务推荐" />
          <div class="related-grid">
            <ServiceCard v-for="item in related" :key="item.id" :service="item" />
          </div>
        </section>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowRight,
  BadgeCheck,
  Check,
  ClipboardCheck,
  Heart,
  HeartHandshake,
  LoaderCircle,
  MessageCircle,
  ShieldCheck,
  ShoppingBag,
  Star,
} from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import QuantityStepper from '@/components/QuantityStepper.vue'
import ServiceCard from '@/components/ServiceCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import SectionHeading from '@/components/SectionHeading.vue'
import { api } from '@/api/http'
import type { Caregiver, Favorite, PageResult, ReviewPage, ServiceItem } from '@/types'
import { durationText, formatDateTime, money, numberText, splitText } from '@/utils/format'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(true)
const error = ref(false)
const service = ref<ServiceItem | null>(null)
const reviews = ref<ReviewPage>({ average: 0, count: 0, records: [] })
const team = ref<Caregiver[]>([])
const related = ref<ServiceItem[]>([])
const favorites = ref<Favorite[]>([])
const quantity = ref(1)
const adding = ref(false)

const scopeItems = computed(() => splitText(service.value?.serviceScope, '|'))
const processSteps = computed(() => splitText(service.value?.steps, '|'))
const isFav = computed(() => favorites.value.some((f) => f.targetType === 'SERVICE' && f.targetId === service.value?.id))
const recommendedTeam = computed(() => {
  if (!service.value) return []
  const idsByCategory: Record<number, number[]> = { 1: [1, 6], 2: [2], 3: [3], 4: [4], 5: [5], 6: [5] }
  const ids = idsByCategory[service.value.categoryId] || []
  const recommended = team.value.filter((m) => ids.includes(m.id))
  return (recommended.length > 0 ? recommended : team.value).slice(0, 2)
})

async function load() {
  loading.value = true
  error.value = false
  const id = Number(route.params.id)
  try {
    const [detail, reviewData, members] = await Promise.all([
      api.get<ServiceItem>(`/catalog/services/${id}`),
      api.get<ReviewPage>('/trade/reviews', { itemType: 'SERVICE', itemId: id }),
      api.get<Caregiver[]>('/care/caregivers', { limit: 6 }),
    ])
    service.value = detail
    reviews.value = reviewData
    team.value = members
    quantity.value = 1
    if (detail.categoryId) {
      const rel = await api.get<PageResult<ServiceItem>>('/catalog/services', { categoryId: detail.categoryId, sort: 'popular', page: 1, size: 4 })
      related.value = rel.records.filter((item) => item.id !== detail.id).slice(0, 3)
    }
    if (userStore.isLoggedIn) {
      try {
        favorites.value = await api.get<Favorite[]>('/auth/favorites')
      } catch {
        favorites.value = []
      }
    } else {
      favorites.value = []
    }
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

async function addToCart() {
  if (!service.value) return
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可预约服务')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (adding.value) return
  adding.value = true
  try {
    await cartStore.add('SERVICE', service.value.id, quantity.value)
  } finally {
    adding.value = false
  }
}

function buyNow() {
  if (!service.value) return
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可预约服务')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  router.push({ path: '/checkout', query: { type: 'SERVICE', id: String(service.value.id), qty: String(quantity.value) } })
}

async function toggleFavorite() {
  if (!service.value) return
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可收藏喜欢的服务')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  const result = await api.post<{ favorited: boolean }>('/auth/favorites/toggle', { targetType: 'SERVICE', targetId: service.value.id })
  if (result.favorited) {
    favorites.value.push({ id: Date.now(), userId: userStore.user!.id, targetType: 'SERVICE', targetId: service.value.id, createdAt: new Date().toISOString() })
  } else {
    favorites.value = favorites.value.filter((f) => !(f.targetType === 'SERVICE' && f.targetId === service.value?.id))
  }
  ElMessage.success(result.favorited ? '已收藏，可在个人中心查看' : '已取消收藏')
}

watch(() => route.params.id, load, { immediate: true })
</script>

<style scoped>
.detail-page {
  padding-bottom: 84px;
}

.detail-breadcrumb {
  margin: 26px 0 22px;
}

.detail-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 330px;
  align-items: start;
  gap: 24px;
}

.detail-main {
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-width: 0;
}

.detail-loading {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 330px;
  gap: 24px;
}

.detail-art-skeleton {
  height: 320px;
  border-radius: 24px;
}

.detail-art {
  position: relative;
  height: 320px;
  overflow: hidden;
  border-radius: 24px;
  box-shadow: var(--shadow-sm);
}

.detail-art :deep(.art-panel) {
  min-height: 100%;
}

.detail-art__stats {
  position: absolute;
  left: 18px;
  bottom: 16px;
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 7px 13px;
  border-radius: 999px;
  background: rgba(255, 253, 248, 0.88);
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
  backdrop-filter: blur(8px);
  box-shadow: 0 4px 16px rgba(23, 64, 57, 0.08);
}

.detail-art__stats span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.detail-art__stats span:first-child {
  color: #9b7237;
  font-weight: 600;
}

.detail-art__stats i {
  width: 1px;
  height: 11px;
  background: rgba(23, 64, 57, 0.18);
}

.info-card {
  padding: 26px 28px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.info-card h2 {
  margin-top: 7px;
  font-size: 24px;
}

.info-card__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
  margin-bottom: 18px;
}

.info-card__hint {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--pine-soft);
  font-size: 12px;
}

.service-intro h1 {
  margin: 10px 0 10px;
  font-size: clamp(30px, 3.6vw, 42px);
}

.service-intro__lead {
  color: var(--ink-2);
  font-size: 16px;
  line-height: 1.75;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin: 16px 0;
}

.service-intro__desc {
  padding-top: 17px;
  border-top: 1px dashed var(--line-strong);
  color: var(--muted);
  font-size: 14px;
  line-height: 1.95;
}

.scope-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.scope-list li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 13px 14px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #fcfaf5;
  color: var(--ink-2);
  font-size: 13px;
  line-height: 1.6;
}

.scope-list__num {
  color: var(--coral);
  font-family: var(--font-display);
  font-size: 17px;
  font-weight: 600;
}

.scope-list li > svg {
  flex-shrink: 0;
  margin-left: auto;
  color: var(--pine-soft);
}

.info-columns {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}

.suitable-box {
  display: flex;
  align-items: flex-start;
  gap: 11px;
  margin-top: 16px;
  padding: 15px;
  border-radius: 13px;
  background: var(--mint-2);
  color: var(--pine-soft);
}

.suitable-box svg {
  flex-shrink: 0;
  margin-top: 1px;
}

.suitable-box p {
  color: var(--ink-2);
  font-size: 13px;
  line-height: 1.8;
}

.process-list {
  display: flex;
  flex-direction: column;
  gap: 11px;
  margin-top: 17px;
}

.process-list li {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  font-size: 13px;
  line-height: 1.6;
}

.process-list li span {
  display: inline-grid;
  place-items: center;
  width: 22px;
  height: 22px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--pine);
  color: #fffaf1;
  font-family: var(--font-display);
  font-size: 12px;
}

.process-list li:not(:last-child) p {
  padding-bottom: 11px;
  border-bottom: 1px dashed var(--line);
}

.process-list p {
  flex: 1;
  color: var(--ink-2);
  padding-top: 1px;
}

.mini-team-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.mini-team {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 13px;
  border: 1px solid var(--line);
  border-radius: 14px;
  background: #fcfaf5;
}

.mini-team__avatar {
  display: inline-grid;
  place-items: center;
  width: 44px;
  height: 44px;
  flex-shrink: 0;
  border-radius: 50%;
  color: var(--pine-deep);
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
}

.mini-team__body {
  min-width: 0;
  flex: 1;
}

.mini-team__body strong {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 16px;
  line-height: 1.4;
}

.mini-team__body strong svg {
  color: var(--coral);
}

.mini-team__body small {
  display: block;
  overflow: hidden;
  color: var(--muted);
  font-size: 11px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.mini-team__body p {
  margin-top: 3px;
  overflow: hidden;
  color: var(--faint);
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.mini-team__years {
  flex-shrink: 0;
  color: var(--coral-deep);
  font-size: 11px;
  font-weight: 600;
}

.team-note {
  margin-top: 13px;
  color: var(--faint);
  font-size: 11px;
  line-height: 1.7;
}

.detail-aside {
  position: sticky;
  top: 96px;
}

.booking-card {
  padding: 22px 21px 20px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--paper);
  box-shadow: var(--shadow-md);
}

.booking-card__top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 17px;
}

.fav-btn {
  display: inline-grid;
  place-items: center;
  width: 36px;
  height: 36px;
  border: 1px solid var(--line);
  border-radius: 50%;
  background: transparent;
  color: var(--muted);
  transition: color 0.2s ease, border-color 0.2s ease, background 0.2s ease;
}

.fav-btn:hover,
.fav-btn.active {
  border-color: rgba(217, 120, 88, 0.35);
  background: var(--coral-soft);
  color: var(--coral-deep);
}

.booking-card__label {
  color: var(--muted);
  font-size: 12px;
}

.booking-price {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 5px 12px;
  margin: 3px 0 20px;
  padding-bottom: 18px;
  border-bottom: 1px solid var(--line);
}

.booking-price .price strong {
  font-size: 36px;
}

.booking-price > del {
  color: var(--faint);
  font-size: 12px;
}

.booking-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.booking-row strong {
  display: block;
  color: var(--ink);
  font-size: 13px;
  line-height: 1.5;
}

.booking-row small {
  display: block;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.5;
}

.booking-total {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 15px;
  padding: 12px 13px;
  border-radius: 11px;
  background: var(--mint-2);
  color: var(--ink-2);
  font-size: 12px;
}

.booking-total strong {
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 600;
}

.booking-card > .btn {
  margin-bottom: 9px;
}

.booking-guarantees {
  display: flex;
  flex-direction: column;
  gap: 7px;
  margin-top: 17px;
  padding-top: 15px;
  border-top: 1px dashed var(--line-strong);
  color: var(--muted);
  font-size: 11px;
  line-height: 1.5;
}

.booking-guarantees span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.booking-guarantees svg {
  flex-shrink: 0;
  color: var(--pine-soft);
}

.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.reviews-block {
  padding-top: 54px;
}

.reviews-layout {
  display: grid;
  grid-template-columns: 190px minmax(0, 1fr);
  align-items: start;
  gap: 22px;
}

.review-summary {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 25px 15px;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.review-summary > strong {
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 52px;
  font-weight: 600;
  line-height: 1.1;
}

.review-summary__stars {
  display: flex;
  gap: 2px;
  margin: 8px 0 8px;
  color: #c69a56;
}

.review-summary > span {
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 600;
}

.review-summary > small {
  margin-top: 2px;
  color: var(--faint);
  font-size: 11px;
}

.review-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
}

.review-item {
  padding: 19px 19px 17px;
  border: 1px solid var(--line);
  border-radius: 18px;
  background: var(--paper);
}

.review-item__head {
  display: flex;
  align-items: center;
  gap: 9px;
}

.review-item__avatar {
  display: inline-grid;
  place-items: center;
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--mint);
  color: var(--pine);
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
}

.review-item__head strong {
  display: block;
  color: var(--ink);
  font-size: 12px;
  line-height: 1.4;
}

.review-item__head small {
  display: block;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.4;
}

.review-item__stars {
  display: inline-flex;
  gap: 1px;
  margin-left: auto;
  color: #c69a56;
}

.review-item > p {
  margin: 12px 0 10px;
  color: var(--ink-2);
  font-size: 13px;
  line-height: 1.85;
}

.review-item__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.review-item__tags span {
  padding: 2px 7px;
  border-radius: 5px;
  background: var(--mint-2);
  color: var(--pine-soft);
  font-size: 10px;
}

.review-reply {
  margin-top: 11px;
  padding: 10px 12px;
  border-radius: 9px;
  background: #f5f2e9;
  font-size: 11px;
  line-height: 1.7;
}

.review-reply strong {
  color: var(--pine);
  font-size: 11px;
}

.review-reply p {
  margin-top: 2px;
  color: var(--muted);
}

.review-empty {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 30px 22px;
  border: 1px dashed var(--line-strong);
  border-radius: 18px;
  color: var(--muted);
  font-size: 13px;
}

.related-block {
  padding-top: 52px;
}

.related-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

@media (max-width: 960px) {
  .detail-grid,
  .detail-loading {
    grid-template-columns: minmax(0, 1fr) 300px;
    gap: 18px;
  }

  .info-columns {
    grid-template-columns: 1fr;
  }

  .scope-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 780px) {
  .detail-grid,
  .detail-loading {
    grid-template-columns: 1fr;
  }

  .detail-aside {
    position: static;
    order: -1;
  }

  .booking-card {
    box-shadow: var(--shadow-sm);
  }

  .detail-art {
    height: 250px;
  }

  .reviews-layout {
    grid-template-columns: 1fr;
  }

  .review-summary {
    flex-direction: row;
    flex-wrap: wrap;
    justify-content: center;
    gap: 4px 12px;
    padding: 16px;
  }

  .review-summary > strong {
    font-size: 36px;
  }

  .review-summary__stars {
    margin: 0;
  }

  .review-summary > span,
  .review-summary > small {
    display: none;
  }
}

@media (max-width: 600px) {
  .detail-page {
    padding-bottom: 52px;
  }

  .info-card {
    padding: 20px 17px;
  }

  .info-card h2 {
    font-size: 21px;
  }

  .mini-team-grid,
  .review-list,
  .related-grid {
    grid-template-columns: 1fr;
  }

  .mini-team__years {
    display: none;
  }

  .detail-art {
    height: 226px;
  }

  .detail-art__stats {
    left: 10px;
    bottom: 10px;
    gap: 7px;
    padding: 6px 10px;
    font-size: 10px;
  }
}
</style>
