<template>
  <div class="order-detail-page">
    <div class="container">
      <div class="breadcrumb detail-breadcrumb">
        <router-link to="/">首页</router-link><span class="sep">/</span>
        <router-link to="/orders">我的订单</router-link><span class="sep">/</span>
        <span>{{ view?.order.orderNo || '订单详情' }}</span>
      </div>

      <div v-if="loading" class="detail-loading">
        <div class="skeleton" style="height: 138px; border-radius: 22px"></div>
        <div class="detail-grid">
          <div class="skeleton" style="height: 470px; border-radius: 22px"></div>
          <div class="skeleton" style="height: 340px; border-radius: 22px"></div>
        </div>
      </div>

      <EmptyState v-else-if="error || !view" title="没有找到这笔订单" description="订单可能不存在，或当前账号无权查看。" action-text="返回我的订单" action-to="/orders" />

      <template v-else>
        <section class="status-panel" :class="`status-panel--${view.order.status.toLowerCase()}`">
          <div class="status-panel__main">
            <span class="status-panel__icon"><component :is="statusIcon" :size="28" :stroke-width="1.6" /></span>
            <div>
              <div class="status-panel__tops">
                <StatusBadge :status="view.order.status" :order-type="view.order.orderType" />
                <span>订单号 {{ view.order.orderNo }}</span>
              </div>
              <h1>{{ statusHeadline }}</h1>
              <p>{{ statusSubline }}</p>
            </div>
          </div>
          <div class="status-panel__actions">
            <button v-if="canPay" type="button" class="btn btn-coral" @click="openPay">去支付 {{ money(view.order.payableAmount) }}</button>
            <button v-if="canPay" type="button" class="btn btn-outline" @click="cancelOrder">取消订单</button>
            <button v-if="canRefund" type="button" class="btn btn-outline" @click="openRefund">申请退款</button>
            <button v-if="view.order.status === 'IN_SERVICE'" type="button" class="btn btn-primary" @click="confirmComplete">确认服务完成</button>
            <button v-if="canReview" type="button" class="btn btn-coral" @click="openReview">评价本次服务</button>
            <router-link v-if="view.order.status === 'COMPLETED'" to="/services" class="btn btn-outline">再次预约</router-link>
          </div>
        </section>

        <div class="detail-grid">
          <div class="detail-main">
            <section class="panel panel-pad">
              <div class="panel-title-row">
                <h2>订单项目</h2>
                <span class="panel-meta">{{ view.order.orderType === 'PRODUCT' ? '实物商品' : view.order.orderType === 'MIXED' ? '服务 + 商品' : '康护服务' }}</span>
              </div>
              <div class="item-list">
                <div v-for="item in view.items" :key="item.id" class="order-item">
                  <router-link :to="itemLink(item)" class="order-item__art">
                    <ArtPanel :cover-key="item.coverKey" size="sm" />
                  </router-link>
                  <div class="order-item__body">
                    <div class="order-item__top">
                      <span class="pill pill-soft">{{ itemTypeLabel(item.itemType) }}</span>
                      <span v-if="item.duration">约 {{ durationText(item.duration) }}</span>
                    </div>
                    <router-link :to="itemLink(item)"><h3>{{ item.name }}</h3></router-link>
                    <p class="line-clamp-2">{{ item.subtitle }}</p>
                  </div>
                  <div class="order-item__price">
                    <span>{{ money(item.price) }} × {{ item.quantity }}</span>
                    <strong>{{ money(item.subtotal) }}</strong>
                  </div>
                </div>
              </div>
            </section>

            <section class="panel panel-pad">
              <div class="panel-title-row">
                <h2>{{ hasService ? '预约与服务信息' : '配送信息' }}</h2>
              </div>
              <div v-if="hasService && view.order.appointmentDate" class="appointment-banner">
                <span class="appointment-banner__icon"><CalendarDays :size="22" :stroke-width="1.6" /></span>
                <div>
                  <strong>{{ formatDateFull(view.order.appointmentDate) }} {{ weekdayCN(view.order.appointmentDate) }}</strong>
                  <span>{{ view.order.appointmentTime }}</span>
                </div>
                <em>预约上门时段</em>
              </div>

              <div class="info-grid">
                <div class="info-block info-block--wide">
                  <span><MapPin :size="15" /> {{ hasService ? '服务地址' : '收货地址' }}</span>
                  <strong>{{ view.order.contactName }} <small>{{ view.order.contactPhone }}</small></strong>
                  <p>{{ view.order.addressText }}</p>
                </div>
                <div v-if="hasService" class="info-block">
                  <span><UserRound :size="15" /> 服务对象</span>
                  <strong>{{ view.order.patientName || '未填写' }}</strong>
                  <p>{{ view.order.healthSnapshot ? '已关联家庭健康档案' : '未关联家庭健康档案' }}</p>
                </div>
                <div class="info-block">
                  <span><ClipboardList :size="15" /> 订单备注</span>
                  <p>{{ view.order.serviceNote || '无' }}</p>
                </div>
              </div>

              <div v-if="healthSegments.length > 0" class="health-snapshot">
                <h3><HeartPulse :size="17" /> 服务对象健康档案</h3>
                <div class="health-snapshot__grid">
                  <div v-for="segment in healthSegments" :key="segment.label">
                    <span>{{ segment.label }}</span>
                    <p>{{ segment.value }}</p>
                  </div>
                </div>
              </div>
            </section>

            <section v-if="view.assignment" class="panel panel-pad">
              <div class="panel-title-row">
                <h2>服务者与履约记录</h2>
                <StatusBadge kind="assignment" :status="view.assignment.assignment.status" />
              </div>
              <div class="caregiver-line">
                <span class="caregiver-line__avatar">{{ view.assignment.assignment.caregiverName.slice(0, 1) }}</span>
                <div>
                  <strong>{{ view.assignment.assignment.caregiverName }}</strong>
                  <span>本次服务者 · 平台已审核资质</span>
                </div>
                <span v-if="view.assignment.assignment.acceptedAt" class="caregiver-line__time">已接单 {{ formatDateTime(view.assignment.assignment.acceptedAt) }}</span>
              </div>

              <div v-if="view.assignment.record" class="service-record">
                <div class="service-record__head">
                  <h3><ClipboardCheck :size="18" /> 本次服务记录</h3>
                  <span>{{ formatDateTime(view.assignment.record.servedAt) }} · 实际服务 {{ view.assignment.record.actualDuration }} 分钟</span>
                </div>
                <div class="record-block record-block--main">
                  <span>服务小结</span>
                  <p>{{ view.assignment.record.summary }}</p>
                </div>
                <div class="record-grid">
                  <div v-if="view.assignment.record.vitalSigns" class="record-block">
                    <span>生命体征</span>
                    <p>{{ view.assignment.record.vitalSigns }}</p>
                  </div>
                  <div v-if="view.assignment.record.healthObservation" class="record-block">
                    <span>健康观察</span>
                    <p>{{ view.assignment.record.healthObservation }}</p>
                  </div>
                  <div v-if="view.assignment.record.advice" class="record-block record-block--wide">
                    <span>照护建议</span>
                    <p>{{ view.assignment.record.advice }}</p>
                  </div>
                </div>
              </div>
              <div v-else class="record-placeholder">
                <ClipboardList :size="19" />
                <span>服务者完成服务后会回传服务小结与照护建议，您可以稍后回到这里查看。</span>
              </div>
            </section>

            <section class="panel panel-pad">
              <div class="panel-title-row">
                <h2>订单进度</h2>
                <span class="panel-meta">共 {{ view.logs?.length || 0 }} 条记录</span>
              </div>
              <ol v-if="(view.logs?.length || 0) > 0" class="timeline">
                <li v-for="(log, index) in view.logs || []" :key="log.id">
                  <span class="timeline__dot" :class="{ latest: index === (view.logs?.length || 0) - 1 }"></span>
                  <div class="timeline__body">
                    <div class="timeline__top">
                      <strong>{{ log.title }}</strong>
                      <span>{{ formatDateTime(log.createdAt) }}</span>
                    </div>
                    <p>{{ log.detail }}</p>
                    <small>操作人：{{ log.operator || '系统' }}</small>
                  </div>
                </li>
              </ol>
              <p v-else class="timeline-empty">暂无进度记录</p>
            </section>
          </div>

          <aside class="detail-aside">
            <section class="panel panel-pad amount-card">
              <span class="eyebrow">PAYMENT DETAILS</span>
              <h2>费用明细</h2>
              <div class="amount-row"><span>项目合计</span><strong>{{ money(view.order.itemsAmount) }}</strong></div>
              <div class="amount-row"><span>优惠金额</span><strong>- {{ money(view.order.discountAmount) }}</strong></div>
              <div class="amount-total">
                <span>{{ view.order.paidAt ? '实付金额' : '应付金额' }}</span>
                <strong>{{ money(view.order.payableAmount) }}</strong>
              </div>
              <div v-if="view.order.paidAt" class="paid-meta">
                <span>{{ payMethodLabel(view.order.paidMethod) }}</span>
                <span>{{ formatDateTime(view.order.paidAt) }}</span>
              </div>

              <div v-if="view.order.status === 'REFUNDING' || view.order.status === 'REFUNDED'" class="refund-box">
                <div class="refund-box__title"><RotateCcw :size="15" /> 退款申请</div>
                <p>{{ view.order.refundReason || '用户申请退款' }}</p>
                <small v-if="view.order.refundedAt">通过时间：{{ formatDateTime(view.order.refundedAt) }}</small>
                <small v-if="view.order.refundRemark">平台说明：{{ view.order.refundRemark }}</small>
              </div>
              <div v-if="view.order.status === 'CANCELLED'" class="refund-box">
                <div class="refund-box__title"><Info :size="15" /> 取消说明</div>
                <p>{{ view.order.cancelReason || '用户取消订单' }}</p>
                <small>{{ formatDateTime(view.order.cancelledAt) }}</small>
              </div>
            </section>

            <section class="panel panel-pad help-card">
              <Headphones :size="22" :stroke-width="1.5" />
              <div>
                <strong>需要帮助？</strong>
                <p>关于订单安排、退款或服务情况，康护顾问会在服务时间内协助处理。</p>
                <a href="tel:4008002026">400-800-2026</a>
                <small>服务时间 08:00 - 22:00</small>
              </div>
            </section>
          </aside>
        </div>
      </template>
    </div>

    <!-- 支付弹窗 -->
    <el-dialog v-model="payDialog" title="完成支付" width="460px" append-to-body :close-on-click-modal="false">
      <div class="pay-dialog">
        <div class="pay-dialog__amount">
          <span>本次应付</span>
          <strong>{{ money(view?.order.payableAmount || 0) }}</strong>
          <small>演示环境为模拟支付，不会产生真实扣款</small>
        </div>
        <div class="pay-methods">
          <button type="button" class="pay-method" :class="{ selected: payMethod === 'WECHAT' }" @click="payMethod = 'WECHAT'">
            <span class="pay-method__icon wechat"><MessageCircle :size="21" /></span>
            <span><strong>微信支付</strong><small>模拟支付</small></span>
            <CheckCircle2 v-if="payMethod === 'WECHAT'" :size="19" />
          </button>
          <button type="button" class="pay-method" :class="{ selected: payMethod === 'ALIPAY' }" @click="payMethod = 'ALIPAY'">
            <span class="pay-method__icon alipay"><Wallet :size="21" /></span>
            <span><strong>支付宝</strong><small>模拟支付</small></span>
            <CheckCircle2 v-if="payMethod === 'ALIPAY'" :size="19" />
          </button>
        </div>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="payDialog = false">稍后支付</button>
        <button type="button" class="btn btn-coral" :disabled="paying" @click="submitPay">
          <LoaderCircle v-if="paying" :size="16" class="spin" />
          {{ paying ? '支付处理中…' : `确认支付 ${money(view?.order.payableAmount || 0)}` }}
        </button>
      </template>
    </el-dialog>

    <!-- 退款弹窗 -->
    <el-dialog v-model="refundDialog" title="申请退款" width="500px" append-to-body :close-on-click-modal="false">
      <div class="refund-dialog">
        <div class="refund-dialog__summary">
          <span>订单金额</span><strong>{{ money(view?.order.payableAmount || 0) }}</strong>
          <p>提交后平台会尽快审核。审核通过后，款项将按原支付方式退回。</p>
        </div>
        <label class="dialog-label" for="refund-reason">退款原因 <em>*</em></label>
        <textarea id="refund-reason" v-model="refundReason" maxlength="300" rows="4" placeholder="请简单说明申请退款的原因，方便康护顾问了解情况…"></textarea>
        <span class="dialog-count">{{ refundReason.length }} / 300</span>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="refundDialog = false">再想想</button>
        <button type="button" class="btn btn-primary" :disabled="submittingAction" @click="submitRefund">{{ submittingAction ? '提交中…' : '提交退款申请' }}</button>
      </template>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog v-model="reviewDialog" title="评价本次服务" width="540px" append-to-body :close-on-click-modal="false">
      <div class="review-dialog">
        <p class="review-dialog__lead">您的真实反馈，会帮助更多家庭做出选择，也让我们把照护做得更好。</p>
        <div class="review-dialog__rating">
          <span>本次服务体验</span>
          <div>
            <button v-for="n in 5" :key="n" type="button" :class="{ active: n <= reviewRating }" :aria-label="`${n}星`" @click="reviewRating = n">
              <Star :size="25" :fill="n <= reviewRating ? 'currentColor' : 'none'" />
            </button>
          </div>
          <strong>{{ ratingWords[reviewRating] }}</strong>
        </div>
        <label class="dialog-label" for="review-content">分享您的体验 <em>*</em></label>
        <textarea id="review-content" v-model="reviewContent" maxlength="500" rows="5" placeholder="服务者是否准时、专业？哪些地方让您觉得安心？"></textarea>
        <span class="dialog-count">{{ reviewContent.length }} / 500</span>
        <div class="review-tag-row">
          <button v-for="tag in tagOptions" :key="tag" type="button" :class="{ active: reviewTags.includes(tag) }" @click="toggleReviewTag(tag)">{{ tag }}</button>
        </div>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="reviewDialog = false">取消</button>
        <button type="button" class="btn btn-coral" :disabled="submittingAction" @click="submitReview">{{ submittingAction ? '发布中…' : '发布评价' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  CalendarCheck,
  CalendarDays,
  CheckCircle2,
  CircleCheck,
  CircleX,
  ClipboardCheck,
  ClipboardList,
  Clock3,
  Headphones,
  HeartPulse,
  Info,
  LoaderCircle,
  MapPin,
  MessageCircle,
  RotateCcw,
  Star,
  UserCheck,
  UserRound,
  Wallet,
} from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { OrderItem, OrderView, Review } from '@/types'
import {
  durationText,
  formatDateFull,
  formatDateTime,
  itemTypeLabel,
  money,
  payMethodLabel,
  weekdayCN,
} from '@/utils/format'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const error = ref(false)
const view = ref<OrderView | null>(null)

const payDialog = ref(false)
const paying = ref(false)
const payMethod = ref<'WECHAT' | 'ALIPAY'>('WECHAT')
const refundDialog = ref(false)
const refundReason = ref('')
const submittingAction = ref(false)
const reviewDialog = ref(false)
const reviewRating = ref(5)
const reviewContent = ref('')
const reviewTags = ref<string[]>([])
const tagOptions = ['专业细致', '准时上门', '耐心讲解', '操作规范', '沟通顺畅', '环境整洁']
const ratingWords: Record<number, string> = { 1: '有待改进', 2: '不太满意', 3: '一般', 4: '比较满意', 5: '非常满意' }

const order = computed(() => view.value?.order)
const hasService = computed(() => view.value?.items.some((item) => item.itemType !== 'PRODUCT') || false)
const canPay = computed(() => order.value?.status === 'PENDING_PAYMENT')
const canRefund = computed(() => ['PAID', 'ASSIGNED'].includes(order.value?.status || ''))
const canReview = computed(() => order.value?.status === 'COMPLETED' && order.value?.reviewed === 0)

const statusIcon = computed(() => {
  switch (order.value?.status) {
    case 'PENDING_PAYMENT': return Clock3
    case 'PAID': return CalendarCheck
    case 'ASSIGNED': return UserCheck
    case 'IN_SERVICE': return HeartPulse
    case 'COMPLETED': return CircleCheck
    case 'CANCELLED': return CircleX
    case 'REFUNDING': return RotateCcw
    case 'REFUNDED': return Wallet
    default: return ClipboardList
  }
})

const statusHeadline = computed(() => {
  const o = order.value
  if (!o) return ''
  const isProduct = o.orderType === 'PRODUCT'
  switch (o.status) {
    case 'PENDING_PAYMENT': return '订单已提交，等待支付'
    case 'PAID': return isProduct ? '支付成功，等待发货' : '支付成功，等待平台派单'
    case 'ASSIGNED': return isProduct ? '已安排配送 / 安装' : '服务者已安排'
    case 'IN_SERVICE': return isProduct ? '商品正在配送中' : '服务正在进行中'
    case 'COMPLETED': return isProduct ? '订单已完成' : '服务已完成'
    case 'CANCELLED': return '订单已取消'
    case 'REFUNDING': return '退款申请审核中'
    case 'REFUNDED': return '退款已完成'
    default: return '订单详情'
  }
})

const statusSubline = computed(() => {
  const o = order.value
  if (!o) return ''
  const isProduct = o.orderType === 'PRODUCT'
  switch (o.status) {
    case 'PENDING_PAYMENT': return '请在 60 分钟内完成支付；超时后系统会自动取消订单并释放库存或服务名额。'
    case 'PAID': return isProduct ? '已收到您的款项，平台将按订单安排发货或配送。' : '已收到您的款项，正在为您匹配合适的服务者，请保持电话畅通。'
    case 'ASSIGNED': return `已为您安排 ${o.caregiverName || '服务者'}。${isProduct ? '配送 / 安装前会与您电话确认时间。' : '服务者会按预约时间上门，请保持电话畅通。'}`
    case 'IN_SERVICE': return isProduct ? '商品正在配送或安装中，完成后订单会更新状态。' : '服务者正在为您提供服务，完成后会回传本次服务记录与照护建议。'
    case 'COMPLETED': return isProduct ? '订单已完成，感谢您的信任。如有需要，可以再次选购。' : '感谢您的信任。欢迎查看本次服务记录，并分享真实的体验感受。'
    case 'CANCELLED': return '订单已取消，所占用的库存或服务档期已释放。您可以重新选择需要的服务。'
    case 'REFUNDING': return '您的退款申请已提交，平台正在审核，审核结果会在本页更新。'
    case 'REFUNDED': return '退款申请已审核通过，款项将按原支付方式退回。'
    default: return ''
  }
})

const healthSegments = computed(() => {
  const raw = order.value?.healthSnapshot || ''
  return raw
    .split('｜')
    .filter(Boolean)
    .map((segment) => {
      const index = segment.indexOf('：')
      return index > 0
        ? { label: segment.slice(0, index), value: segment.slice(index + 1) }
        : { label: '健康信息', value: segment }
    })
})

function itemLink(item: OrderItem) {
  if (item.itemType === 'SERVICE') return `/services/${item.itemId}`
  if (item.itemType === 'PRODUCT') return `/store/${item.itemId}`
  return `/packages/${item.itemId}`
}

function openPay() {
  payMethod.value = 'WECHAT'
  payDialog.value = true
}

function openRefund() {
  refundReason.value = ''
  refundDialog.value = true
}

function openReview() {
  reviewRating.value = 5
  reviewContent.value = ''
  reviewTags.value = []
  reviewDialog.value = true
}

function toggleReviewTag(tag: string) {
  reviewTags.value = reviewTags.value.includes(tag) ? reviewTags.value.filter((t) => t !== tag) : [...reviewTags.value, tag]
}

async function load(showLoading = true) {
  if (showLoading) loading.value = true
  error.value = false
  try {
    const id = Number(route.params.id)
    const data = await api.get<OrderView>(`/trade/orders/${id}`)
    view.value = data
    if (showLoading) {
      if (route.query.pay === '1' && data.order.status === 'PENDING_PAYMENT') {
        openPay()
        router.replace({ path: route.path })
      } else if (route.query.review === '1' && data.order.status === 'COMPLETED' && data.order.reviewed === 0) {
        openReview()
        router.replace({ path: route.path })
      }
    }
  } catch {
    if (showLoading) {
      error.value = true
      view.value = null
    }
  } finally {
    loading.value = false
  }
}

async function submitPay() {
  if (!order.value || paying.value) return
  paying.value = true
  try {
    view.value = await api.post<OrderView>(`/trade/orders/${order.value.id}/pay`, { method: payMethod.value })
    payDialog.value = false
    ElMessage.success('支付成功，平台将尽快为您安排')
  } finally {
    paying.value = false
  }
}

async function cancelOrder() {
  if (!order.value) return
  try {
    const result = await ElMessageBox.prompt('取消原因（选填）', '取消订单', {
      confirmButtonText: '确认取消',
      cancelButtonText: '再想想',
      inputPlaceholder: '例如：时间安排有变化',
      inputValue: '',
      type: 'warning',
    })
    view.value = await api.post<OrderView>(`/trade/orders/${order.value.id}/cancel`, {
      reason: result.value?.trim() || '用户取消订单',
    })
    ElMessage.success('订单已取消')
  } catch {
    // 用户取消操作或接口已提示
  }
}

async function submitRefund() {
  if (!order.value || submittingAction.value) return
  const reason = refundReason.value.trim()
  if (reason.length < 2) {
    ElMessage.warning('请简单说明退款原因')
    return
  }
  submittingAction.value = true
  try {
    view.value = await api.post<OrderView>(`/trade/orders/${order.value.id}/refund`, { reason })
    refundDialog.value = false
    ElMessage.success('退款申请已提交，平台将尽快审核')
  } finally {
    submittingAction.value = false
  }
}

async function confirmComplete() {
  if (!order.value) return
  try {
    await ElMessageBox.confirm('确认本次服务已经完成吗？确认后订单将进入已完成状态，并可发表评价。', '确认服务完成', {
      confirmButtonText: '确认完成',
      cancelButtonText: '再看看',
      type: 'info',
    })
    view.value = await api.post<OrderView>(`/trade/orders/${order.value.id}/confirm`)
    ElMessage.success('已确认服务完成，感谢您的信任')
  } catch {
    // 用户取消操作或接口已提示
  }
}

async function submitReview() {
  if (!order.value || submittingAction.value) return
  if (reviewContent.value.trim().length < 5) {
    ElMessage.warning('请至少写 5 个字，分享您的真实体验')
    return
  }
  submittingAction.value = true
  try {
    await api.post<Review>(`/trade/orders/${order.value.id}/review`, {
      rating: reviewRating.value,
      content: reviewContent.value.trim(),
      tags: reviewTags.value.join(','),
    })
    reviewDialog.value = false
    ElMessage.success('评价已发布，感谢您的反馈')
    await load(false)
  } finally {
    submittingAction.value = false
  }
}

watch(() => route.params.id, () => load(), { immediate: true })
</script>

<style scoped>
.order-detail-page {
  padding: 26px 0 84px;
  min-height: 70vh;
}

.detail-breadcrumb {
  margin-bottom: 20px;
}

.detail-loading {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 328px;
  align-items: start;
  gap: 22px;
  margin-top: 20px;
}

.detail-main {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.status-panel {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 22px;
  padding: 24px 26px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background:
    radial-gradient(circle at 88% 0%, rgba(224, 238, 229, 0.9), transparent 38%),
    var(--paper);
  box-shadow: var(--shadow-sm);
}

.status-panel__main {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  min-width: 0;
}

.status-panel__icon {
  display: inline-grid;
  place-items: center;
  width: 58px;
  height: 58px;
  flex-shrink: 0;
  border-radius: 18px;
  background: var(--pine);
  color: #fffaf1;
  box-shadow: 0 10px 22px rgba(23, 64, 57, 0.18);
}

.status-panel__tops {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px 10px;
  margin-bottom: 8px;
}

.status-panel__tops > span:last-child {
  color: var(--muted);
  font-size: 11px;
}

.status-panel h1 {
  font-size: clamp(24px, 3vw, 32px);
  line-height: 1.35;
}

.status-panel p {
  margin-top: 5px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.75;
}

.status-panel__actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
  flex-shrink: 0;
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
  gap: 13px;
  padding: 13px 0;
}

.order-item + .order-item {
  border-top: 1px solid var(--line);
}

.order-item__art {
  width: 86px;
  height: 78px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 12px;
}

.order-item__art :deep(.art-panel) {
  min-height: 100%;
}

.order-item__body {
  flex: 1;
  min-width: 0;
}

.order-item__top {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--faint);
  font-size: 10px;
}

