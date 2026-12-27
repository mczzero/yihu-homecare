<template>
  <div class="page orders-page">
    <section class="page-hero orders-hero">
      <div class="container orders-hero__inner">
        <div>
          <div class="breadcrumb">
            <router-link to="/">首页</router-link><span class="sep">/</span><span>我的订单</span>
          </div>
          <span class="eyebrow">MY ORDERS</span>
          <h1>每一次照护，都有迹可循</h1>
          <p>在这里查看服务预约、商品订单、服务记录与售后进度。</p>
        </div>
        <div class="orders-hero__actions">
          <router-link to="/services" class="btn btn-outline btn-sm">预约新服务</router-link>
          <router-link to="/account/profile" class="btn btn-ghost btn-sm"><UserRound :size="15" /> 个人中心</router-link>
        </div>
      </div>
    </section>

    <div class="container">
      <div class="order-tabs" role="tablist" aria-label="订单状态筛选">
        <button v-for="tab in tabs" :key="tab.key" type="button" class="order-tab" :class="{ active: activeTab === tab.key }" @click="activeTab = tab.key">
          {{ tab.label }}
          <em v-if="tabCount(tab.key) > 0">{{ tabCount(tab.key) }}</em>
        </button>
      </div>

      <div v-if="loading" class="order-list">
        <div v-for="n in 3" :key="n" class="skeleton order-skeleton"></div>
      </div>

      <EmptyState v-else-if="filteredOrders.length === 0" :title="activeTab === 'ALL' ? '还没有订单' : '这个状态下暂时没有订单'" description="预约一项专业上门服务，或者为家里挑选一些实用的居家康护好物。">
        <template #action>
          <div class="empty-actions">
            <router-link to="/services" class="btn btn-primary btn-sm">去预约服务</router-link>
            <router-link v-if="activeTab !== 'ALL'" to="/orders" class="btn btn-outline btn-sm" @click="activeTab = 'ALL'">查看全部订单</router-link>
          </div>
        </template>
      </EmptyState>

      <div v-else class="order-list">
        <article v-for="view in filteredOrders" :key="view.order.id" class="order-card">
          <header class="order-card__head">
            <div class="order-card__no">
              <span>订单号</span>
              <strong>{{ view.order.orderNo }}</strong>
              <small>{{ formatDateTime(view.order.createdAt) }}</small>
            </div>
            <StatusBadge :status="view.order.status" :order-type="view.order.orderType" />
          </header>

          <div class="order-card__body">
            <div class="order-card__items">
              <div class="order-card__thumbs">
                <router-link
                  v-for="item in view.items.slice(0, 3)"
                  :key="item.id"
                  :to="itemLink(item)"
                  class="order-thumb"
                >
                  <ArtPanel :cover-key="item.coverKey" size="sm" />
                </router-link>
                <span v-if="view.items.length > 3" class="order-thumb order-thumb--more">+{{ view.items.length - 3 }}</span>
              </div>
              <div class="order-card__summary">
                <h3>{{ view.items[0]?.name || '康护订单' }}<span v-if="view.items.length > 1"> 等 {{ view.items.length }} 项</span></h3>
                <p v-if="view.order.appointmentDate">
                  <CalendarDays :size="13" /> {{ formatDateFull(view.order.appointmentDate) }} {{ weekdayCN(view.order.appointmentDate) }} · {{ view.order.appointmentTime }}
                </p>
                <p v-else>
                  <Truck :size="13" /> 实物商品订单 · 等待安排发货
                </p>
                <p v-if="view.order.caregiverName" class="order-card__caregiver">
                  <UserCheck :size="13" /> 服务者：{{ view.order.caregiverName }}
                </p>
              </div>
            </div>

            <div class="order-card__amount">
              <span>实付金额</span>
              <strong>{{ money(view.order.payableAmount) }}</strong>
              <small v-if="view.order.paidMethod">{{ payMethodLabel(view.order.paidMethod) }}</small>
              <small v-else>尚未支付</small>
            </div>

            <div class="order-card__actions">
              <router-link :to="`/orders/${view.order.id}`" class="btn btn-outline btn-sm">查看详情</router-link>
              <router-link v-if="view.order.status === 'PENDING_PAYMENT'" :to="`/orders/${view.order.id}?pay=1`" class="btn btn-coral btn-sm">去支付</router-link>
              <router-link v-if="view.order.status === 'COMPLETED' && view.order.reviewed === 0" :to="`/orders/${view.order.id}?review=1`" class="btn btn-primary btn-sm">评价服务</router-link>
              <router-link v-if="view.order.status === 'IN_SERVICE'" :to="`/orders/${view.order.id}`" class="btn btn-primary btn-sm">确认服务进度</router-link>
            </div>
          </div>

          <div v-if="view.order.status === 'REFUNDING'" class="order-card__notice">
            <Info :size="14" /> 退款申请已提交，平台正在审核：{{ view.order.refundReason }}
          </div>
          <div v-else-if="view.order.status === 'REFUNDED'" class="order-card__notice">
            <CircleCheck :size="14" /> 退款已完成，款项将按原支付方式退回。
          </div>
        </article>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { CircleCheck, CalendarDays, Info, Truck, UserCheck, UserRound } from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { OrderItem, OrderStatus, OrderView } from '@/types'
