<template>
  <div class="admin-page">
    <div class="page-heading">
      <div>
        <span class="eyebrow">OPERATIONS OVERVIEW</span>
        <h1>经营总览</h1>
        <p>{{ todayText }} · 从服务预约到履约回访，一屏掌握平台运行情况。</p>
      </div>
      <button type="button" class="btn btn-outline btn-sm" :disabled="loading" @click="load"><RefreshCw :size="15" :class="{ spin: loading }" /> 刷新数据</button>
    </div>

    <div v-if="loading && !dashboard" class="kpi-grid">
      <div v-for="n in 4" :key="n" class="skeleton" style="height: 138px; border-radius: 20px"></div>
    </div>

    <template v-else-if="dashboard">
      <div class="alert-strip">
        <div class="alert-strip__left">
          <span class="alert-strip__dot"></span>
          <strong>今日待办</strong>
          <router-link v-if="dashboard.summary.pendingDispatch > 0" to="/admin/orders?status=PAID">
            {{ dashboard.summary.pendingDispatch }} 笔订单待派单 <ArrowUpRight :size="14" />
          </router-link>
          <span v-else class="muted">暂无待派单</span>
          <i></i>
          <router-link v-if="dashboard.summary.pendingRefund > 0" to="/admin/orders?status=REFUNDING">
            {{ dashboard.summary.pendingRefund }} 笔退款待审核 <ArrowUpRight :size="14" />
          </router-link>
          <span v-else class="muted">暂无待审核退款</span>
        </div>
        <span class="alert-strip__right">订单完成率 {{ dashboard.summary.completionRate }}%</span>
      </div>

      <div class="kpi-grid">
        <div class="kpi-card kpi-card--pine">
          <div class="kpi-card__top">
            <span class="kpi-card__icon"><Wallet :size="21" :stroke-width="1.7" /></span>
            <span class="kpi-card__label">累计实收金额</span>
          </div>
          <strong class="kpi-card__value">{{ money(dashboard.summary.totalRevenue) }}</strong>
          <div class="kpi-card__foot">今日实收 <b>{{ money(dashboard.summary.todayRevenue) }}</b></div>
        </div>
        <div class="kpi-card">
          <div class="kpi-card__top">
            <span class="kpi-card__icon kpi-icon--blue"><ClipboardList :size="21" :stroke-width="1.7" /></span>
            <span class="kpi-card__label">累计订单</span>
          </div>
          <strong class="kpi-card__value">{{ dashboard.summary.totalOrders }}<small> 笔</small></strong>
          <div class="kpi-card__foot">今日新增 <b>{{ dashboard.summary.todayOrders }}</b> 笔 · 已完成 <b>{{ dashboard.summary.completedOrders }}</b> 笔</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-card__top">
            <span class="kpi-card__icon kpi-icon--coral"><HeartPulse :size="21" :stroke-width="1.7" /></span>
            <span class="kpi-card__label">今日服务安排</span>
          </div>
          <strong class="kpi-card__value">{{ dashboard.summary.todayAppointments }}<small> 项</small></strong>
          <div class="kpi-card__foot">当前服务中 <b>{{ dashboard.summary.inService }}</b> 项 · 有 <b>{{ dashboard.summary.lowStockCount }}</b> 件商品库存偏低</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-card__top">
            <span class="kpi-card__icon kpi-icon--gold"><UsersRound :size="21" :stroke-width="1.7" /></span>
            <span class="kpi-card__label">平台注册客户</span>
          </div>
          <strong class="kpi-card__value">{{ dashboard.summary.customerCount }}<small> 位</small></strong>
          <div class="kpi-card__foot">本月新增 <b>{{ dashboard.summary.newCustomersThisMonth }}</b> 位客户</div>
        </div>
      </div>

      <div class="chart-grid">
        <section class="panel panel-pad trend-panel">
          <div class="panel-title-row">
            <div>
              <span class="eyebrow">REVENUE TREND</span>
              <h3>近 14 天实收趋势</h3>
            </div>
            <span class="chart-unit">单位：元</span>
          </div>
          <div class="trend-chart">
            <div class="trend-chart__yaxis">
              <span>{{ shortMoney(trendMax) }}</span>
              <span>{{ shortMoney(trendMax / 2) }}</span>
              <span>0</span>
            </div>
            <div class="trend-chart__plot">
              <div class="trend-chart__gridline line-1"></div>
              <div class="trend-chart__gridline line-2"></div>
              <div class="trend-chart__bars">
                <div v-for="(point, index) in dashboard.trend" :key="point.date" class="trend-bar-wrap" :title="`${point.date}：${money(point.revenue)} · ${point.orders} 笔`">
                  <div class="trend-bar-track">
                    <div class="trend-bar" :class="{ today: index === dashboard.trend.length - 1 }" :style="{ height: barHeight(point.revenue) }">
                      <span v-if="index === dashboard.trend.length - 1 && point.revenue > 0" class="trend-bar__tip">{{ money(point.revenue) }}</span>
                    </div>
                  </div>
                  <span class="trend-bar__label">{{ index % 2 === 0 || index === dashboard.trend.length - 1 ? point.date : '' }}</span>
                </div>
              </div>
            </div>
          </div>
          <div class="trend-foot">
            <span><TrendingUp :size="15" /> 近 14 天共 {{ trendOrders }} 笔有效订单</span>
            <span>已完成订单平均每笔 {{ avgOrderValue }}</span>
          </div>
        </section>

        <section class="panel panel-pad status-panel">
          <div class="panel-title-row">
            <div>
              <span class="eyebrow">ORDER STATUS</span>
              <h3>订单状态分布</h3>
            </div>
          </div>
          <div class="donut-wrap">
            <div class="donut" :style="donutStyle">
              <div class="donut__hole">
                <strong>{{ dashboard.summary.totalOrders }}</strong>
                <span>全部订单</span>
              </div>
            </div>
            <ul class="donut-legend">
              <li v-for="item in statusLegend" :key="item.key">
                <span class="dot" :style="{ background: item.color }"></span>
                <span>{{ item.label }}</span>
                <strong>{{ item.count }}</strong>
              </li>
            </ul>
          </div>
        </section>
      </div>

      <div class="lower-grid">
        <section class="panel panel-pad staff-panel">
          <div class="panel-title-row">
            <div>
              <span class="eyebrow">TEAM PERFORMANCE</span>
              <h3>服务者履约排行</h3>
            </div>
            <router-link to="/admin/caregivers" class="text-link">管理团队 <ChevronRight :size="14" /></router-link>
          </div>
          <div v-if="dashboard.staff.length > 0" class="staff-list">
            <div v-for="(person, index) in dashboard.staff" :key="person.id" class="staff-row">
              <span class="staff-row__rank" :class="{ top: index < 3 }">0{{ index + 1 }}</span>
              <span class="staff-row__avatar" :style="{ background: person.avatarColor || '#DCEBE4' }">{{ person.name.slice(0, 1) }}</span>
              <div class="staff-row__who">
                <strong>{{ person.name }}</strong>
                <small>{{ person.title }}</small>
              </div>
              <div class="staff-row__metric"><span>已完成</span><strong>{{ person.completedOrders }} 单</strong></div>
              <div class="staff-row__metric"><span>服务金额</span><strong>{{ money(person.revenue) }}</strong></div>
              <div class="staff-row__rating"><Star :size="13" fill="currentColor" /> {{ Number(person.rating || 0).toFixed(1) }}</div>
            </div>
          </div>
          <p v-else class="panel-empty">还没有服务者履约数据</p>
        </section>

        <section class="panel panel-pad stock-panel">
          <div class="panel-title-row">
            <div>
              <span class="eyebrow">STOCK WATCH</span>
              <h3>库存提醒</h3>
            </div>
            <router-link to="/admin/products" class="text-link">商品管理 <ChevronRight :size="14" /></router-link>
          </div>
          <div v-if="dashboard.lowStock.length > 0" class="stock-list">
            <div v-for="product in dashboard.lowStock" :key="product.id" class="stock-row">
              <span class="stock-row__icon"><PackageSearch :size="18" /></span>
              <div class="stock-row__name">
                <strong>{{ product.name }}</strong>
                <small>{{ product.categoryName }} · {{ money(product.price) }}/{{ product.unit }}</small>
              </div>
              <span class="stock-row__count" :class="{ empty: product.stock === 0 }">{{ product.stock === 0 ? '已售罄' : `仅剩 ${product.stock}` }}</span>
            </div>
          </div>
          <p v-else class="panel-empty">当前没有库存偏低的商品</p>
        </section>
      </div>

      <section class="table-panel">
        <div class="table-panel__head">
          <div>
            <span class="eyebrow">LATEST ORDERS</span>
            <div class="table-title">最新订单</div>
          </div>
          <router-link to="/admin/orders" class="text-link">查看全部订单 <ArrowRight :size="14" /></router-link>
        </div>
        <el-table :data="dashboard.recentOrders" style="width: 100%">
          <el-table-column label="订单号" min-width="160">
            <template #default="{ row }">
              <router-link :to="`/admin/orders/${row.order.id}`" class="order-no-link">{{ row.order.orderNo }}</router-link>
              <div class="admin-cell-sub">{{ formatDateTime(row.order.createdAt) }}</div>
            </template>
          </el-table-column>
          <el-table-column label="客户 / 服务对象" min-width="135">
            <template #default="{ row }">
              <div class="admin-cell-main">{{ row.order.userName }}</div>
              <div class="admin-cell-sub">{{ row.order.patientName || '—' }}</div>
            </template>
          </el-table-column>
          <el-table-column label="项目" min-width="220">
            <template #default="{ row }">
              <div class="admin-cell-main line-clamp-1">{{ row.items[0]?.name || '—' }}</div>
              <div class="admin-cell-sub">共 {{ row.items.length }} 项 · {{ itemTypeLabel(row.items[0]?.itemType || 'SERVICE') }}</div>
            </template>
          </el-table-column>
          <el-table-column label="预约 / 上门" min-width="135">
            <template #default="{ row }">
              <template v-if="row.order.appointmentDate">
                <div class="admin-cell-main">{{ formatDateShort(row.order.appointmentDate) }} {{ weekdayCN(row.order.appointmentDate) }}</div>
                <div class="admin-cell-sub">{{ row.order.appointmentTime }}</div>
              </template>
              <span v-else class="admin-cell-sub">商品订单</span>
            </template>
          </el-table-column>
          <el-table-column label="金额" min-width="100" align="right">
            <template #default="{ row }"><strong class="amount-cell">{{ money(row.order.payableAmount) }}</strong></template>
          </el-table-column>
          <el-table-column label="状态" min-width="102" align="center">
            <template #default="{ row }"><StatusBadge :status="row.order.status" :order-type="row.order.orderType" /></template>
          </el-table-column>
          <el-table-column label="操作" width="84" align="center">
            <template #default="{ row }"><router-link :to="`/admin/orders/${row.order.id}`" class="text-link">详情</router-link></template>
          </el-table-column>
        </el-table>
      </section>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import {
  ArrowRight,
  ArrowUpRight,
  ChevronRight,
  ClipboardList,
  HeartPulse,
  PackageSearch,
  RefreshCw,
  Star,
  TrendingUp,
  UsersRound,
  Wallet,
} from 'lucide-vue-next'
import StatusBadge from '@/components/StatusBadge.vue'
import { api } from '@/api/http'
import type { DashboardView } from '@/types'
import { formatDateShort, formatDateTime, itemTypeLabel, money, weekdayCN } from '@/utils/format'