.order-item__top .pill {
  padding: 2px 8px;
  font-size: 10px;
}

.order-item h3 {
  margin: 4px 0 2px;
  font-size: 18px;
  line-height: 1.45;
  transition: color 0.2s ease;
}

.order-item h3:hover {
  color: var(--coral-deep);
}

.order-item__body p {
  color: var(--muted);
  font-size: 12px;
  line-height: 1.6;
}

.order-item__price {
  flex-shrink: 0;
  text-align: right;
}

.order-item__price span {
  display: block;
  color: var(--muted);
  font-size: 11px;
}

.order-item__price strong {
  display: block;
  margin-top: 2px;
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
}

.appointment-banner {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 14px;
  border-radius: 14px;
  background: var(--mint-2);
}

.appointment-banner__icon {
  display: inline-grid;
  place-items: center;
  width: 42px;
  height: 42px;
  flex-shrink: 0;
  border-radius: 12px;
  background: var(--paper);
  color: var(--pine);
}

.appointment-banner strong {
  display: block;
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 18px;
  line-height: 1.4;
}

.appointment-banner span {
  display: block;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.5;
}

.appointment-banner em {
  margin-left: auto;
  flex-shrink: 0;
  color: var(--pine-soft);
  font-size: 11px;
  font-style: normal;
}

