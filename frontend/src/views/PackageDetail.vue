<template>
  <div class="package-detail-page">
    <div class="container">
      <div class="breadcrumb detail-breadcrumb">
        <router-link to="/">首页</router-link><span class="sep">/</span>
        <router-link to="/packages">康护套餐</router-link><span class="sep">/</span>
        <span>{{ detail?.packageInfo.name || '套餐详情' }}</span>
      </div>

      <div v-if="loading" class="detail-grid">
        <div class="skeleton" style="height: 520px; border-radius: 24px"></div>
        <div class="skeleton" style="height: 460px; border-radius: 22px"></div>
      </div>

      <EmptyState v-else-if="error || !detail" title="这个康护套餐暂时找不到了" description="它可能已经调整，去看看其他适合您家的照护组合吧。" action-text="返回康护套餐" action-to="/packages" />

      <template v-else>
        <div class="detail-grid">
          <div class="detail-main">
            <div class="package-visual">
              <ArtPanel :cover-key="detail.packageInfo.coverKey" :label="`${detail.packageInfo.period} · 康护组合`" size="lg" />
            </div>

            <section class="info-card">
              <span class="eyebrow">CARE BUNDLE</span>
              <h1>{{ detail.packageInfo.name }}</h1>
              <p class="package-lead">{{ detail.packageInfo.subtitle }}</p>
              <div class="tag-row">
                <span v-for="tag in splitText(detail.packageInfo.tags)" :key="tag" class="tag">{{ tag }}</span>
              </div>
              <p class="package-desc">{{ detail.packageInfo.description }}</p>
            </section>

            <section class="info-card">
              <div class="info-card__head">
                <div>
                  <span class="eyebrow">WHAT'S INCLUDED</span>
                  <h2>套餐包含项目</h2>
                </div>
                <span class="info-card__count">共 {{ detail.items.length }} 类项目</span>
              </div>
              <div class="included-list">
                <div v-for="line in detail.items" :key="`${line.itemType}-${line.itemId}`" class="included-item">
                  <div class="included-item__art">
                    <ArtPanel :cover-key="line.detail.coverKey" size="sm" />
                  </div>
                  <div class="included-item__body">
                    <div class="included-item__meta">
                      <span class="pill pill-soft">{{ itemTypeLabel(line.itemType) }}</span>
                      <span>价值 {{ money(line.detail.price * line.quantity) }}</span>
                    </div>
                    <h3>{{ line.detail.name }} <em>× {{ line.quantity }}</em></h3>
                    <p>{{ line.detail.subtitle }}</p>
                  </div>
                </div>
              </div>
            </section>

            <section class="info-card">
              <span class="eyebrow">HOW IT WORKS</span>
              <h2>预约与使用说明</h2>
              <ol class="use-steps">
                <li><span>1</span><div><strong>下单并联系顾问</strong><p>支付后，康护顾问会在服务时间内联系您，了解服务对象情况并确认首次上门时间。</p></div></li>
                <li><span>2</span><div><strong>按需安排每次服务</strong><p>在 {{ detail.packageInfo.period }} 有效期内，和顾问一起按恢复节奏与家庭时间安排各项服务。</p></div></li>
                <li><span>3</span><div><strong>查看记录并评价</strong><p>每次服务完成后，可在订单详情查看服务者记录；全部使用完成后可对套餐进行评价。</p></div></li>
              </ol>
            </section>
          </div>

          <aside class="detail-aside">
            <div class="booking-card">
              <div class="booking-card__top">
                <span class="pill pill-gold">省心组合</span>
                <button type="button" class="fav-btn" :class="{ active: isFav }" :aria-label="isFav ? '取消收藏' : '收藏套餐'" @click="toggleFavorite">
                  <Heart :size="19" :fill="isFav ? 'currentColor' : 'none'" />
                </button>
              </div>
              <span class="booking-card__label">套餐价格</span>
              <div class="booking-price">
                <div class="price">
                  <span class="yen">¥</span>
                  <strong>{{ numberText(detail.packageInfo.price) }}</strong>
                  <small>/{{ detail.packageInfo.unit }}</small>
                </div>
                <del v-if="detail.packageInfo.originalPrice > detail.packageInfo.price">单项目合计 ¥{{ numberText(detail.packageInfo.originalPrice) }}</del>
              </div>
              <div class="save-line">
                <span>组合价较单项目合计省</span>
                <strong>{{ money(detail.packageInfo.originalPrice - detail.packageInfo.price) }}</strong>
              </div>

              <div class="period-line">
                <CalendarDays :size="18" />
                <div>
                  <span>套餐有效期</span>
                  <strong>{{ detail.packageInfo.period }}</strong>
                </div>
              </div>

              <div class="booking-row">
                <div>
                  <strong>购买数量</strong>
                  <small>每份套餐可按需预约</small>
                </div>
                <QuantityStepper v-model="quantity" :min="1" :max="10" />
              </div>

              <div class="booking-total">
                <span>预计合计</span>
                <strong>{{ money(detail.packageInfo.price * quantity) }}</strong>
              </div>

              <button type="button" class="btn btn-coral btn-lg btn-block" @click="buyNow">立即预约套餐 <ArrowRight :size="17" /></button>
              <button type="button" class="btn btn-outline btn-block" :disabled="adding" @click="addToCart">
                <LoaderCircle v-if="adding" :size="16" class="spin" />
                <ShoppingBag v-else :size="16" />
                加入预约清单
              </button>

              <div class="booking-guarantees">
                <span><ShieldCheck :size="15" /> 平台审核服务者，统一协调安排</span>
                <span><ClipboardCheck :size="15" /> 每次服务有记录，可查看可评价</span>
                <span><HeartHandshake :size="15" /> 康护顾问一对一跟进</span>
              </div>
            </div>
          </aside>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight, CalendarDays, ClipboardCheck, Heart, HeartHandshake, LoaderCircle, ShieldCheck, ShoppingBag } from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import QuantityStepper from '@/components/QuantityStepper.vue'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { Favorite, PackageDetail } from '@/types'