const loading = ref(true)
const dashboard = ref<DashboardView | null>(null)

const todayText = new Intl.DateTimeFormat('zh-CN', { dateStyle: 'full', timeZone: 'Asia/Shanghai' }).format(new Date())

const statusColors: Record<string, string> = {
  PENDING_PAYMENT: '#d8ab65',
  PAID: '#6b95ab',
  ASSIGNED: '#8a7aa5',
  IN_SERVICE: '#4b8b70',
  COMPLETED: '#8ca59a',
  CANCELLED: '#b9bdb6',
  REFUNDING: '#d98a6e',
  REFUNDED: '#c7b9a9',
}
const statusLabels: Record<string, string> = {
  PENDING_PAYMENT: '待支付', PAID: '待派单', ASSIGNED: '待服务', IN_SERVICE: '服务中',
  COMPLETED: '已完成', CANCELLED: '已取消', REFUNDING: '退款审核中', REFUNDED: '已退款',
}

const trendMax = computed(() => {
  const max = Math.max(...(dashboard.value?.trend.map((p) => Number(p.revenue)) || [0]), 1)
  return Math.ceil(max / 100) * 100
})
const trendOrders = computed(() => (dashboard.value?.trend || []).reduce((sum, p) => sum + p.orders, 0))
const avgOrderValue = computed(() => {
  const count = dashboard.value?.summary.completedOrders || 0
  return count > 0 ? money(Number(dashboard.value?.summary.totalRevenue || 0) / count) : '¥0'
})

