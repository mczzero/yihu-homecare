<template>
  <div class="admin-page">
    <div class="detail-head">
      <div>
        <router-link to="/admin/orders" class="back-link"><ArrowLeft :size="15" /> 返回订单管理</router-link>
        <h1>订单详情</h1>
        <p v-if="view">订单号 {{ view.order.orderNo }} · 下单时间 {{ formatDateTime(view.order.createdAt) }}</p>
      </div>
      <StatusBadge v-if="view" :status="view.order.status" :order-type="view.order.orderType" />
    </div>

    <div v-if="loading" class="detail-grid">
      <div class="skeleton" style="height: 520px; border-radius: 20px"></div>
      <div class="skeleton" style="height: 370px; border-radius: 20px"></div>
    </div>

    <EmptyState v-else-if="error || !view" title="未找到该订单" description="订单可能不存在，或者已经被清理。" action-text="返回订单管理" action-to="/admin/orders" />

    <template v-else>
      <section class="panel panel-pad customer-panel">
        <div class="panel-title-row">
          <div>
            <span class="eyebrow">CUSTOMER & SERVICE</span>
            <h2>客户与服务信息</h2>
          </div>
          <span class="customer-tag">客户：{{ view.order.userName }}</span>
        </div>
        <div class="customer-grid">
          <div class="customer-block customer-block--wide">
            <span><MapPin :size="15" /> {{ hasService ? '服务地址' : '收货地址' }}</span>
            <strong>{{ view.order.contactName }} <a :href="`tel:${view.order.contactPhone}`">{{ view.order.contactPhone }}</a></strong>
            <p>{{ view.order.addressText }}</p>
          </div>
          <div v-if="hasService" class="customer-block">
            <span><CalendarDays :size="15" /> 预约上门时间</span>
            <strong>{{ formatDateFull(view.order.appointmentDate) }} {{ weekdayCN(view.order.appointmentDate) }}</strong>
            <p>{{ view.order.appointmentTime }}</p>
          </div>
          <div v-if="hasService" class="customer-block">
            <span><UserRound :size="15" /> 服务对象</span>
            <strong>{{ view.order.patientName || '未填写' }}</strong>
            <p>{{ view.order.healthSnapshot ? '已关联健康档案' : '未关联健康档案' }}</p>
          </div>
          <div class="customer-block customer-block--wide">
            <span><MessageSquareText :size="15" /> 客户备注</span>
            <p>{{ view.order.serviceNote || '无' }}</p>
          </div>
        </div>

        <div v-if="healthSegments.length > 0" class="health-snapshot">
          <h3><HeartPulse :size="17" /> 服务对象健康档案（派单后供服务者查看）</h3>
          <div class="health-snapshot__grid">
            <div v-for="segment in healthSegments" :key="segment.label">
              <span>{{ segment.label }}</span>
              <p>{{ segment.value }}</p>
            </div>
          </div>
        </div>
      </section>

      <div class="detail-grid">
        <div class="detail-main">
          <section class="panel panel-pad">
            <div class="panel-title-row">
              <h2>订单项目</h2>
              <span class="panel-meta">{{ typeText }}</span>
            </div>
            <div class="item-list">
              <div v-for="item in view.items" :key="item.id" class="order-item">
                <span class="order-item__art"><ArtPanel :cover-key="item.coverKey" size="sm" /></span>
                <div class="order-item__body">
                  <div><span class="pill pill-soft">{{ itemTypeLabel(item.itemType) }}</span><span class="cat">{{ item.categoryName }}</span></div>
                  <h3>{{ item.name }}</h3>
                  <p>{{ item.subtitle }}</p>
                </div>
                <div class="order-item__price"><span>{{ money(item.price) }} × {{ item.quantity }}</span><strong>{{ money(item.subtotal) }}</strong></div>
              </div>
            </div>
          </section>

          <section v-if="view.assignment" class="panel panel-pad">
            <div class="panel-title-row">
              <h2>派单与履约记录</h2>
              <StatusBadge kind="assignment" :status="view.assignment.assignment.status" />
            </div>
            <div class="caregiver-line">
              <span class="caregiver-line__avatar">{{ view.assignment.assignment.caregiverName.slice(0, 1) }}</span>
              <div>
                <strong>{{ view.assignment.assignment.caregiverName }}</strong>
                <span>服务者 · 派单时间 {{ formatDateTime(view.assignment.assignment.assignedAt) }}</span>
              </div>
              <div class="caregiver-line__times">
                <span v-if="view.assignment.assignment.acceptedAt">接单 {{ formatDateTime(view.assignment.assignment.acceptedAt) }}</span>
                <span v-if="view.assignment.assignment.startedAt">开始 {{ formatDateTime(view.assignment.assignment.startedAt) }}</span>
                <span v-if="view.assignment.assignment.completedAt">完成 {{ formatDateTime(view.assignment.assignment.completedAt) }}</span>
              </div>
            </div>
            <div v-if="view.assignment.record" class="service-record">
              <div class="service-record__head">
                <h3><ClipboardCheck :size="18" /> 服务记录</h3>
                <span>实际 {{ view.assignment.record.actualDuration }} 分钟 · {{ formatDateTime(view.assignment.record.servedAt) }}</span>
              </div>
              <div class="record-block record-block--main"><span>服务小结</span><p>{{ view.assignment.record.summary }}</p></div>
              <div class="record-grid">
                <div v-if="view.assignment.record.vitalSigns" class="record-block"><span>生命体征</span><p>{{ view.assignment.record.vitalSigns }}</p></div>
                <div v-if="view.assignment.record.healthObservation" class="record-block"><span>健康观察</span><p>{{ view.assignment.record.healthObservation }}</p></div>
                <div v-if="view.assignment.record.advice" class="record-block record-block--wide"><span>照护建议</span><p>{{ view.assignment.record.advice }}</p></div>
              </div>
            </div>
            <p v-else class="record-empty">服务者尚未提交完成记录。订单开始服务并完成后，这里会展示服务小结、生命体征与照护建议。</p>
          </section>

          <section class="panel panel-pad">
            <div class="panel-title-row">
              <h2>订单进度</h2>
              <span class="panel-meta">{{ view.logs?.length || 0 }} 条记录</span>
            </div>
            <ol class="timeline">
              <li v-for="(log, index) in view.logs || []" :key="log.id">
                <span class="timeline__dot" :class="{ latest: index === (view.logs?.length || 0) - 1 }"></span>
                <div class="timeline__body">
                  <div class="timeline__top"><strong>{{ log.title }}</strong><span>{{ formatDateTime(log.createdAt) }}</span></div>
                  <p>{{ log.detail }}</p>
                  <small>操作人：{{ log.operator || '系统' }}</small>
                </div>
              </li>
            </ol>
          </section>
        </div>

        <aside class="detail-aside">
          <section class="panel panel-pad action-card">
            <span class="eyebrow">ACTIONS</span>
            <h2>订单处理</h2>

            <template v-if="canDispatch">
              <p v-if="!view.order.caregiverName">订单已支付，等待平台安排服务者。请选择合适的服务者并派单。</p>
              <p v-else>当前服务者：<strong>{{ view.order.caregiverName }}</strong>。服务开始前可改派其他服务者。</p>
              <button type="button" class="btn btn-primary btn-block" @click="openDispatch">
                <UserRoundPlus :size="16" /> {{ view.order.caregiverName ? '改派服务者' : '立即派单' }}
              </button>
            </template>
            <template v-else-if="view.order.status === 'REFUNDING'">
              <p>客户因“{{ view.order.refundReason }}”申请退款，申请时间 {{ formatDateTime(view.order.refundRequestedAt) }}。</p>
              <div class="decision-actions">
                <button type="button" class="btn btn-primary" @click="openDecision('approve')"><Check :size="15" /> 通过退款</button>
                <button type="button" class="btn btn-outline" @click="openDecision('reject')">驳回申请</button>
              </div>
            </template>
            <template v-else>
              <p>{{ idleActionText }}</p>
            </template>
          </section>

          <section class="panel panel-pad">
            <span class="eyebrow">PAYMENT DETAILS</span>
            <h2 class="amount-title">费用与支付</h2>
            <div class="amount-row"><span>项目合计</span><strong>{{ money(view.order.itemsAmount) }}</strong></div>
            <div class="amount-row"><span>优惠金额</span><strong>- {{ money(view.order.discountAmount) }}</strong></div>
            <div class="amount-total"><span>{{ view.order.paidAt ? '实付金额' : '应付金额' }}</span><strong>{{ money(view.order.payableAmount) }}</strong></div>
            <div v-if="view.order.paidAt" class="paid-meta"><span>{{ payMethodLabel(view.order.paidMethod) }}</span><span>{{ formatDateTime(view.order.paidAt) }}</span></div>
            <div v-if="view.order.refundRemark" class="refund-note">
              <span><Info :size="14" /> 退款处理说明</span>
              <p>{{ view.order.refundRemark }}</p>
            </div>
            <div v-if="view.order.status === 'COMPLETED'" class="complete-note"><CircleCheck :size="15" /> 完成时间：{{ formatDateTime(view.order.completedAt) }}</div>
          </section>
        </aside>
      </div>
    </template>

    <!-- 派单弹窗 -->
    <el-dialog v-model="dispatchDialog" :title="view?.order.caregiverName ? '改派服务者' : '为订单派单'" width="640px" append-to-body :close-on-click-modal="false">
      <div class="dispatch-dialog">
        <div class="dispatch-order">
          <span>订单</span><strong>{{ view?.order.orderNo }}</strong>
          <small>{{ view?.order.patientName }} · {{ view?.order.appointmentDate ? `${formatDateShort(view.order.appointmentDate)} ${view.order.appointmentTime}` : '实物商品订单' }}</small>
        </div>
        <div v-if="view?.order.appointmentDate && view?.order.serviceNote" class="dispatch-note">
          <strong>客户备注</strong><p>{{ view.order.serviceNote }}</p>
        </div>
        <label class="dialog-label">选择服务者 <em>*</em></label>
        <div v-if="caregivers.length > 0" class="caregiver-picks">
          <button
            v-for="person in caregivers"
            :key="person.id"
            type="button"
            class="caregiver-pick"
            :class="{ selected: selectedCaregiverId === person.id, current: view?.order.caregiverId === person.id }"
            @click="selectedCaregiverId = person.id"
          >
            <span class="caregiver-pick__avatar" :style="{ background: person.avatarColor }">{{ person.name.slice(0, 1) }}</span>
            <span class="caregiver-pick__body">
              <strong>{{ person.name }} <em v-if="view?.order.caregiverId === person.id">当前</em></strong>
              <small>{{ person.title }} · {{ person.years }} 年经验</small>
              <span>{{ splitText(person.specialties).slice(0, 2).join(' / ') }}</span>
            </span>
            <span class="caregiver-pick__score"><Star :size="12" fill="currentColor" /> {{ Number(person.rating).toFixed(1) }}</span>
          </button>
        </div>
        <p v-else class="dispatch-empty">当前没有可接单的服务者，请先到“服务者管理”中启用或新增服务者。</p>
        <p v-if="view?.order.caregiverName" class="dispatch-warning"><TriangleAlert :size="14" /> 改派后原服务者的派单将被替换，新服务者需要重新接单。</p>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="dispatchDialog = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="dispatching || !selectedCaregiverId" @click="submitDispatch">{{ dispatching ? '派单中…' : '确认派单' }}</button>
      </template>
    </el-dialog>

    <!-- 退款审核弹窗 -->
    <el-dialog v-model="decisionDialog" :title="decisionMode === 'approve' ? '通过退款申请' : '驳回退款申请'" width="500px" append-to-body :close-on-click-modal="false">
      <div class="decision-dialog">
        <div class="decision-summary" :class="decisionMode">
          <component :is="decisionMode === 'approve' ? CircleCheck : CircleX" :size="22" />
          <div>
            <strong>{{ decisionMode === 'approve' ? `确认退款 ${money(view?.order.payableAmount || 0)}` : '确认驳回本次退款申请' }}</strong>
            <p>{{ decisionMode === 'approve' ? '通过后将释放对应库存或服务名额，已派单的订单会同步取消派单。' : '驳回后订单会恢复到申请前状态，服务者仍可按原安排继续履约。' }}</p>
          </div>
        </div>
        <label class="dialog-label" for="decision-remark">处理说明 <small>选填，将展示给客户</small></label>
        <textarea id="decision-remark" v-model="decisionRemark" maxlength="300" rows="3" :placeholder="decisionMode === 'approve' ? '例如：已确认未开始服务，同意退款，款项将原路退回。' : '例如：已与服务者确认档期，建议按原计划服务；如仍有问题可再次申请。'"></textarea>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="decisionDialog = false">取消</button>
        <button type="button" class="btn" :class="decisionMode === 'approve' ? 'btn-primary' : 'btn-danger'" :disabled="submitting" @click="submitDecision">{{ submitting ? '处理中…' : decisionMode === 'approve' ? '确认通过退款' : '确认驳回' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  CalendarDays,
  Check,
  CircleCheck,
  CircleX,
  ClipboardCheck,
  HeartPulse,
  Info,
  MapPin,
  MessageSquareText,
  Star,
  TriangleAlert,
  UserRound,
  UserRoundPlus,
} from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { Caregiver, OrderView } from '@/types'
import { formatDateFull, formatDateShort, formatDateTime, itemTypeLabel, money, payMethodLabel, splitText, weekdayCN } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const error = ref(false)
const view = ref<OrderView | null>(null)
const caregivers = ref<Caregiver[]>([])
const dispatchDialog = ref(false)
const selectedCaregiverId = ref<number | null>(null)
const dispatching = ref(false)
const decisionDialog = ref(false)
const decisionMode = ref<'approve' | 'reject'>('approve')
const decisionRemark = ref('')
const submitting = ref(false)

const order = computed(() => view.value?.order)
const hasService = computed(() => view.value?.items.some((item) => item.itemType !== 'PRODUCT') || false)
const canDispatch = computed(() => ['PAID', 'ASSIGNED'].includes(order.value?.status || ''))
const typeText = computed(() => order.value?.orderType === 'MIXED' ? '服务 + 商品混合订单' : order.value?.orderType === 'PRODUCT' ? '实物商品订单' : '康护服务订单')

const idleActionText = computed(() => {
  switch (order.value?.status) {
    case 'PENDING_PAYMENT': return '等待客户完成支付。支付成功后，订单会进入待派单状态。'
    case 'IN_SERVICE': return '服务正在进行中，等待服务者提交服务记录并完成。'
    case 'COMPLETED': return '订单已完成，无需进一步处理。客户可查看服务记录并发表评价。'
    case 'REFUNDED': return '退款已处理完成，对应库存或服务名额已释放。'
    case 'CANCELLED': return '客户已取消订单，无需进一步处理。'
    default: return '当前订单状态无需操作。'
  }
})

const healthSegments = computed(() => {
  const raw = order.value?.healthSnapshot || ''
  return raw.split('｜').filter(Boolean).map((segment) => {
    const index = segment.indexOf('：')
    return index > 0 ? { label: segment.slice(0, index), value: segment.slice(index + 1) } : { label: '健康信息', value: segment }
  })
})

async function load(showLoading = true) {
  if (showLoading) loading.value = true
  error.value = false
  try {
    view.value = await api.get<OrderView>(`/trade/admin/orders/${route.params.id}`)
    if (showLoading && view.value) {
      if (route.query.dispatch === '1' && canDispatch.value) {
        await openDispatch()
        router.replace({ path: route.path })
      } else if (route.query.refund === '1' && view.value.order.status === 'REFUNDING') {
        openDecision('approve')
        router.replace({ path: route.path })
      }
    }
  } catch {
    error.value = true
    view.value = null
  } finally {
    loading.value = false
  }
}

async function ensureCaregivers() {
  if (caregivers.value.length > 0) return
  const list = await api.get<Caregiver[]>('/care/admin/caregivers', { status: 1 })
  caregivers.value = list.filter((c) => c.status === 1)
}

async function openDispatch() {
  await ensureCaregivers()
  selectedCaregiverId.value = view.value?.order.caregiverId || null
  dispatchDialog.value = true
}

async function submitDispatch() {
  if (!view.value || !selectedCaregiverId.value || dispatching.value) return
  dispatching.value = true
  try {
    view.value = await api.post<OrderView>(`/trade/admin/orders/${view.value.order.id}/dispatch`, { caregiverId: selectedCaregiverId.value })
    dispatchDialog.value = false
    ElMessage.success(view.value.order.caregiverName ? `已派单给 ${view.value.order.caregiverName}` : '派单成功')
  } finally {
    dispatching.value = false
  }
}

function openDecision(mode: 'approve' | 'reject') {
  decisionMode.value = mode
  decisionRemark.value = ''
  decisionDialog.value = true
}

async function submitDecision() {
  if (!view.value || submitting.value) return
  submitting.value = true
  try {
    view.value = await api.post<OrderView>(`/trade/admin/orders/${view.value.order.id}/refund/${decisionMode.value}`, {
      remark: decisionRemark.value.trim() || undefined,
    })
    decisionDialog.value = false
    ElMessage.success(decisionMode.value === 'approve' ? '退款已通过，相关库存或名额已释放' : '退款申请已驳回，订单已恢复原状态')
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.detail-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 14px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 10px;
  color: var(--muted);
  font-size: 12px;
}

.back-link:hover {
  color: var(--pine);
}

.detail-head h1 {
  font-size: clamp(25px, 3vw, 33px);
  line-height: 1.35;
}

.detail-head p {
  margin-top: 4px;
  color: var(--muted);
  font-size: 12px;
}

.customer-panel h2 {
  margin-top: 6px;
  font-size: 21px;
}

.customer-tag {
  padding: 4px 10px;
  border-radius: 7px;
  background: var(--mint-2);
  color: var(--pine-soft);
  font-size: 11px;
  white-space: nowrap;
}

.customer-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 14px 24px;
}

.customer-block--wide {
  grid-column: 1 / -1;
}

.customer-block > span {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 4px;
  color: var(--faint);
  font-size: 11px;
}

.customer-block > span svg {
  color: var(--pine-soft);
}

.customer-block strong {
  display: block;
  color: var(--ink);
  font-size: 13px;
  font-weight: 600;
  line-height: 1.6;
}

.customer-block strong a {
  margin-left: 8px;
  color: var(--pine-soft);
  font-size: 12px;
  font-weight: 400;
}

.customer-block p {
  margin-top: 2px;
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.75;
}

.health-snapshot {
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px dashed var(--line-strong);
}

.health-snapshot h3 {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
  color: var(--pine);
  font-size: 15px;
}

.health-snapshot__grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px 20px;
  padding: 12px 13px;
  border-radius: 11px;
  background: #f8f9f4;
}