import { itemTypeLabel, money, numberText, splitText } from '@/utils/format'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(true)
const error = ref(false)
const detail = ref<PackageDetail | null>(null)
const favorites = ref<Favorite[]>([])
const quantity = ref(1)
const adding = ref(false)

const isFav = computed(() => favorites.value.some((f) => f.targetType === 'PACKAGE' && f.targetId === detail.value?.packageInfo.id))

async function load() {
  loading.value = true
  error.value = false
  const id = Number(route.params.id)
  try {
    detail.value = await api.get<PackageDetail>(`/catalog/packages/${id}`)
    quantity.value = 1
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
  if (!detail.value) return
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可预约康护套餐')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (adding.value) return
  adding.value = true
  try {
    await cartStore.add('PACKAGE', detail.value.packageInfo.id, quantity.value)
  } finally {
    adding.value = false
  }
}

function buyNow() {
  if (!detail.value) return
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可预约康护套餐')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  router.push({ path: '/checkout', query: { type: 'PACKAGE', id: String(detail.value.packageInfo.id), qty: String(quantity.value) } })
}

async function toggleFavorite() {
  if (!detail.value) return
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可收藏套餐')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  const result = await api.post<{ favorited: boolean }>('/auth/favorites/toggle', { targetType: 'PACKAGE', targetId: detail.value.packageInfo.id })
  if (result.favorited) {
    favorites.value.push({ id: Date.now(), userId: userStore.user!.id, targetType: 'PACKAGE', targetId: detail.value.packageInfo.id, createdAt: new Date().toISOString() })
  } else {
    favorites.value = favorites.value.filter((f) => !(f.targetType === 'PACKAGE' && f.targetId === detail.value?.packageInfo.id))
  }
  ElMessage.success(result.favorited ? '已收藏，可在个人中心查看' : '已取消收藏')
}

watch(() => route.params.id, load, { immediate: true })
</script>

<style scoped>
.package-detail-page {
  padding-bottom: 84px;
}

.detail-breadcrumb {
  margin: 26px 0 22px;
}

.detail-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 340px;
  align-items: start;
  gap: 24px;
}

