<template>
  <div class="page cart-page">
    <section class="page-hero cart-hero">
      <div class="container cart-hero__inner">
        <div>
          <div class="breadcrumb">
            <router-link to="/">首页</router-link><span class="sep">/</span><span>预约清单</span>
          </div>
          <span class="eyebrow">YOUR CARE LIST</span>
          <h1>把需要的服务，放在一起安排</h1>
          <p>康护服务、套餐与居家好物可以一起结算；服务类项目将在下一步选择上门时间。</p>
        </div>
        <div class="cart-hero__count">
          <ShoppingBag :size="21" :stroke-width="1.6" />
          <span>清单中共 <strong>{{ cartStore.cart.items.length }}</strong> 项</span>
        </div>
      </div>
    </section>

    <div class="container">
      <div v-if="cartStore.loading && cartStore.cart.items.length === 0" class="skeleton cart-skeleton"></div>
      <EmptyState v-else-if="cartStore.cart.items.length === 0" title="预约清单还是空的" description="从一项需要的康护服务开始，或为家里添置一些实用的居家好物。">
        <template #action>
          <div class="empty-actions">
            <router-link to="/services" class="btn btn-primary btn-sm">看看康护服务</router-link>
            <router-link to="/store" class="btn btn-outline btn-sm">逛逛健康商城</router-link>
          </div>
        </template>
      </EmptyState>

      <div v-else class="cart-layout">
        <div class="cart-list">
          <div class="cart-list__head">
            <label class="check-label">
              <input type="checkbox" :checked="allSelected" :indeterminate.prop="indeterminate" @change="toggleAll" />
              <span>全选可结算项目</span>
            </label>
            <button type="button" class="clear-btn" @click="clearCart"><Trash2 :size="14" /> 清空清单</button>
          </div>

          <article v-for="line in cartStore.cart.items" :key="line.id" class="cart-item" :class="{ invalid: !line.valid }">
            <label class="cart-item__check" :aria-label="`选择${line.name}`">
              <input type="checkbox" :disabled="!line.valid" :checked="selectedIds.includes(line.id)" @change="toggleItem(line.id)" />
            </label>
            <router-link :to="detailLink(line)" class="cart-item__art">
              <ArtPanel :cover-key="line.coverKey" size="sm" />
            </router-link>
            <div class="cart-item__info">
              <div class="cart-item__meta">
                <span class="pill pill-soft">{{ itemTypeLabel(line.itemType) }}</span>
                <span v-if="!line.valid" class="invalid-tip"><CircleAlert :size="13" /> 已下架或库存不足</span>
              </div>
              <router-link :to="detailLink(line)"><h3>{{ line.name }}</h3></router-link>
              <p class="line-clamp-2">{{ line.subtitle }}</p>
              <div class="cart-item__bottom">
                <span class="unit-price">{{ money(line.price) }}<small>/{{ line.unit }}</small></span>
                <QuantityStepper
                  :model-value="line.quantity"
                  :min="1"
                  :max="line.itemType === 'PRODUCT' && line.stock ? Math.max(1, Math.min(99, line.stock)) : 99"
                  :disabled="!line.valid || updatingId === line.id"
                  @update:model-value="(value) => changeQuantity(line, value)"
                />
                <span class="line-total">{{ money(line.subtotal) }}</span>
                <button type="button" class="remove-btn" :aria-label="`移除${line.name}`" @click="removeItem(line.id)"><X :size="17" /></button>
              </div>
            </div>
          </article>
        </div>

        <aside class="cart-summary">
          <div class="summary-card">
            <span class="eyebrow">ORDER SUMMARY</span>
            <h2>预约小结</h2>
            <div class="summary-row">
              <span>已选项目</span>
              <strong>{{ selectedCount }} 项</strong>
            </div>
            <div class="summary-row">
              <span>商品金额</span>
              <strong>{{ money(selectedTotal) }}</strong>
            </div>
            <div class="summary-row summary-row--note">
              <span>优惠</span>
              <span>以结算页为准</span>
            </div>
            <div class="summary-total">
              <span>合计</span>
              <strong>{{ money(selectedTotal) }}</strong>
            </div>
            <button type="button" class="btn btn-coral btn-lg btn-block" :disabled="selectedCount === 0" @click="goCheckout">
              去结算 <ArrowRight :size="17" />
            </button>
            <p class="summary-tip"><ShieldCheck :size="14" /> 下一步选择服务地址、上门时间与家庭成员健康档案</p>
          </div>
          <div class="summary-assurance">
            <div><ClipboardCheck :size="19" /><span><strong>服务项目</strong>由康护顾问确认细节</span></div>
            <div><BadgeCheck :size="19" /><span><strong>实物商品</strong>下单时实时锁定库存</span></div>
            <div><HeartHandshake :size="19" /><span><strong>售后有回应</strong>订单内可申请退款</span></div>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowRight, BadgeCheck, CircleAlert, ClipboardCheck, HeartHandshake, ShieldCheck, ShoppingBag, Trash2, X } from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import QuantityStepper from '@/components/QuantityStepper.vue'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { CartLine, CartView } from '@/types'