.health-snapshot__grid span {
  display: block;
  color: var(--faint);
  font-size: 10px;
}

.health-snapshot__grid p {
  margin-top: 1px;
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.7;
}

.detail-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  align-items: start;
  gap: 18px;
}

.detail-main {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.detail-aside {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.panel h2 {
  font-size: 21px;
}

.panel-meta {
  color: var(--faint);
  font-size: 11px;
}

.item-list {
  display: flex;
  flex-direction: column;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
}

.order-item + .order-item {
  border-top: 1px solid var(--line);
}

.order-item__art {
  width: 72px;
  height: 66px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 11px;
}

.order-item__art :deep(.art-panel) {
  min-height: 100%;
}

.order-item__body {
  flex: 1;
  min-width: 0;
}

.order-item__body .pill {
  padding: 2px 8px;
  font-size: 10px;
}

.order-item__body .cat {
  margin-left: 6px;
  color: var(--faint);
  font-size: 10px;
}

.order-item h3 {
  margin: 4px 0 2px;
  font-size: 17px;
  line-height: 1.45;
}

.order-item p {
  color: var(--muted);
  font-size: 11px;
  line-height: 1.6;
}

.order-item__price {
  flex-shrink: 0;
  text-align: right;
}

.order-item__price span {
  display: block;
  color: var(--muted);
  font-size: 10px;
}

.order-item__price strong {
  display: block;
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 17px;
  font-weight: 600;
}

.caregiver-line {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 14px;
  border-bottom: 1px dashed var(--line-strong);
}

.caregiver-line__avatar {
  display: inline-grid;
  place-items: center;
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--mint);
  color: var(--pine);
  font-family: var(--font-display);
  font-size: 17px;
  font-weight: 600;
}

.caregiver-line strong {
  display: block;
  color: var(--ink);
  font-size: 13px;
  line-height: 1.5;
}

.caregiver-line > div:nth-child(2) span,
.caregiver-line__times span {
  display: block;
  color: var(--muted);
  font-size: 10px;
  line-height: 1.65;
}

.caregiver-line__times {
  margin-left: auto;
  text-align: right;
}

.service-record {
  padding-top: 14px;
}

.service-record__head {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 4px 12px;
  margin-bottom: 10px;
}

.service-record__head h3 {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 16px;
}

.service-record__head h3 svg {
  color: var(--pine-soft);
}

.service-record__head span {
  color: var(--faint);
  font-size: 10px;
}

.record-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 9px;
  margin-top: 9px;
}