const statusLegend = computed(() => {
  const counts = new Map<string, number>()
  ;(dashboard.value?.statuses || []).forEach((item) => counts.set(item.status, item.count))
  return Object.keys(statusColors)
    .map((key) => ({ key, label: statusLabels[key], color: statusColors[key], count: counts.get(key) || 0 }))
    .filter((item) => item.count > 0)
})

const donutStyle = computed(() => {
  const total = statusLegend.value.reduce((sum, item) => sum + item.count, 0)
  if (total === 0) return { background: 'conic-gradient(#e6e8e1 0 100%)' }
  let cursor = 0
  const parts: string[] = []
  for (const item of statusLegend.value) {
    const start = (cursor / total) * 100
    cursor += item.count
    parts.push(`${item.color} ${start}% ${(cursor / total) * 100}%`)
  }
  return { background: `conic-gradient(${parts.join(', ')})` }
})

function barHeight(value: number) {
  const ratio = Number(value) / trendMax.value
  return `${Math.max(3, Math.round(ratio * 100))}%`
}

function shortMoney(value: number) {
  if (value >= 10000) return `${(value / 10000).toFixed(1)}w`
  if (value >= 1000) return `${(value / 1000).toFixed(1)}k`
  return String(Math.round(value))
}

async function load() {
  loading.value = true
  try {
    dashboard.value = await api.get<DashboardView>('/admin/dashboard')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.alert-strip {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px 18px;
  flex-wrap: wrap;
  padding: 12px 17px;
  border: 1px solid rgba(23, 64, 57, 0.1);
  border-radius: 14px;
  background: #eaf2eb;
  color: var(--ink-2);
  font-size: 12px;
}

.alert-strip__left {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 7px 10px;
}

.alert-strip__dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--coral);
  box-shadow: 0 0 0 4px rgba(217, 120, 88, 0.15);
}