import { formatDateFull, formatDateTime, money, payMethodLabel, weekdayCN } from '@/utils/format'

const loading = ref(true)
const orders = ref<OrderView[]>([])
const activeTab = ref('ALL')

const tabs: { key: string; label: string; statuses?: OrderStatus[] }[] = [
  { key: 'ALL', label: '全部订单' },
  { key: 'PENDING_PAYMENT', label: '待支付', statuses: ['PENDING_PAYMENT'] },
  { key: 'PROCESSING', label: '进行中', statuses: ['PAID', 'ASSIGNED', 'IN_SERVICE'] },
  { key: 'COMPLETED', label: '已完成', statuses: ['COMPLETED'] },
  { key: 'REFUND', label: '退款 / 售后', statuses: ['REFUNDING', 'REFUNDED'] },
  { key: 'CANCELLED', label: '已取消', statuses: ['CANCELLED'] },
]

const filteredOrders = computed(() => {
  const tab = tabs.find((t) => t.key === activeTab.value)
  if (!tab?.statuses) return orders.value
  return orders.value.filter((view) => tab.statuses!.includes(view.order.status))
})

function tabCount(key: string): number {
  const tab = tabs.find((t) => t.key === key)
  if (!tab?.statuses) return 0
  return orders.value.filter((view) => tab.statuses!.includes(view.order.status)).length
}

function itemLink(item: OrderItem) {
  if (item.itemType === 'SERVICE') return `/services/${item.itemId}`
  if (item.itemType === 'PRODUCT') return `/store/${item.itemId}`
  return `/packages/${item.itemId}`
}