.record-block {
  padding: 11px 12px;
  border-radius: 10px;
  background: #f7f7f1;
}

.record-block--main { background: var(--mint-2); }
.record-block--wide { grid-column: 1 / -1; background: #faf3eb; }

.record-block span {
  display: block;
  margin-bottom: 3px;
  color: var(--faint);
  font-size: 10px;
}

.record-block p {
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.8;
}

.record-empty {
  padding-top: 13px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.7;
}

.timeline {
  position: relative;
  padding-left: 5px;
}

.timeline li {
  position: relative;
  display: flex;
  gap: 11px;
  padding-bottom: 18px;
}

.timeline li:last-child {
  padding-bottom: 0;
}

.timeline li:not(:last-child)::before {
  content: '';
  position: absolute;
  left: 4px;
  top: 12px;
  bottom: -2px;
  width: 1px;
  background: var(--line);
}

.timeline__dot {
  position: relative;
  z-index: 1;
  width: 9px;
  height: 9px;
  flex-shrink: 0;
  margin-top: 5px;
  border: 2px solid var(--paper);
  border-radius: 50%;
  background: var(--sage);
  box-shadow: 0 0 0 1px var(--sage);
}

.timeline__dot.latest {
  background: var(--coral);
  box-shadow: 0 0 0 1px var(--coral);
}

.timeline__body {
  flex: 1;
  min-width: 0;
}

.timeline__top {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 3px 10px;
}

.timeline__top strong {
  color: var(--ink);
  font-size: 12px;
}

.timeline__top span,
.timeline__body small {
  color: var(--faint);
  font-size: 10px;
}

.timeline__body p {
  margin-top: 2px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.7;
}

.action-card {
  position: sticky;
  top: 88px;
}

.action-card h2 {
  margin: 7px 0 11px;
  font-size: 22px;
}

.action-card > p {
  margin-bottom: 13px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.8;
}

.action-card > p strong {
  color: var(--ink);
}

.decision-actions {
  display: flex;
  gap: 8px;
}

.decision-actions .btn {
  flex: 1;
  padding: 0 11px;
}

.amount-title {
  margin: 7px 0 13px;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  padding: 5px 0;
  color: var(--muted);
  font-size: 12px;
}

.amount-row strong {
  color: var(--ink-2);
  font-weight: 500;
}

.amount-total {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-top: 9px;
  padding-top: 11px;
  border-top: 1px dashed var(--line-strong);
  color: var(--ink);
  font-size: 12px;
  font-weight: 600;
}

.amount-total strong {
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 27px;
  font-weight: 600;
}

.paid-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 4px;
  color: var(--faint);
  font-size: 10px;
}