.detail-main {
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-width: 0;
}

.package-visual {
  height: 300px;
  overflow: hidden;
  border-radius: 24px;
  box-shadow: var(--shadow-sm);
}

.package-visual :deep(.art-panel) {
  min-height: 100%;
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
  margin-bottom: 19px;
}

.info-card__count {
  color: var(--muted);
  font-size: 12px;
}

.info-card h1 {
  margin: 10px 0;
  font-size: clamp(29px, 3.5vw, 40px);
}

.package-lead {
  color: var(--ink-2);
  font-size: 16px;
  line-height: 1.8;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin: 15px 0;
}

.package-desc {
  padding-top: 17px;
  border-top: 1px dashed var(--line-strong);
  color: var(--muted);
  font-size: 14px;
  line-height: 1.95;
}

.included-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.included-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 11px;
  border: 1px solid var(--line);
  border-radius: 15px;
  background: #fcfaf5;
}

.included-item__art {
  width: 88px;
  height: 76px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 11px;
}

.included-item__body {
  flex: 1;
  min-width: 0;
}

.included-item__meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  color: var(--faint);
  font-size: 11px;
}

.included-item__meta .pill {
  padding: 2px 8px;
  font-size: 10px;
}

.included-item h3 {
  margin: 5px 0 3px;
  font-size: 18px;
  line-height: 1.45;
}

.included-item h3 em {
  margin-left: 5px;
  color: var(--coral-deep);
  font-family: var(--font-sans);
  font-size: 12px;
  font-style: normal;
  font-weight: 600;
}

.included-item p {
  overflow: hidden;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.6;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.use-steps {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-top: 19px;
}

.use-steps li {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.use-steps li > span {
  display: inline-grid;
  place-items: center;
  width: 27px;
  height: 27px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--pine);
  color: #fffaf1;
  font-family: var(--font-display);
  font-size: 13px;
}

.use-steps strong {
  display: block;
  color: var(--ink);
  font-size: 13px;
  line-height: 1.5;
}

.use-steps p {
  margin-top: 2px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.75;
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
  margin-bottom: 16px;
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
  flex-direction: column;
  gap: 5px;
  margin: 3px 0 12px;
}

.booking-price .price strong {
  font-size: 36px;
}

.booking-price > del {
  color: var(--faint);
  font-size: 12px;
}

.save-line {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 11px;
  border-radius: 9px;
  background: var(--coral-soft);
  color: var(--coral-deep);
  font-size: 11px;
}

.save-line strong {
  font-family: var(--font-display);
  font-size: 17px;
  font-weight: 600;
}

.period-line {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 14px 0;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--line);
  color: var(--pine-soft);
}

.period-line span {
  display: block;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.4;
}

.period-line strong {
  display: block;
  color: var(--ink);
  font-size: 13px;
  line-height: 1.4;
}

.booking-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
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
  margin-bottom: 14px;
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
  margin-top: 16px;
  padding-top: 14px;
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

@media (max-width: 860px) {
  .detail-grid {
    grid-template-columns: minmax(0, 1fr) 300px;
    gap: 18px;
  }
}

@media (max-width: 740px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }

  .detail-aside {
    position: static;
    order: -1;
  }

  .booking-card {
    box-shadow: var(--shadow-sm);
  }

  .package-visual {
    height: 228px;
  }
}

@media (max-width: 560px) {
  .package-detail-page {
    padding-bottom: 52px;
  }

  .info-card {
    padding: 20px 17px;
  }

  .included-item {
    align-items: flex-start;
    gap: 11px;
  }

  .included-item__art {
    width: 68px;
    height: 68px;
  }

  .included-item h3 {
    font-size: 16px;
  }
}
</style>