onMounted(async () => {
  try {
    orders.value = await api.get<OrderView[]>('/trade/orders')
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.orders-hero {
  background:
    radial-gradient(circle at 84% 18%, rgba(224, 238, 229, 0.92), transparent 31%),
    var(--cream);
}

.orders-hero__inner {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 24px;
}

.orders-hero__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  flex-shrink: 0;
}

.order-tabs {
  display: flex;
  align-items: center;
  gap: 5px;
  overflow-x: auto;
  padding: 6px;
  margin-bottom: 22px;
  border: 1px solid var(--line);
  border-radius: 15px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.order-tab {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  flex-shrink: 0;
  padding: 9px 16px;
  border: none;
  border-radius: 10px;
  background: transparent;
  color: var(--muted);
  font-size: 13px;
  font-weight: 500;
  transition: background 0.2s ease, color 0.2s ease;
}

.order-tab:hover {
  color: var(--pine);
  background: var(--mint-2);
}

.order-tab.active {
  background: var(--pine);
  color: #fffaf1;
  font-weight: 600;
}

.order-tab em {
  display: inline-grid;
  place-items: center;
  min-width: 17px;
  height: 17px;
  padding: 0 4px;
  border-radius: 999px;
  background: var(--coral-soft);
  color: var(--coral-deep);
  font-size: 10px;
  font-style: normal;
  font-weight: 600;
  line-height: 1;
}

.order-tab.active em {
  background: rgba(255, 250, 241, 0.18);
  color: #fffaf1;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.order-skeleton {
  height: 198px;
  border-radius: 20px;
}

.order-card {
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.order-card:hover {
  border-color: var(--line-strong);
  box-shadow: 0 12px 32px rgba(23, 64, 57, 0.075);
}

.order-card__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 12px 19px;
  border-bottom: 1px solid var(--line);
  background: #f9f7f1;
}

.order-card__no {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 4px 9px;
  font-size: 11px;
  line-height: 1.6;
}

.order-card__no span {
  color: var(--faint);
}

.order-card__no strong {
  color: var(--ink-2);
  font-size: 11px;
  letter-spacing: 0.02em;
}

.order-card__no small {
  color: var(--faint);
  font-size: 10px;
}

.order-card__body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 132px 152px;
  align-items: center;
  gap: 18px;
  padding: 18px 19px;
}

.order-card__items {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
}

.order-card__thumbs {
  display: flex;
  flex-shrink: 0;
}

.order-thumb {
  width: 70px;
  height: 64px;
  overflow: hidden;
  border: 2px solid var(--paper);
  border-radius: 12px;
  box-shadow: 0 3px 10px rgba(23, 64, 57, 0.08);
}

.order-thumb + .order-thumb {
  margin-left: -16px;
}

.order-thumb :deep(.art-panel) {
  min-height: 100%;
}

.order-thumb--more {
  display: inline-grid;
  place-items: center;
  background: var(--mint);
  color: var(--pine);
  font-size: 12px;
  font-weight: 600;
}

.order-card__summary {
  min-width: 0;
}

.order-card__summary h3 {
  color: var(--ink);
  font-size: 18px;
  line-height: 1.45;
  letter-spacing: 0;
}

.order-card__summary h3 span {
  color: var(--muted);
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 400;
}

.order-card__summary p {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin-top: 5px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.65;
}

.order-card__summary p svg {
  flex-shrink: 0;
  margin-top: 2px;
  color: var(--pine-soft);
}

.order-card__summary .order-card__caregiver {
  color: var(--pine-soft);
}

.order-card__amount {
  text-align: right;
}

.order-card__amount span {
  display: block;
  color: var(--faint);
  font-size: 10px;
}

.order-card__amount strong {
  display: block;
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 600;
  line-height: 1.4;
}

.order-card__amount small {
  display: block;
  color: var(--muted);
  font-size: 10px;
}

.order-card__actions {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.order-card__actions .btn {
  width: 100%;
}

.order-card__notice {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  padding: 10px 19px;
  border-top: 1px solid var(--line);
  background: #fbf7f0;
  color: #7b6239;
  font-size: 11px;
  line-height: 1.65;
}

.order-card__notice svg {
  flex-shrink: 0;
  margin-top: 2px;
}

.empty-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 8px;
}

@media (max-width: 980px) {
  .order-card__body {
    grid-template-columns: minmax(0, 1fr) 125px;
  }

  .order-card__actions {
    grid-column: 1 / -1;
    flex-direction: row;
    flex-wrap: wrap;
    justify-content: flex-end;
    padding-top: 12px;
    border-top: 1px dashed var(--line);
  }

  .order-card__actions .btn {
    width: auto;
  }
}

@media (max-width: 700px) {
  .orders-hero__inner {
    flex-direction: column;
    align-items: flex-start;
  }

  .order-card__body {
    grid-template-columns: 1fr;
    gap: 12px;
    padding: 15px;
  }

  .order-card__amount {
    display: flex;
    align-items: baseline;
    gap: 8px;
    text-align: left;
    padding-top: 12px;
    border-top: 1px dashed var(--line);
  }

  .order-card__amount strong {
    font-size: 21px;
  }

  .order-card__amount small {
    margin-left: auto;
  }

  .order-card__actions {
    justify-content: flex-start;
    padding-top: 0;
    border-top: none;
  }

  .order-card__head {
    padding: 11px 15px;
  }

  .order-card__summary h3 {
    font-size: 16px;
  }

  .order-thumb {
    width: 60px;
    height: 56px;
  }
}
</style>