.refund-note {
  margin-top: 13px;
  padding: 11px 12px;
  border-radius: 10px;
  background: var(--gold-soft);
  color: #7e6438;
}

.refund-note span {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  font-weight: 600;
}

.refund-note p {
  margin-top: 3px;
  font-size: 11px;
  line-height: 1.7;
}

.complete-note {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 13px;
  padding-top: 11px;
  border-top: 1px dashed var(--line-strong);
  color: var(--muted);
  font-size: 10px;
}

.complete-note svg {
  color: var(--pine-soft);
}

/* Dialogs */
.dispatch-order {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 4px 9px;
  padding: 11px 13px;
  border-radius: 10px;
  background: var(--mint-2);
}

.dispatch-order span {
  color: var(--faint);
  font-size: 11px;
}

.dispatch-order strong {
  color: var(--ink);
  font-size: 12px;
}

.dispatch-order small {
  margin-left: auto;
  color: var(--muted);
  font-size: 10px;
}

.dispatch-note {
  margin: 10px 0 14px;
  padding: 10px 12px;
  border-radius: 9px;
  background: #fbf6ee;
}

.dispatch-note strong {
  display: block;
  margin-bottom: 2px;
  color: var(--ink-2);
  font-size: 10px;
}

.dispatch-note p {
  color: var(--muted);
  font-size: 11px;
  line-height: 1.65;
}