import { itemTypeLabel, money } from '@/utils/format'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const cartStore = useCartStore()
const selectedIds = ref<number[]>([])
const updatingId = ref<number | null>(null)
const initialized = ref(false)

const validItems = computed(() => cartStore.cart.items.filter((i) => i.valid))
const selectedItems = computed(() => validItems.value.filter((i) => selectedIds.value.includes(i.id)))
const selectedCount = computed(() => selectedItems.value.reduce((sum, i) => sum + i.quantity, 0))
const selectedTotal = computed(() => selectedItems.value.reduce((sum, i) => sum + Number(i.price) * i.quantity, 0))
const allSelected = computed(() => validItems.value.length > 0 && selectedItems.value.length === validItems.value.length)
const indeterminate = computed(() => selectedItems.value.length > 0 && selectedItems.value.length < validItems.value.length)

watch(
  () => cartStore.cart.items,
  (items) => {
    const validIds = items.filter((i) => i.valid).map((i) => i.id)
    if (!initialized.value) {
      selectedIds.value = [...validIds]
      initialized.value = true
    } else {
      selectedIds.value = selectedIds.value.filter((id) => validIds.includes(id))
      // 新加入的有效项目默认选中
      for (const id of validIds) {
        if (!selectedIds.value.includes(id)) selectedIds.value.push(id)
      }
    }
  },
  { immediate: true, deep: true },
)

function detailLink(line: CartLine) {
  if (line.itemType === 'SERVICE') return `/services/${line.itemId}`
  if (line.itemType === 'PRODUCT') return `/store/${line.itemId}`
  return `/packages/${line.itemId}`
}

function toggleAll(event: Event) {
  const checked = (event.target as HTMLInputElement).checked
  selectedIds.value = checked ? validItems.value.map((i) => i.id) : []
}

function toggleItem(id: number) {
  selectedIds.value = selectedIds.value.includes(id) ? selectedIds.value.filter((x) => x !== id) : [...selectedIds.value, id]
}

async function changeQuantity(line: CartLine, quantity: number) {
  if (updatingId.value === line.id) return
  updatingId.value = line.id
  try {
    const data = await api.put<CartView>(`/trade/cart/${line.id}`, { quantity })
    cartStore.setCart(data)
  } finally {
    updatingId.value = null
  }
}

async function removeItem(id: number) {
  const data = await api.delete<CartView>(`/trade/cart/${id}`)
  cartStore.setCart(data)
  ElMessage.success('已移出预约清单')
}

async function clearCart() {
  try {
    await ElMessageBox.confirm('清空后清单内的所有项目都会被移除，确定继续吗？', '清空预约清单', {
      confirmButtonText: '确认清空',
      cancelButtonText: '再想想',
      type: 'warning',
    })
    await api.delete('/trade/cart')
    cartStore.setCart({ items: [], totalQuantity: 0, totalAmount: 0 })
    ElMessage.success('预约清单已清空')
  } catch {
    // 用户取消
  }
}

function goCheckout() {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请先选择要结算的项目')
    return
  }
  router.push({ path: '/checkout', query: { cartIds: selectedItems.value.map((i) => i.id).join(',') } })
}

onMounted(async () => {
  initialized.value = false
  await cartStore.load()
})
</script>

<style scoped>
.cart-hero {
  background:
    radial-gradient(circle at 82% 16%, rgba(224, 238, 229, 0.9), transparent 31%),
    var(--cream);
}

.cart-hero__inner {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
}

.cart-hero__count {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
  padding: 10px 15px;
  border: 1px solid rgba(23, 64, 57, 0.1);
  border-radius: 12px;
  background: rgba(255, 253, 248, 0.66);
  color: var(--muted);
  font-size: 12px;
}

.cart-hero__count svg {
  color: var(--pine-soft);
}

.cart-hero__count strong {
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 19px;
  font-weight: 600;
}

.empty-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 9px;
}

.cart-skeleton {
  height: 440px;
  border-radius: 22px;
}

.cart-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  align-items: start;
  gap: 24px;
  padding-bottom: 30px;
}

.cart-list {
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.cart-list__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 15px 20px;
  border-bottom: 1px solid var(--line);
  background: #f8f5ee;
}

.check-label {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
}

