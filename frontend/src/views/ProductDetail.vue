<template>
  <div class="product-detail-page">
    <div class="container">
      <div class="breadcrumb detail-breadcrumb">
        <router-link to="/">首页</router-link><span class="sep">/</span>
        <router-link to="/store">健康商城</router-link><span class="sep">/</span>
        <span>{{ product?.name || '商品详情' }}</span>
      </div>

      <div v-if="loading" class="detail-grid">
        <div class="skeleton" style="height: 430px; border-radius: 24px"></div>
        <div>
          <div class="skeleton" style="height: 24px; width: 30%"></div>
          <div class="skeleton" style="height: 56px; width: 84%; margin-top: 18px"></div>
          <div class="skeleton" style="height: 80px; width: 100%; margin-top: 18px"></div>
          <div class="skeleton" style="height: 220px; width: 100%; margin-top: 18px"></div>
        </div>
      </div>

      <EmptyState v-else-if="error || !product" title="这件好物暂时找不到了" description="它可能已经下架或售罄，去健康商城看看其他居家康护好物吧。" action-text="返回健康商城" action-to="/store" />

      <template v-else>
        <div class="detail-grid">
          <div class="product-visual">
            <ArtPanel :cover-key="product.coverKey" :label="product.categoryName" size="lg" />
            <div class="product-visual__caption">
              <span><ShieldCheck :size="15" /> 平台严选 · 品质保障</span>
              <span>图片为产品主题示意</span>
            </div>
          </div>

          <div class="product-info">
            <div class="product-info__top">
              <span class="pill pill-soft">{{ product.categoryName }}</span>
              <button type="button" class="fav-btn" :class="{ active: isFav }" :aria-label="isFav ? '取消收藏' : '收藏商品'" @click="toggleFavorite">
                <Heart :size="19" :fill="isFav ? 'currentColor' : 'none'" />
              </button>
            </div>
            <h1>{{ product.name }}</h1>
            <p class="product-info__subtitle">{{ product.subtitle }}</p>

            <div class="product-price-box">
              <div class="price">
                <span class="yen">¥</span>
                <strong>{{ numberText(product.price) }}</strong>
                <small>/{{ product.unit }}</small>
              </div>
              <del v-if="product.originalPrice > product.price">¥{{ numberText(product.originalPrice) }}</del>
              <span class="product-price-box__sales">已售 {{ product.sales }} 件</span>
            </div>

            <div class="product-facts">
              <div>
                <span>库存状态</span>
                <strong v-if="product.stock > 10">库存充足（{{ product.stock }} {{ product.unit }}）</strong>
                <strong v-else-if="product.stock > 0" class="low">库存紧张，仅剩 {{ product.stock }} {{ product.unit }}</strong>
                <strong v-else class="low">暂时售罄</strong>
              </div>
              <div>
                <span>计价单位</span>
                <strong>每{{ product.unit }}</strong>
              </div>
              <div>
                <span>商品分类</span>
                <strong>{{ product.categoryName }}</strong>
              </div>
              <div>
                <span>配送方式</span>
                <strong>{{ serviceDelivery ? '平台安排发货或配送安装' : '平台安排发货' }}</strong>
              </div>
            </div>

            <div class="tag-row">
              <span v-for="tag in splitText(product.tags)" :key="tag" class="tag">{{ tag }}</span>
            </div>

            <div class="purchase-row">
              <div class="purchase-qty">
                <span>购买数量</span>
                <QuantityStepper v-model="quantity" :min="1" :max="Math.max(1, Math.min(99, product.stock))" :disabled="product.stock <= 0" />
              </div>
              <div class="purchase-total">
                <span>小计</span>
                <strong>{{ money(product.price * quantity) }}</strong>
              </div>
            </div>

            <div class="purchase-actions">
              <button type="button" class="btn btn-primary btn-lg" :disabled="adding || product.stock <= 0" @click="addToCart">
                <LoaderCircle v-if="adding" :size="17" class="spin" />
                <ShoppingBag v-else :size="17" />
                加入购物车
              </button>
              <button type="button" class="btn btn-coral btn-lg" :disabled="product.stock <= 0" @click="buyNow">
                立即购买 <ArrowRight :size="16" />
              </button>
            </div>

            <p v-if="product.stock <= 0" class="sold-note">这件好物正在补货中，可以先收藏，稍后再来看看。</p>

            <div class="product-guarantees">
              <span><BadgeCheck :size="16" /> 平台审核商品信息</span>
              <span><Truck :size="16" /> 库存下单时实时锁定</span>
              <span><Headphones :size="16" /> 康护顾问协助选购与售后</span>
            </div>
          </div>
        </div>

        <div class="product-content-grid">
          <section class="info-card">
            <span class="eyebrow">PRODUCT DETAILS</span>
            <h2>商品说明</h2>
            <p class="product-description">{{ product.description }}</p>
            <div class="notice-box">
              <Info :size="18" />
              <p>本商品为居家照护与生活辅助用品，不能替代医疗器械的专业诊断和治疗。涉及治疗、用药及康复方案，请遵医嘱并在专业人员指导下使用。</p>
            </div>
          </section>
          <section class="info-card">
            <span class="eyebrow">PURCHASE NOTES</span>
            <h2>购买与售后</h2>
            <ul class="notice-list">
              <li><Check :size="15" /> 订单支付后进入待发货 / 配送安排，发货前可在订单中申请退款。</li>
              <li><Check :size="15" /> 收到商品后请先检查外包装与数量，如有破损或错发请联系平台处理。</li>
              <li><Check :size="15" /> 辅具的安装、使用与适配请遵循随附说明书，必要时咨询专业人员。</li>
              <li><Check :size="15" /> 退款审核通过后，款项将按原支付方式退回。</li>
            </ul>
          </section>
        </div>

        <section v-if="related.length > 0" class="related-block">
          <SectionHeading eyebrow="MORE FOR YOUR HOME" title="同分类好物推荐" action-text="查看全部好物" action-to="/store" />
          <div class="related-grid">
            <ProductCard v-for="item in related" :key="item.id" :product="item" />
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
import { ArrowRight, BadgeCheck, Check, Headphones, Heart, Info, LoaderCircle, ShoppingBag, ShieldCheck, Truck } from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import QuantityStepper from '@/components/QuantityStepper.vue'
import ProductCard from '@/components/ProductCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import SectionHeading from '@/components/SectionHeading.vue'
import { api } from '@/api/http'
import type { Favorite, PageResult, Product } from '@/types'
import { money, numberText, splitText } from '@/utils/format'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(true)
const error = ref(false)
const product = ref<Product | null>(null)
const related = ref<Product[]>([])
const favorites = ref<Favorite[]>([])
const quantity = ref(1)
const adding = ref(false)