.info-grid {
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  gap: 14px 24px;
  margin-top: 17px;
}

.info-block--wide {
  grid-column: 1 / -1;
}

.info-block > span {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 5px;
  color: var(--faint);
  font-size: 11px;
}

.info-block > span svg {
  color: var(--pine-soft);
}

.info-block strong {
  display: block;
  color: var(--ink);
  font-size: 13px;
  font-weight: 600;
  line-height: 1.6;
}

.info-block strong small {
  margin-left: 7px;
  color: var(--muted);
  font-size: 12px;
  font-weight: 400;
}

.info-block p {
  margin-top: 2px;
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.75;
}

.health-snapshot {
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px dashed var(--line-strong);
}

.health-snapshot h3 {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 11px;
  color: var(--pine);
  font-size: 16px;
}

.health-snapshot__grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px 20px;
  padding: 13px 14px;
  border-radius: 12px;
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

.caregiver-line {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 15px;
  border-bottom: 1px dashed var(--line-strong);
}

.caregiver-line__avatar {
  display: inline-grid;
  place-items: center;
  width: 42px;
  height: 42px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--mint);
  color: var(--pine);
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
}

.caregiver-line strong {
  display: block;
  color: var(--ink);
  font-size: 14px;
  line-height: 1.5;
}

.caregiver-line div span {
  display: block;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.5;
}