input[type='checkbox'] {
  width: 16px;
  height: 16px;
  accent-color: var(--pine);
  cursor: pointer;
}

input[type='checkbox']:disabled {
  cursor: not-allowed;
  opacity: 0.4;
}

.clear-btn,
.remove-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  border: none;
  background: transparent;
  color: var(--muted);
  font-size: 12px;
  padding: 4px;
  transition: color 0.2s ease;
}

.clear-btn:hover,
.remove-btn:hover {
  color: var(--coral-deep);
}

.cart-item {
  display: flex;
  align-items: flex-start;
  gap: 13px;
  padding: 20px;
}

.cart-item + .cart-item {
  border-top: 1px solid var(--line);
}

.cart-item__check {
  display: inline-flex;
  align-items: center;
  height: 86px;
  flex-shrink: 0;
}

.cart-item__art {
  width: 104px;
  height: 86px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 13px;
}

.cart-item__art :deep(.art-panel) {
  min-height: 100%;
}

.cart-item__info {
  flex: 1;
  min-width: 0;
}

.cart-item__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-bottom: 5px;
}

.cart-item__meta .pill {
  padding: 2px 8px;
  font-size: 10px;
}

.invalid-tip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--coral-deep);
  font-size: 11px;
}

.cart-item h3 {
  color: var(--ink);
  font-size: 18px;
  line-height: 1.45;
  transition: color 0.2s ease;
}

.cart-item h3:hover {
  color: var(--coral-deep);
}

.cart-item__info > p {
  margin-top: 4px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.65;
}

.cart-item__bottom {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 9px 14px;
  margin-top: 11px;
}

.unit-price {
  color: var(--ink-2);
  font-size: 13px;
  font-weight: 600;
}

.unit-price small {
  margin-left: 2px;
  color: var(--faint);
  font-size: 10px;
  font-weight: 400;
}

.line-total {
  min-width: 64px;
  margin-left: auto;
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 19px;
  font-weight: 600;
  text-align: right;
}

.cart-item.invalid {
  background: #fbf7f3;
}

.cart-item.invalid .cart-item__art,
.cart-item.invalid .cart-item__info > *:not(.cart-item__meta) {
  opacity: 0.55;
}

.cart-summary {
  position: sticky;
  top: 96px;
}

.summary-card {
  padding: 22px 21px 20px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--paper);
  box-shadow: var(--shadow-md);
}

.summary-card h2 {
  margin: 7px 0 16px;
  font-size: 24px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 14px;
  padding: 7px 0;
  color: var(--muted);
  font-size: 12px;
}

.summary-row strong {
  color: var(--ink-2);
  font-weight: 600;
}

.summary-row--note {
  padding-bottom: 14px;
  border-bottom: 1px dashed var(--line-strong);
  color: var(--faint);
  font-size: 11px;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin: 15px 0 15px;
  color: var(--ink);
  font-size: 13px;
  font-weight: 600;
}

.summary-total strong {
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 31px;
  font-weight: 600;
}

.summary-tip {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  margin-top: 13px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.65;
}

.summary-tip svg {
  flex-shrink: 0;
  margin-top: 1px;
  color: var(--pine-soft);
}

.summary-assurance {
  display: flex;
  flex-direction: column;
  gap: 11px;
  margin-top: 14px;
  padding: 16px 17px;
  border-radius: 17px;
  background: #edf3ed;
  color: var(--pine-soft);
}

.summary-assurance div {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  font-size: 11px;
  line-height: 1.6;
}

.summary-assurance svg {
  flex-shrink: 0;
  margin-top: 1px;
}

.summary-assurance strong {
  display: block;
  color: var(--ink-2);
  font-weight: 600;
}

@media (max-width: 960px) {
  .cart-layout {
    grid-template-columns: 1fr;
  }

  .cart-summary {
    position: static;
  }
}

@media (max-width: 620px) {
  .cart-hero__inner {
    flex-direction: column;
    align-items: flex-start;
  }

  .cart-hero__count {
    display: none;
  }

  .cart-item {
    flex-wrap: wrap;
    gap: 10px;
    padding: 15px 13px;
  }

  .cart-item__check {
    height: auto;
    align-self: flex-start;
    margin-top: 26px;
  }

  .cart-item__art {
    width: 82px;
    height: 78px;
  }

  .cart-item__info {
    flex: 1 1 calc(100% - 125px);
  }

  .cart-item h3 {
    font-size: 16px;
  }

  .cart-item__info > p {
    display: none;
  }

  .cart-item__bottom {
    flex-basis: 100%;
    margin-top: 4px;
  }

  .unit-price {
    display: none;
  }

  .line-total {
    margin-left: auto;
  }
}
</style>