const isFav = computed(() => favorites.value.some((f) => f.targetType === 'PRODUCT' && f.targetId === product.value?.id))
const serviceDelivery = computed(() => (product.value?.stock || 0) <= 40 && /护理床|轮椅|制氧机|洗澡椅|气垫床/.test(product.value?.name || ''))

async function load() {
  loading.value = true
  error.value = false
  const id = Number(route.params.id)
  try {
    const detail = await api.get<Product>(`/catalog/products/${id}`)
    product.value = detail
    quantity.value = 1
    if (detail.categoryId) {
      const rel = await api.get<PageResult<Product>>('/catalog/products', { categoryId: detail.categoryId, page: 1, size: 5, sort: 'popular' })
      related.value = rel.records.filter((item) => item.id !== detail.id).slice(0, 4)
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
  if (!product.value) return
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可将好物加入购物车')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (adding.value) return
  adding.value = true
  try {
    await cartStore.add('PRODUCT', product.value.id, quantity.value)
  } finally {
    adding.value = false
  }
}

function buyNow() {
  if (!product.value) return
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可购买')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  router.push({ path: '/checkout', query: { type: 'PRODUCT', id: String(product.value.id), qty: String(quantity.value) } })
}

async function toggleFavorite() {
  if (!product.value) return
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可收藏喜欢的商品')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  const result = await api.post<{ favorited: boolean }>('/auth/favorites/toggle', { targetType: 'PRODUCT', targetId: product.value.id })
  if (result.favorited) {
    favorites.value.push({ id: Date.now(), userId: userStore.user!.id, targetType: 'PRODUCT', targetId: product.value.id, createdAt: new Date().toISOString() })
  } else {
    favorites.value = favorites.value.filter((f) => !(f.targetType === 'PRODUCT' && f.targetId === product.value?.id))
  }
  ElMessage.success(result.favorited ? '已收藏，可在个人中心查看' : '已取消收藏')
}

watch(() => route.params.id, load, { immediate: true })
</script>

<style scoped>
.product-detail-page {
  padding-bottom: 84px;
}

.detail-breadcrumb {
  margin: 26px 0 22px;
}

.detail-grid {
  display: grid;
  grid-template-columns: minmax(0, 0.95fr) minmax(0, 1.05fr);
  align-items: start;
  gap: 34px;
}

.product-visual {
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 24px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.product-visual :deep(.art-panel) {
  min-height: 420px;
}

.product-visual__caption {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 6px 14px;
  padding: 14px 18px;
  color: var(--muted);
  font-size: 11px;
}

.product-visual__caption span:first-child {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--pine-soft);
}

.product-info {
  min-width: 0;
  padding: 6px 0 0;
}

.product-info__top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.fav-btn {
  display: inline-grid;
  place-items: center;
  width: 37px;
  height: 37px;
  border: 1px solid var(--line);
  border-radius: 50%;
  background: var(--paper);
  color: var(--muted);
  transition: color 0.2s ease, border-color 0.2s ease, background 0.2s ease;
}

.fav-btn:hover,
.fav-btn.active {
  border-color: rgba(217, 120, 88, 0.35);
  background: var(--coral-soft);
  color: var(--coral-deep);
}

.product-info h1 {
  font-size: clamp(28px, 3.8vw, 40px);
  line-height: 1.35;
}

.product-info__subtitle {
  margin-top: 8px;
  color: var(--muted);
  font-size: 15px;
  line-height: 1.75;
}

.product-price-box {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 8px 13px;
  margin: 20px 0 18px;
  padding: 16px 18px;
  border-radius: 16px;
  background: linear-gradient(135deg, #fbf0e7, #fbf6ec);
}

.product-price-box .price strong {
  font-size: 37px;
}

.product-price-box > del {
  color: var(--faint);
  font-size: 13px;
}

.product-price-box__sales {
  margin-left: auto;
  color: var(--muted);
  font-size: 12px;
}

.product-facts {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 20px;
  padding-bottom: 18px;
  border-bottom: 1px dashed var(--line-strong);
}

.product-facts span {
  display: block;
  margin-bottom: 2px;
  color: var(--faint);
  font-size: 11px;
}

.product-facts strong {
  display: block;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
  line-height: 1.6;
}

.product-facts .low {
  color: var(--coral-deep);
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin: 16px 0 19px;
}

.purchase-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 13px 15px;
  border: 1px solid var(--line);
  border-radius: 13px;
  background: #fcfaf5;
}

.purchase-qty {
  display: flex;
  align-items: center;
  gap: 13px;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
}

.purchase-total {
  display: flex;
  align-items: baseline;
  gap: 7px;
  color: var(--muted);
  font-size: 11px;
}

.purchase-total strong {
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 23px;
  font-weight: 600;
}

.purchase-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-top: 14px;
}

.purchase-actions .btn {
  width: 100%;
}

.purchase-actions .btn:disabled {
  opacity: 0.5;
}

.sold-note {
  margin-top: 10px;
  color: var(--coral-deep);
  font-size: 12px;
}

.product-guarantees {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 18px;
  margin-top: 17px;
  color: var(--muted);
  font-size: 11px;
}

.product-guarantees span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.product-guarantees svg {
  color: var(--pine-soft);
}

.product-content-grid {
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  gap: 18px;
  margin-top: 28px;
}

.info-card {
  padding: 26px 28px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.info-card h2 {
  margin: 8px 0 15px;
  font-size: 23px;
}

.product-description {
  color: var(--ink-2);
  font-size: 14px;
  line-height: 2;
}

.notice-box {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin-top: 17px;
  padding: 13px 14px;
  border-radius: 11px;
  background: var(--gold-soft);
  color: #806437;
}

.notice-box svg {
  flex-shrink: 0;
  margin-top: 2px;
}

.notice-box p {
  font-size: 12px;
  line-height: 1.75;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.notice-list li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.75;
}

.notice-list svg {
  flex-shrink: 0;
  margin-top: 3px;
  color: var(--pine-soft);
}

.related-block {
  padding-top: 50px;
}

.related-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 900px) {
  .detail-grid {
    gap: 22px;
  }

  .product-visual :deep(.art-panel) {
    min-height: 360px;
  }

  .related-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 760px) {
  .detail-grid,
  .product-content-grid {
    grid-template-columns: 1fr;
  }

  .product-visual :deep(.art-panel) {
    min-height: 260px;
  }
}

@media (max-width: 560px) {
  .product-detail-page {
    padding-bottom: 52px;
  }

  .info-card {
    padding: 20px 17px;
  }

  .product-facts {
    grid-template-columns: 1fr;
  }

  .purchase-actions {
    grid-template-columns: 1fr;
  }

  .related-grid {
    gap: 12px;
  }
}
</style>