.caregiver-line__time {
  margin-left: auto;
  color: var(--faint);
  font-size: 10px;
  white-space: nowrap;
}

.service-record {
  padding-top: 16px;
}

.service-record__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 5px 12px;
  margin-bottom: 12px;
}

.service-record__head h3 {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--ink);
  font-size: 17px;
}

.service-record__head h3 svg {
  color: var(--pine-soft);
}

.service-record__head > span {
  color: var(--faint);
  font-size: 10px;
}

.record-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-top: 10px;
}

.record-block {
  padding: 12px 13px;
  border-radius: 11px;
  background: #f7f7f1;
}

.record-block--main {
  background: var(--mint-2);
}

.record-block--wide {
  grid-column: 1 / -1;
  background: #faf3eb;
}

.record-block span {
  display: block;
  margin-bottom: 3px;
  color: var(--faint);
  font-size: 10px;
  font-weight: 500;
  letter-spacing: 0.04em;
}

.record-block p {
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.85;
}

.record-placeholder {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding-top: 15px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.75;
}

.record-placeholder svg {
  flex-shrink: 0;
  margin-top: 2px;
  color: var(--pine-soft);
}

.timeline {
  position: relative;
  padding-left: 8px;
}

.timeline li {
  position: relative;
  display: flex;
  gap: 13px;
  padding-bottom: 20px;
}