.alert-strip__left a {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  color: var(--coral-deep);
  font-weight: 600;
}

.alert-strip__left i {
  width: 1px;
  height: 11px;
  background: rgba(23, 64, 57, 0.17);
}

.alert-strip .muted {
  color: var(--muted);
}

.alert-strip__right {
  color: var(--pine-soft);
  font-weight: 600;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.kpi-card {
  padding: 18px 19px 16px;
  border: 1px solid var(--line);
  border-radius: 19px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.kpi-card--pine {
  color: #fffaf1;
  border-color: transparent;
  background:
    radial-gradient(circle at 100% 0%, rgba(99, 146, 127, 0.46), transparent 40%),
    linear-gradient(140deg, #1e574c, #154039);
  box-shadow: 0 14px 30px rgba(23, 64, 57, 0.19);
}

.kpi-card__top {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 13px;
}

.kpi-card__icon {
  display: inline-grid;
  place-items: center;
  width: 35px;
  height: 35px;
  border-radius: 10px;
  background: rgba(255, 250, 241, 0.12);
  color: #f5dfbd;
}

.kpi-icon--blue { background: #e6eff3; color: #38677b; }
.kpi-icon--coral { background: var(--coral-soft); color: var(--coral-deep); }
.kpi-icon--gold { background: var(--gold-soft); color: #876735; }

.kpi-card__label {
  color: var(--muted);
  font-size: 12px;
}

.kpi-card--pine .kpi-card__label {
  color: rgba(255, 250, 241, 0.7);
}

.kpi-card__value {
  display: block;
  color: var(--ink);
  font-family: var(--font-display);
  font-size: clamp(27px, 3vw, 35px);
  font-weight: 600;
  line-height: 1.3;
  letter-spacing: -0.01em;
}

.kpi-card--pine .kpi-card__value {
  color: #fffaf1;
}

.kpi-card__value small {
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 400;
  color: var(--muted);
}

.kpi-card__foot {
  margin-top: 11px;
  padding-top: 10px;
  border-top: 1px solid var(--line);
  color: var(--muted);
  font-size: 11px;
  line-height: 1.6;
}

.kpi-card__foot b {
  color: var(--ink-2);
  font-weight: 600;
}

.kpi-card--pine .kpi-card__foot {
  border-color: rgba(255, 250, 241, 0.13);
  color: rgba(255, 250, 241, 0.6);
}

.kpi-card--pine .kpi-card__foot b {
  color: #fffaf1;
}

.chart-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.6fr) minmax(280px, 0.8fr);
  gap: 16px;
}

.chart-unit {
  color: var(--faint);
  font-size: 11px;
}

.trend-chart {
  display: flex;
  height: 230px;
  gap: 9px;
  padding-top: 4px;
}

.trend-chart__yaxis {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  width: 37px;
  flex-shrink: 0;
  padding-bottom: 25px;
  color: var(--faint);
  font-size: 10px;
  text-align: right;
  line-height: 1;
}

.trend-chart__plot {
  position: relative;
  flex: 1;
  min-width: 0;
}

.trend-chart__gridline {
  position: absolute;
  left: 0;
  right: 0;
  height: 1px;
  background: repeating-linear-gradient(90deg, var(--line) 0 4px, transparent 4px 8px);
}

.trend-chart__gridline.line-1 { top: 0; }
.trend-chart__gridline.line-2 { top: calc((100% - 25px) / 2); }

.trend-chart__bars {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: stretch;
  gap: 5px;
  height: 100%;
}

.trend-bar-wrap {
  display: flex;
  flex: 1;
  flex-direction: column;
  align-items: center;
  gap: 7px;
  min-width: 0;
}

.trend-bar-track {
  display: flex;
  align-items: flex-end;
  flex: 1;
  width: 100%;
  max-width: 30px;
}

.trend-bar {
  position: relative;
  width: 100%;
  border-radius: 5px 5px 2px 2px;
  background: linear-gradient(to top, #c3d7cb, #8fb1a0);
  transition: height 0.4s ease;
}

.trend-bar.today {
  background: linear-gradient(to top, #d68564, #df9c7b);
}

.trend-bar__tip {
  position: absolute;
  left: 50%;
  top: -22px;
  padding: 2px 5px;
  border-radius: 5px;
  background: var(--ink);
  color: #fffaf1;
  font-family: var(--font-sans);
  font-size: 9px;
  white-space: nowrap;
  transform: translateX(-50%);
}

.trend-bar__label {
  height: 16px;
  color: var(--faint);
  font-size: 9px;
  white-space: nowrap;
  line-height: 16px;
}

.trend-foot {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 5px 15px;
  margin-top: 14px;
  padding-top: 13px;
  border-top: 1px solid var(--line);
  color: var(--muted);
  font-size: 11px;
}

.trend-foot span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.trend-foot svg {
  color: var(--coral);
}

.donut-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 26px;
  min-height: 245px;
}

.donut {
  position: relative;
  display: grid;
  place-items: center;
  width: 156px;
  height: 156px;
  flex-shrink: 0;
  border-radius: 50%;
  transform: rotate(-35deg);
}

.donut__hole {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 104px;
  height: 104px;
  border-radius: 50%;
  background: var(--paper);
  transform: rotate(35deg);
}

.donut__hole strong {
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 31px;
  font-weight: 600;
  line-height: 1.2;
}

.donut__hole span {
  color: var(--muted);
  font-size: 10px;
}

.donut-legend {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 112px;
}

.donut-legend li {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--muted);
  font-size: 11px;
}

.donut-legend .dot {
  width: 7px;
  height: 7px;
  flex-shrink: 0;
  border-radius: 50%;
}

.donut-legend strong {
  margin-left: auto;
  color: var(--ink-2);
  font-weight: 600;
}

.lower-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(280px, 0.75fr);
  gap: 16px;
}

.staff-list,
.stock-list {
  display: flex;
  flex-direction: column;
}

.staff-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 0;
}

.staff-row + .staff-row {
  border-top: 1px solid var(--line);
}

.staff-row__rank {
  width: 23px;
  flex-shrink: 0;
  color: var(--faint);
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
}

.staff-row__rank.top {
  color: var(--coral-deep);
}

.staff-row__avatar {
  display: inline-grid;
  place-items: center;
  width: 35px;
  height: 35px;
  flex-shrink: 0;
  border-radius: 50%;
  color: var(--pine-deep);
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
}

.staff-row__who {
  min-width: 95px;
  flex: 1;
}

.staff-row__who strong {
  display: block;
  color: var(--ink);
  font-size: 12px;
  line-height: 1.5;
}

.staff-row__who small {
  display: block;
  overflow: hidden;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.5;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.staff-row__metric {
  min-width: 66px;
  text-align: right;
}

.staff-row__metric span {
  display: block;
  color: var(--faint);
  font-size: 9px;
}

.staff-row__metric strong {
  display: block;
  color: var(--ink-2);
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
}

.staff-row__rating {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  width: 42px;
  flex-shrink: 0;
  justify-content: flex-end;
  color: #9a7439;
  font-family: var(--font-display);
  font-size: 12px;
  font-weight: 600;
}

.stock-row {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 11px 0;
}

.stock-row + .stock-row {
  border-top: 1px solid var(--line);
}

.stock-row__icon {
  display: inline-grid;
  place-items: center;
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  border-radius: 10px;
  background: var(--gold-soft);
  color: #8c6a36;
}

.stock-row__name {
  flex: 1;
  min-width: 0;
}

.stock-row__name strong {
  display: block;
  overflow: hidden;
  color: var(--ink);
  font-size: 12px;
  line-height: 1.5;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.stock-row__name small {
  display: block;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.5;
}

.stock-row__count {
  flex-shrink: 0;
  padding: 3px 7px;
  border-radius: 6px;
  background: var(--coral-soft);
  color: var(--coral-deep);
  font-size: 10px;
  font-weight: 600;
  white-space: nowrap;
}

.stock-row__count.empty {
  background: #e7e7e3;
  color: var(--muted);
}

.panel-empty {
  padding: 25px 0 8px;
  color: var(--muted);
  font-size: 12px;
  text-align: center;
}

.order-no-link {
  color: var(--pine);
  font-size: 12px;
  font-weight: 600;
}

.order-no-link:hover {
  color: var(--coral-deep);
}

.amount-cell {
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 15px;
  font-weight: 600;
}

.table-panel :deep(.el-table__inner-wrapper::before) {
  display: none;
}

@media (max-width: 1180px) {
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 980px) {
  .chart-grid,
  .lower-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .kpi-grid {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .staff-row__metric:nth-of-type(2),
  .staff-row__rating {
    display: none;
  }

  .donut-wrap {
    gap: 18px;
  }

  .donut {
    width: 136px;
    height: 136px;
  }

  .donut__hole {
    width: 90px;
    height: 90px;
  }
}
</style>
