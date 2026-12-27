<template>
  <div class="admin-page">
    <div class="page-heading">
      <div>
        <span class="eyebrow">ORDER MANAGEMENT</span>
        <h1>订单管理</h1>
        <p>查看全部服务预约与商品订单，处理派单、改派和退款审核。</p>
      </div>
    </div>

    <div class="table-panel">
      <div class="table-panel__head order-filter-head">
        <div class="toolbar">
          <el-input v-model="filters.keyword" class="order-search" clearable placeholder="搜索订单号、客户、联系人、服务对象" @keyup.enter="search">
            <template #prefix><Search :size="15" /></template>
          </el-input>
          <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 150px" @change="search">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <button type="button" class="btn btn-primary btn-sm" @click="search"><Search :size="14" /> 查询</button>
          <button type="button" class="btn btn-ghost btn-sm" @click="reset">重置</button>
        </div>
        <span class="table-count">共 {{ result.total }} 笔订单</span>
      </div>

      <div v-loading="loading">
        <el-table :data="result.records" style="width: 100%">
          <el-table-column label="订单号 / 下单时间" min-width="178">
            <template #default="{ row }">
              <router-link :to="`/admin/orders/${row.order.id}`" class="order-no-link">{{ row.order.orderNo }}</router-link>
              <div class="admin-cell-sub">{{ formatDateTime(row.order.createdAt) }}</div>
            </template>
          </el-table-column>
          <el-table-column label="客户 / 服务对象" min-width="130">
            <template #default="{ row }">
              <div class="admin-cell-main">{{ row.order.userName }}</div>
              <div class="admin-cell-sub">{{ row.order.patientName || '—' }}</div>
            </template>
          </el-table-column>
          <el-table-column label="订单项目" min-width="220">
            <template #default="{ row }">
              <div class="admin-cell-main line-clamp-1">{{ row.items[0]?.name || '—' }}</div>
              <div class="admin-cell-sub">共 {{ row.items.length }} 项 · {{ typeText(row) }}</div>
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
          <el-table-column label="服务者" min-width="92">
            <template #default="{ row }">
              <span v-if="row.order.caregiverName" class="admin-cell-main">{{ row.order.caregiverName }}</span>
              <span v-else class="unassigned">未派单</span>
            </template>
          </el-table-column>
          <el-table-column label="金额" min-width="98" align="right">
            <template #default="{ row }"><strong class="amount-cell">{{ money(row.order.payableAmount) }}</strong></template>
          </el-table-column>
          <el-table-column label="状态" min-width="112" align="center">
            <template #default="{ row }"><StatusBadge :status="row.order.status" :order-type="row.order.orderType" /></template>
          </el-table-column>
          <el-table-column label="操作" width="152" align="center" fixed="right">
            <template #default="{ row }">
              <div class="row-actions">
                <router-link :to="`/admin/orders/${row.order.id}`" class="text-link">处理</router-link>
                <router-link v-if="row.order.status === 'PAID'" :to="`/admin/orders/${row.order.id}?dispatch=1`" class="text-link coral">派单</router-link>
                <router-link v-if="row.order.status === 'REFUNDING'" :to="`/admin/orders/${row.order.id}?refund=1`" class="text-link coral">审核退款</router-link>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-if="result.total > filters.size" class="table-panel__foot">
        <el-pagination
          v-model:current-page="filters.page"
          :page-size="filters.size"
          :total="result.total"
          layout="total, prev, pager, next"
          background
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search } from 'lucide-vue-next'
import StatusBadge from '@/components/StatusBadge.vue'
import { api } from '@/api/http'
import type { OrderView, PageResult } from '@/types'
import { formatDateShort, formatDateTime, money, weekdayCN } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const result = ref<PageResult<OrderView>>({ records: [], total: 0, page: 1, size: 10 })
const filters = reactive({
  keyword: '',
  status: typeof route.query.status === 'string' ? route.query.status : '',
  page: Math.max(1, Number(route.query.page) || 1),
  size: 10,
})
const statusOptions = [
  { label: '待支付', value: 'PENDING_PAYMENT' },
  { label: '待派单 / 待发货', value: 'PAID' },
  { label: '已派单 / 待服务', value: 'ASSIGNED' },
  { label: '服务中', value: 'IN_SERVICE' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '退款审核中', value: 'REFUNDING' },
  { label: '已退款', value: 'REFUNDED' },
  { label: '已取消', value: 'CANCELLED' },
]

function typeText(row: OrderView) {
  return row.order.orderType === 'MIXED' ? '服务 + 商品' : row.order.orderType === 'PRODUCT' ? '实物商品' : '康护服务'
}

async function load() {
  loading.value = true
  try {
    result.value = await api.get<PageResult<OrderView>>('/trade/admin/orders', {
      keyword: filters.keyword.trim() || undefined,
      status: filters.status || undefined,
      page: filters.page,
      size: filters.size,
    })
  } finally {
    loading.value = false
  }
}

function search() {
  filters.page = 1
  const query: Record<string, string> = {}
  if (filters.status) query.status = filters.status
  if (filters.keyword.trim()) query.keyword = filters.keyword.trim()
  router.replace({ path: '/admin/orders', query })
  load()
}

function reset() {
  filters.keyword = ''
  filters.status = ''
  filters.page = 1
  router.replace('/admin/orders')
  load()
}

onMounted(load)
</script>

<style scoped>
.order-filter-head {
  align-items: center;
}

.order-search {
  width: 280px;
  max-width: 100%;
}

.table-count {
  color: var(--muted);
  font-size: 12px;
  white-space: nowrap;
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

.unassigned {
  color: var(--faint);
  font-size: 12px;
}

.row-actions {
  display: flex;
  justify-content: center;
  gap: 11px;
  font-size: 12px;
}

.row-actions .text-link {
  font-size: 12px;
  font-weight: 500;
}

.row-actions .coral {
  color: var(--coral-deep);
}

.table-panel :deep(.el-table__inner-wrapper::before) {
  display: none;
}

@media (max-width: 640px) {
  .order-search {
    width: 100%;
  }
}
</style>