.timeline li:last-child {
  padding-bottom: 0;
}

.timeline li:not(:last-child)::before {
  content: '';
  position: absolute;
  left: 4px;
  top: 13px;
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
  font-size: 13px;
  line-height: 1.5;
}

.timeline__top span {
  color: var(--faint);
  font-size: 10px;
  line-height: 1.6;
}

.timeline__body p {
  margin-top: 3px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.75;
}

.timeline__body small {
  display: inline-block;
  margin-top: 5px;
  color: var(--faint);
  font-size: 10px;
}

.timeline-empty {
  color: var(--muted);
  font-size: 12px;
}

.detail-aside {
  position: sticky;
  top: 96px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.amount-card h2 {
  margin: 7px 0 16px;
  font-size: 23px;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 6px 0;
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
  margin-top: 10px;
  padding-top: 13px;
  border-top: 1px dashed var(--line-strong);
  color: var(--ink);
  font-size: 13px;
  font-weight: 600;
}

.amount-total strong {
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 30px;
  font-weight: 600;
}

.paid-meta {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 4px 10px;
  margin-top: 5px;
  color: var(--faint);
  font-size: 10px;
}

.refund-box {
  margin-top: 15px;
  padding: 12px 13px;
  border-radius: 11px;
  background: var(--gold-soft);
  color: #7c6338;
}

.refund-box__title {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 4px;
  font-size: 11px;
  font-weight: 600;
}

.refund-box p {
  font-size: 12px;
  line-height: 1.7;
}

.refund-box small {
  display: block;
  margin-top: 4px;
  color: #957b4d;
  font-size: 10px;
  line-height: 1.6;
}

.help-card {
  display: flex;
  gap: 11px;
  background: linear-gradient(135deg, #e9f2eb, #f4f6ef);
  border-color: rgba(23, 64, 57, 0.08);
  box-shadow: none;
  color: var(--pine);
}

.help-card > svg {
  flex-shrink: 0;
  margin-top: 2px;
}

.help-card strong {
  display: block;
  font-family: var(--font-display);
  font-size: 16px;
  line-height: 1.5;
}

.help-card p {
  margin: 4px 0 8px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.7;
}

.help-card a {
  display: block;
  color: var(--pine);
  font-family: var(--font-display);
  font-size: 19px;
  font-weight: 600;
  letter-spacing: 0.02em;
  line-height: 1.4;
}

.help-card small {
  display: block;
  color: var(--faint);
  font-size: 10px;
}

.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* Dialogs */
.pay-dialog__amount {
  text-align: center;
  padding: 7px 0 18px;
}

.pay-dialog__amount span {
  display: block;
  color: var(--muted);
  font-size: 12px;
}

.pay-dialog__amount strong {
  display: block;
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 40px;
  font-weight: 600;
  line-height: 1.4;
}

.pay-dialog__amount small {
  color: var(--faint);
  font-size: 11px;
}

.pay-methods {
  display: flex;
  flex-direction: column;
  gap: 9px;
}

.pay-method {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 13px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #fcfaf5;
  color: var(--ink);
  text-align: left;
}

.pay-method.selected {
  border-color: var(--pine);
  background: #f4f8f4;
  box-shadow: 0 0 0 1px var(--pine) inset;
}

.pay-method__icon {
  display: inline-grid;
  place-items: center;
  width: 35px;
  height: 35px;
  border-radius: 10px;
}

.pay-method__icon.wechat { background: #e4f2e9; color: #2d8d58; }
.pay-method__icon.alipay { background: #e4eef8; color: #357bb2; }

.pay-method > span:nth-child(2) {
  flex: 1;
}

.pay-method strong {
  display: block;
  font-size: 13px;
  line-height: 1.5;
}

.pay-method small {
  display: block;
  color: var(--muted);
  font-size: 10px;
  line-height: 1.5;
}

.pay-method > svg {
  color: var(--pine);
}

.refund-dialog__summary {
  padding: 12px 14px;
  margin-bottom: 14px;
  border-radius: 11px;
  background: var(--mint-2);
}

.refund-dialog__summary span {
  color: var(--muted);
  font-size: 11px;
}

.refund-dialog__summary strong {
  margin-left: 8px;
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 600;
}

.refund-dialog__summary p {
  margin-top: 3px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.65;
}

.dialog-label {
  display: block;
  margin-bottom: 6px;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
}

.dialog-label em {
  color: var(--coral);
  font-style: normal;
}

.refund-dialog textarea,
.review-dialog textarea {
  width: 100%;
  padding: 11px 12px;
  border: 1px solid var(--line);
  border-radius: 11px;
  outline: none;
  background: #fffefb;
  color: var(--ink);
  font-size: 13px;
  line-height: 1.75;
  resize: vertical;
}

.refund-dialog textarea:focus,
.review-dialog textarea:focus {
  border-color: var(--pine);
}

.dialog-count {
  display: block;
  margin-top: 4px;
  color: var(--faint);
  font-size: 10px;
  text-align: right;
}

.review-dialog__lead {
  margin-bottom: 14px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.7;
}

.review-dialog__rating {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
  padding: 11px 13px;
  border-radius: 11px;
  background: #faf6ed;
}

.review-dialog__rating > span {
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
}

.review-dialog__rating > div {
  display: flex;
  gap: 2px;
}

.review-dialog__rating button {
  padding: 0;
  border: none;
  background: transparent;
  color: #d7cfbf;
  transition: color 0.15s ease, transform 0.15s ease;
}

.review-dialog__rating button.active {
  color: #c7964c;
}

.review-dialog__rating button:hover {
  transform: scale(1.12);
}

.review-dialog__rating strong {
  margin-left: auto;
  color: #9c7538;
  font-size: 12px;
}

.review-tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin-top: 11px;
}

.review-tag-row button {
  padding: 5px 11px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: transparent;
  color: var(--muted);
  font-size: 11px;
}

.review-tag-row button.active {
  border-color: var(--pine);
  background: var(--mint-2);
  color: var(--pine);
  font-weight: 600;
}

@media (max-width: 980px) {
  .detail-grid {
    grid-template-columns: minmax(0, 1fr) 290px;
  }
}

@media (max-width: 840px) {
  .status-panel {
    flex-direction: column;
    align-items: flex-start;
  }

  .status-panel__actions {
    justify-content: flex-start;
  }

  .detail-grid {
    grid-template-columns: 1fr;
  }

  .detail-aside {
    position: static;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .order-detail-page {
    padding: 16px 0 50px;
  }

  .status-panel {
    padding: 19px 17px;
  }

  .status-panel__icon {
    width: 48px;
    height: 48px;
    border-radius: 14px;
  }

  .status-panel__icon svg {
    width: 23px;
    height: 23px;
  }

  .status-panel__main {
    gap: 11px;
  }

  .health-snapshot__grid,
  .record-grid {
    grid-template-columns: 1fr;
  }

  .order-item {
    align-items: flex-start;
    flex-wrap: wrap;
  }

  .order-item__art {
    width: 70px;
    height: 66px;
  }

  .order-item__price {
    flex-basis: 100%;
    display: flex;
    justify-content: space-between;
    align-items: baseline;
    padding-top: 5px;
    text-align: left;
  }

  .caregiver-line__time {
    display: none;
  }

  .review-dialog__rating {
    flex-wrap: wrap;
  }

  .review-dialog__rating strong {
    margin-left: 0;
  }
}
</style>