.dialog-label {
  display: block;
  margin-bottom: 7px;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
}

.dialog-label em {
  color: var(--coral);
  font-style: normal;
}

.dialog-label small {
  margin-left: 5px;
  color: var(--faint);
  font-size: 10px;
  font-weight: 400;
}

.caregiver-picks {
  display: flex;
  flex-direction: column;
  gap: 7px;
  max-height: 360px;
  overflow-y: auto;
}

.caregiver-pick {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 10px 11px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #fcfaf5;
  color: var(--ink);
  text-align: left;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.caregiver-pick:hover {
  border-color: var(--line-strong);
}

.caregiver-pick.selected {
  border-color: var(--pine);
  background: #f3f8f4;
  box-shadow: 0 0 0 1px var(--pine) inset;
}

.caregiver-pick__avatar {
  display: inline-grid;
  place-items: center;
  width: 38px;
  height: 38px;
  flex-shrink: 0;
  border-radius: 50%;
  color: var(--pine-deep);
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 600;
}

.caregiver-pick__body {
  flex: 1;
  min-width: 0;
}

.caregiver-pick__body strong {
  display: block;
  font-size: 12px;
  line-height: 1.5;
}

.caregiver-pick__body strong em {
  margin-left: 4px;
  padding: 1px 5px;
  border-radius: 4px;
  background: var(--coral-soft);
  color: var(--coral-deep);
  font-size: 9px;
  font-style: normal;
  font-weight: 500;
}

.caregiver-pick__body small {
  display: block;
  color: var(--muted);
  font-size: 10px;
  line-height: 1.55;
}

.caregiver-pick__body > span {
  display: block;
  margin-top: 2px;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.5;
}

.caregiver-pick__score {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  flex-shrink: 0;
  color: #9a7339;
  font-family: var(--font-display);
  font-size: 12px;
  font-weight: 600;
}

.dispatch-empty {
  padding: 19px;
  border: 1px dashed var(--line-strong);
  border-radius: 10px;
  color: var(--muted);
  font-size: 12px;
  text-align: center;
}

.dispatch-warning {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin-top: 11px;
  color: #906a2e;
  font-size: 11px;
  line-height: 1.6;
}

.dispatch-warning svg {
  flex-shrink: 0;
  margin-top: 1px;
}

.decision-summary {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin-bottom: 14px;
  padding: 12px 13px;
  border-radius: 11px;
  background: var(--mint-2);
  color: var(--pine-soft);
}

.decision-summary.reject {
  background: #fbf4ea;
  color: #94723d;
}

.decision-summary svg {
  flex-shrink: 0;
  margin-top: 1px;
}

.decision-summary strong {
  display: block;
  color: var(--ink);
  font-size: 13px;
  line-height: 1.5;
}

.decision-summary p {
  margin-top: 3px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.7;
}

.decision-dialog textarea {
  width: 100%;
  padding: 11px 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  outline: none;
  background: #fffefb;
  color: var(--ink);
  font-size: 12px;
  line-height: 1.7;
  resize: vertical;
}

.decision-dialog textarea:focus {
  border-color: var(--pine);
}

@media (max-width: 920px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }

  .action-card {
    position: static;
  }

  .detail-aside {
    order: -1;
  }
}

@media (max-width: 600px) {
  .customer-grid,
  .health-snapshot__grid,
  .record-grid {
    grid-template-columns: 1fr;
  }

  .customer-block--wide {
    grid-column: auto;
  }

  .caregiver-line {
    align-items: flex-start;
    flex-wrap: wrap;
  }

  .caregiver-line__times {
    margin-left: 50px;
    width: 100%;
    text-align: left;
  }

  .order-item {
    flex-wrap: wrap;
    align-items: flex-start;
  }

  .order-item__art {
    width: 58px;
    height: 56px;
  }

  .order-item__price {
    display: flex;
    flex-basis: 100%;
    justify-content: space-between;
    align-items: baseline;
    text-align: left;
  }
}
</style>
