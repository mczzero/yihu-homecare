<template>
  <div class="staff-page">
    <header class="staff-topbar">
      <div class="staff-topbar__inner">
        <BrandMark light to="/" />
        <span class="staff-topbar__badge">服务者工作台</span>
        <div class="staff-topbar__actions">
          <router-link to="/" class="top-link"><House :size="15" /> 返回用户端</router-link>
          <button type="button" class="top-link" @click="logout"><LogOut :size="15" /> 退出</button>
        </div>
      </div>
    </header>

    <main class="staff-main">
      <div v-if="loading && !overview" class="staff-loading">
        <div class="skeleton" style="height: 185px; border-radius: 24px"></div>
        <div class="skeleton" style="height: 360px; border-radius: 22px"></div>
      </div>

      <EmptyState v-else-if="!overview" title="暂时无法加载工作台" description="请确认您当前登录的是康护服务者账号，或稍后刷新重试。">
        <template #action>
          <button type="button" class="btn btn-primary btn-sm" @click="load()">重新加载</button>
          <button type="button" class="btn btn-outline btn-sm" @click="logout">切换账号</button>
        </template>
      </EmptyState>

      <template v-else>
        <section class="staff-hero">
          <div class="staff-hero__copy">
            <span class="eyebrow light">CARE WORKSPACE</span>
            <h1>{{ greeting }}，{{ overview.caregiver.name }}</h1>
            <p>{{ overview.caregiver.title }} · 今天也请按约定时间上门，认真记录每一次照护。</p>
            <div class="staff-hero__date"><CalendarDays :size="15" /> {{ todayText }}</div>
          </div>
          <div class="staff-hero__seal">
            <ShieldCheck :size="25" :stroke-width="1.5" />
            <span>已认证<br />康护服务者</span>
          </div>
          <div class="staff-hero__pattern"></div>
        </section>

        <section class="staff-stats">
          <div class="staff-stat">
            <span class="staff-stat__icon"><CalendarDays :size="20" /></span>
            <div><span>今日待服务</span><strong>{{ overview.stats.today }}<small> 项</small></strong></div>
          </div>
          <div class="staff-stat">
            <span class="staff-stat__icon icon--amber"><Bell :size="20" /></span>
            <div><span>待确认接单</span><strong>{{ overview.stats.pendingAccept }}<small> 项</small></strong></div>
          </div>
          <div class="staff-stat">
            <span class="staff-stat__icon icon--green"><HeartHandshake :size="20" /></span>
            <div><span>服务进行中</span><strong>{{ overview.stats.inService }}<small> 项</small></strong></div>
          </div>
          <div class="staff-stat">
            <span class="staff-stat__icon icon--blue"><CheckCircle2 :size="20" /></span>
            <div><span>累计已完成</span><strong>{{ overview.stats.completed }}<small> 项</small></strong></div>
          </div>
        </section>

        <div class="staff-toolbar">
          <div class="staff-tabs">
            <button v-for="tab in tabs" :key="tab.key" type="button" class="staff-tab" :class="{ active: activeTab === tab.key }" @click="activeTab = tab.key">
              {{ tab.label }} <em>{{ countOf(tab.key) }}</em>
            </button>
          </div>
          <button type="button" class="btn btn-outline btn-sm" :disabled="loading" @click="load(false)"><RefreshCw :size="14" :class="{ spin: loading }" /> 刷新</button>
        </div>

        <div v-if="loading && overview" class="skeleton" style="height: 220px; border-radius: 22px"></div>
        <EmptyState v-else-if="filtered.length === 0" title="这个分类下暂时没有派单" description="平台派单后会显示在这里，请保持电话畅通，留意新的服务安排。" />
        <div v-else class="assignment-list">
          <article v-for="item in filtered" :key="item.id" class="assignment-card" :class="`assignment-card--${item.status.toLowerCase()}`">
            <div class="assignment-date">
              <span>{{ dateParts(item.appointmentDate).month }} 月</span>
              <strong>{{ dateParts(item.appointmentDate).day }}</strong>
              <small>{{ weekdayCN(item.appointmentDate) }}</small>
            </div>
            <div class="assignment-body">
              <div class="assignment-head">
                <div>
                  <StatusBadge kind="assignment" :status="item.status" />
                  <span class="assignment-head__time"><Clock3 :size="13" /> {{ item.appointmentTime }}</span>
                </div>
                <span class="assignment-head__no">派单号 #{{ item.id }} · 订单 {{ item.orderNo }}</span>
              </div>
              <h2>{{ item.itemSummary }}</h2>
              <div class="assignment-meta">
                <div><UserRound :size="15" /><span>服务对象</span><strong>{{ item.patientName || item.userName }}</strong></div>
                <div><MapPin :size="15" /><span>服务地址</span><strong>{{ item.addressText }}</strong></div>
                <div><Phone :size="15" /><span>联系人</span><strong>{{ item.contactName }} · {{ item.contactPhone }}</strong></div>
              </div>
              <div v-if="item.healthSnapshot" class="assignment-health">
                <HeartHandshake :size="15" />
                <p>{{ trimmedHealth(item.healthSnapshot) }}</p>
              </div>
              <div v-if="item.serviceNote" class="assignment-note">
                <span>客户备注</span><p>{{ item.serviceNote }}</p>
              </div>
              <div class="assignment-actions">
                <button type="button" class="btn btn-ghost btn-sm" @click="openDetail(item)"><FileText :size="14" /> 查看详情</button>
                <template v-if="item.status === 'ASSIGNED'">
                  <button type="button" class="btn btn-primary" :disabled="actionId === item.id" @click="accept(item)">
                    <LoaderCircle v-if="actionId === item.id" :size="16" class="spin" /><Check v-else :size="16" /> 确认接单
                  </button>
                </template>
                <template v-else-if="item.status === 'ACCEPTED'">
                  <span class="accepted-tip"><CheckCircle2 :size="15" /> 已接单，请按时上门</span>
                  <button type="button" class="btn btn-coral" :disabled="actionId === item.id" @click="start(item)">
                    <LoaderCircle v-if="actionId === item.id" :size="16" class="spin" /><Play v-else :size="15" /> 开始服务
                  </button>
                </template>
                <template v-else-if="item.status === 'STARTED'">
                  <span class="started-tip"><HeartHandshake :size="15" /> 服务进行中</span>
                  <button type="button" class="btn btn-primary" @click="openComplete(item)"><ClipboardList :size="15" /> 填写服务记录并完成</button>
                </template>
                <template v-else-if="item.status === 'COMPLETED'">
                  <span class="done-tip"><CheckCircle2 :size="15" /> 服务已完成 · {{ formatDateTime(item.completedAt) }}</span>
                  <button type="button" class="btn btn-outline btn-sm" @click="openDetail(item)">查看服务记录</button>
                </template>
              </div>
            </div>
          </article>
        </div>
      </template>
    </main>

    <!-- 详情 -->
    <el-dialog v-model="detailDialog" title="派单详情" width="680px" append-to-body>
      <div v-if="detailLoading" class="skeleton" style="height: 280px; border-radius: 14px"></div>
      <div v-else-if="detail" class="detail-dialog">
        <div class="detail-dialog__top">
          <StatusBadge kind="assignment" :status="detail.assignment.status" />
          <span>订单 {{ detail.assignment.orderNo }}</span>
          <strong>{{ detail.assignment.patientName || detail.assignment.userName }}</strong>
        </div>
        <div class="detail-dialog__section">
          <h4>服务安排</h4>
          <p><CalendarDays :size="14" /> {{ formatDateFull(detail.assignment.appointmentDate) }} {{ weekdayCN(detail.assignment.appointmentDate) }} {{ detail.assignment.appointmentTime }}</p>
          <p><MapPin :size="14" /> {{ detail.assignment.addressText }}</p>
          <p><Phone :size="14" /> {{ detail.assignment.contactName }} · {{ detail.assignment.contactPhone }}</p>
          <p><ClipboardList :size="14" /> {{ detail.assignment.itemSummary }}</p>
          <p v-if="detail.assignment.serviceNote" class="note"><Info :size="14" /> 客户备注：{{ detail.assignment.serviceNote }}</p>
        </div>
        <div v-if="detail.assignment.healthSnapshot" class="detail-dialog__section health">
          <h4><HeartHandshake :size="16" /> 服务对象健康档案</h4>
          <div class="health-parts">
            <p v-for="part in splitSnapshot(detail.assignment.healthSnapshot)" :key="part">{{ part }}</p>
          </div>
        </div>
        <div v-if="detail.record" class="detail-dialog__section record">
          <h4><ClipboardCheck :size="16" /> 服务记录 <small>{{ formatDateTime(detail.record.servedAt) }} · {{ detail.record.actualDuration }} 分钟</small></h4>
          <div class="record-item"><span>服务小结</span><p>{{ detail.record.summary }}</p></div>
          <div v-if="detail.record.vitalSigns" class="record-item"><span>生命体征</span><p>{{ detail.record.vitalSigns }}</p></div>
          <div v-if="detail.record.healthObservation" class="record-item"><span>健康观察</span><p>{{ detail.record.healthObservation }}</p></div>
          <div v-if="detail.record.advice" class="record-item"><span>照护建议</span><p>{{ detail.record.advice }}</p></div>
        </div>
        <div v-else-if="detail.assignment.status === 'STARTED'" class="detail-dialog__placeholder">完成服务后，请填写服务小结、健康观察与照护建议，方便客户回顾与后续复诊。</div>
      </div>
      <template #footer><button type="button" class="btn btn-primary" @click="detailDialog = false">我知道了</button></template>
    </el-dialog>

    <!-- 完成服务 -->
    <el-dialog v-model="completeDialog" title="填写服务记录并完成" width="620px" append-to-body :close-on-click-modal="false">
      <div class="complete-dialog">
        <div class="complete-target">
          <span>本次服务对象</span>
          <strong>{{ activeAssignment?.patientName || activeAssignment?.userName }}</strong>
          <small>{{ activeAssignment?.itemSummary }}</small>
        </div>
        <div class="form-field">
          <label>服务小结 <em>*</em></label>
          <el-input v-model="completeForm.summary" type="textarea" :rows="3" maxlength="1200" placeholder="请记录本次完成了哪些服务、服务对象的状态与配合情况…" />
        </div>
        <div class="form-grid">
          <div class="form-field">
            <label>生命体征 <small>选填</small></label>
            <el-input v-model="completeForm.vitalSigns" type="textarea" :rows="2" maxlength="500" placeholder="例如：血压 126/78 mmHg，心率 76 次/分" />
          </div>
          <div class="form-field">
            <label>实际服务时长（分钟）<em>*</em></label>
            <el-input-number v-model="completeForm.actualDuration" :min="1" :max="600" controls-position="right" style="width: 100%" />
          </div>
          <div class="form-field full">
            <label>健康观察 <small>选填</small></label>
            <el-input v-model="completeForm.healthObservation" type="textarea" :rows="2" maxlength="1200" placeholder="记录服务过程中观察到的健康情况、皮肤或精神状态等…" />
          </div>
          <div class="form-field full">
            <label>照护建议 <small>选填</small></label>
            <el-input v-model="completeForm.advice" type="textarea" :rows="2" maxlength="1200" placeholder="给客户和家属的后续照护、复诊或联系建议…" />
          </div>
        </div>
        <p class="complete-tip"><ShieldCheck :size="14" /> 提交后订单会同步完成，客户可以查看本次记录并发表评价。请确保记录真实、准确。</p>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="completeDialog = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="completing" @click="submitComplete">{{ completing ? '正在提交…' : '提交服务记录并完成' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Bell,
  CalendarDays,
  Check,
  CheckCircle2,
  ClipboardCheck,
  ClipboardList,
  Clock3,
  FileText,
  HeartHandshake,
  House,
  Info,
  LoaderCircle,
  LogOut,
  MapPin,
  Phone,
  Play,
  RefreshCw,
  ShieldCheck,
  UserRound,
} from 'lucide-vue-next'
import BrandMark from '@/components/BrandMark.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { Assignment, ServiceRecord, StaffOverview } from '@/types'
import { formatDateFull, formatDateTime, weekdayCN } from '@/utils/format'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(true)
const overview = ref<StaffOverview | null>(null)
const activeTab = ref<'TODO' | 'DOING' | 'DONE' | 'ALL'>('TODO')
const actionId = ref<number | null>(null)
const detailDialog = ref(false)
const detailLoading = ref(false)
const detail = ref<{ assignment: Assignment; record: ServiceRecord | null } | null>(null)
const completeDialog = ref(false)
const completing = ref(false)
const activeAssignment = ref<Assignment | null>(null)
const completeForm = reactive({ summary: '', vitalSigns: '', healthObservation: '', advice: '', actualDuration: 60 })

const tabs: { key: 'TODO' | 'DOING' | 'DONE' | 'ALL'; label: string }[] = [
  { key: 'TODO', label: '待处理' },
  { key: 'DOING', label: '服务中' },
  { key: 'DONE', label: '已完成' },
  { key: 'ALL', label: '全部派单' },
]

const todayText = new Intl.DateTimeFormat('zh-CN', { dateStyle: 'full', timeZone: 'Asia/Shanghai' }).format(new Date())
const greeting = computed(() => {
  const hour = Number(new Intl.DateTimeFormat('en-US', { hour: '2-digit', hour12: false, timeZone: 'Asia/Shanghai' }).format(new Date()))
  if (hour < 11) return '早上好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

function matchesTab(item: Assignment, key: string) {
  if (key === 'TODO') return ['ASSIGNED', 'ACCEPTED'].includes(item.status)
  if (key === 'DOING') return item.status === 'STARTED'
  if (key === 'DONE') return item.status === 'COMPLETED'
  return true
}

const filtered = computed(() => (overview.value?.assignments || []).filter((item) => matchesTab(item, activeTab.value)))

function countOf(key: string) {
  return (overview.value?.assignments || []).filter((item) => matchesTab(item, key)).length
}

function dateParts(dateStr: string | null) {
  if (!dateStr) return { month: '—', day: '--' }
  const parts = dateStr.slice(0, 10).split('-')
  return { month: String(Number(parts[1])), day: parts[2] }
}

function splitSnapshot(value: string) {
  return value.split('｜').filter(Boolean)
}

function trimmedHealth(value: string) {
  const parts = value.split('｜')
  const picks = parts.filter((p) => /过敏|既往|行动|照护/.test(p))
  return (picks.length > 0 ? picks : parts).slice(0, 3).join('；')
}

async function load(showLoading = true) {
  if (showLoading) loading.value = true
  loading.value = true
  try {
    overview.value = await api.get<StaffOverview>('/care/staff/overview')
  } catch {
    if (!overview.value) overview.value = null
  } finally {
    loading.value = false
  }
}

async function accept(item: Assignment) {
  if (actionId.value) return
  actionId.value = item.id
  try {
    await api.post(`/care/staff/assignments/${item.id}/accept`)
    ElMessage.success('接单成功，请按约定时间上门服务')
    activeTab.value = 'TODO'
    await load(false)
  } finally {
    actionId.value = null
  }
}

async function start(item: Assignment) {
  if (actionId.value) return
  try {
    await ElMessageBox.confirm(`确认已经开始为「${item.patientName || item.userName}」提供服务吗？开始后请认真完成本次照护。`, '开始服务', {
      confirmButtonText: '确认已开始服务',
      cancelButtonText: '还没有',
      type: 'info',
    })
    actionId.value = item.id
    await api.post(`/care/staff/assignments/${item.id}/start`)
    ElMessage.success('服务已开始，请按规范完成本次照护')
    activeTab.value = 'DOING'
    await load(false)
  } catch {
    // 用户取消
  } finally {
    actionId.value = null
  }
}

async function openDetail(item: Assignment) {
  detailDialog.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await api.get<{ assignment: Assignment; record: ServiceRecord | null }>(`/care/staff/assignments/${item.id}`)
  } finally {
    detailLoading.value = false
  }
}

function openComplete(item: Assignment) {
  activeAssignment.value = item
  Object.assign(completeForm, { summary: '', vitalSigns: '', healthObservation: '', advice: '', actualDuration: item.id ? 60 : 60 })
  completeDialog.value = true
}

async function submitComplete() {
  if (!activeAssignment.value) return
  if (!completeForm.summary.trim()) {
    ElMessage.warning('请填写本次服务小结')
    return
  }
  if (!completeForm.actualDuration || completeForm.actualDuration < 1 || completeForm.actualDuration > 600) {
    ElMessage.warning('请填写 1-600 分钟的实际服务时长')
    return
  }
  if (completing.value) return
  completing.value = true
  try {
    await api.post(`/care/staff/assignments/${activeAssignment.value.id}/complete`, {
      summary: completeForm.summary.trim(),
      vitalSigns: completeForm.vitalSigns.trim() || undefined,
      healthObservation: completeForm.healthObservation.trim() || undefined,
      advice: completeForm.advice.trim() || undefined,
      actualDuration: completeForm.actualDuration,
    })
    completeDialog.value = false
    ElMessage.success('服务已完成，记录已同步给客户')
    activeTab.value = 'DONE'
    await load(false)
  } finally {
    completing.value = false
  }
}

async function logout() {
  await userStore.logout()
  cartStore.reset()
  ElMessage.success('已退出服务者工作台')
  router.push('/login')
}

onMounted(() => load())
</script>

<style scoped>
.staff-page {
  min-height: 100vh;
  background:
    radial-gradient(circle at 90% 8%, rgba(222, 237, 228, 0.65), transparent 25%),
    #f3f1e9;
}

.staff-topbar {
  background: var(--pine-deep);
  color: rgba(255, 250, 241, 0.75);
}

.staff-topbar__inner {
  display: flex;
  align-items: center;
  gap: 12px;
  width: min(1180px, calc(100% - 40px));
  height: 66px;
  margin: 0 auto;
}

.staff-topbar__inner :deep(.brand__text strong) {
  font-size: 20px;
}

.staff-topbar__badge {
  padding: 4px 9px;
  border: 1px solid rgba(255, 250, 241, 0.17);
  border-radius: 6px;
  color: rgba(255, 250, 241, 0.68);
  font-size: 10px;
  white-space: nowrap;
}

.staff-topbar__actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
}

.top-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 6px 8px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: rgba(255, 250, 241, 0.7);
  font-size: 12px;
}

.top-link:hover {
  background: rgba(255, 250, 241, 0.08);
  color: #fffaf1;
}

.staff-main {
  width: min(1180px, calc(100% - 40px));
  margin: 0 auto;
  padding: 24px 0 54px;
}

.staff-loading {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.staff-hero {
  position: relative;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  overflow: hidden;
  padding: 28px 30px;
  border-radius: 25px;
  background:
    radial-gradient(circle at 86% 15%, rgba(87, 135, 116, 0.46), transparent 34%),
    linear-gradient(145deg, #1f594e, #143c35);
  box-shadow: 0 18px 40px rgba(17, 50, 43, 0.19);
  color: #fffaf1;
}

.staff-hero__copy {
  position: relative;
  z-index: 1;
}

.staff-hero h1 {
  margin: 9px 0 8px;
  color: #fffaf1;
  font-size: clamp(26px, 3.4vw, 36px);
  line-height: 1.35;
}

.staff-hero p {
  color: rgba(255, 250, 241, 0.65);
  font-size: 13px;
  line-height: 1.75;
}

.staff-hero__date {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  margin-top: 13px;
  color: rgba(255, 250, 241, 0.6);
  font-size: 11px;
}

.staff-hero__seal {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  width: 80px;
  height: 80px;
  flex-shrink: 0;
  border: 1px solid rgba(255, 250, 241, 0.35);
  border-radius: 50%;
  color: #f5dfbd;
  font-family: var(--font-display);
  font-size: 11px;
  line-height: 1.35;
  text-align: center;
  transform: rotate(7deg);
}

.staff-hero__pattern {
  position: absolute;
  right: 80px;
  top: -160px;
  width: 380px;
  height: 380px;
  border: 1px solid rgba(255, 250, 241, 0.09);
  border-radius: 50%;
  box-shadow: 0 0 0 42px rgba(255, 250, 241, 0.03), 0 0 0 84px rgba(255, 250, 241, 0.02);
}

.staff-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin: 15px 0 22px;
}

.staff-stat {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 15px 15px;
  border: 1px solid var(--line);
  border-radius: 17px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.staff-stat__icon {
  display: inline-grid;
  place-items: center;
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  border-radius: 12px;
  background: var(--mint-2);
  color: var(--pine-soft);
}

.staff-stat__icon.icon--amber { background: var(--gold-soft); color: #8e6b37; }
.staff-stat__icon.icon--green { background: var(--mint); color: #2f6f55; }
.staff-stat__icon.icon--blue { background: #e5eef2; color: #3d6d82; }

.staff-stat div > span {
  display: block;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.5;
}

.staff-stat strong {
  display: block;
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 26px;
  font-weight: 600;
  line-height: 1.25;
}

.staff-stat small {
  color: var(--muted);
  font-family: var(--font-sans);
  font-size: 10px;
  font-weight: 400;
}

.staff-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.staff-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  padding: 5px;
  border: 1px solid var(--line);
  border-radius: 13px;
  background: var(--paper);
}

.staff-tab {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 8px 13px;
  border: none;
  border-radius: 9px;
  background: transparent;
  color: var(--muted);
  font-size: 12px;
  font-weight: 500;
}

.staff-tab:hover {
  color: var(--pine);
}

.staff-tab.active {
  background: var(--pine);
  color: #fffaf1;
  font-weight: 600;
}

.staff-tab em {
  display: inline-grid;
  place-items: center;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  border-radius: 999px;
  background: rgba(23, 64, 57, 0.08);
  color: inherit;
  font-size: 9px;
  font-style: normal;
  line-height: 1;
}

.staff-tab.active em {
  background: rgba(255, 250, 241, 0.19);
}

.assignment-list {
  display: flex;
  flex-direction: column;
  gap: 13px;
}

.assignment-card {
  display: flex;
  align-items: stretch;
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 21px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
  transition: box-shadow 0.2s ease, border-color 0.2s ease;
}

.assignment-card:hover {
  border-color: var(--line-strong);
  box-shadow: 0 14px 34px rgba(23, 64, 57, 0.08);
}

.assignment-card--started {
  border-color: rgba(47, 111, 85, 0.36);
}

.assignment-date {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 86px;
  flex-shrink: 0;
  background: #f3f0e7;
  color: var(--pine);
  text-align: center;
}

.assignment-card--started .assignment-date {
  background: var(--mint);
}

.assignment-date span {
  font-size: 10px;
  color: var(--muted);
  line-height: 1.5;
}

.assignment-date strong {
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 600;
  line-height: 1.2;
}

.assignment-date small {
  font-size: 11px;
  color: var(--muted);
  line-height: 1.5;
}

.assignment-body {
  flex: 1;
  min-width: 0;
  padding: 16px 19px 14px;
}

.assignment-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 7px 12px;
}

.assignment-head > div {
  display: flex;
  align-items: center;
  gap: 8px;
}

.assignment-head__time {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--muted);
  font-size: 11px;
}

.assignment-head__no {
  color: var(--faint);
  font-size: 10px;
}

.assignment-body > h2 {
  margin: 9px 0 10px;
  font-size: 20px;
  line-height: 1.45;
}

.assignment-meta {
  display: grid;
  grid-template-columns: 0.8fr 1.3fr 1fr;
  gap: 9px 18px;
}

.assignment-meta > div {
  display: flex;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 3px 5px;
  min-width: 0;
}

.assignment-meta svg {
  flex-shrink: 0;
  margin-top: 2px;
  color: var(--pine-soft);
}

.assignment-meta span {
  color: var(--faint);
  font-size: 10px;
  line-height: 1.7;
}

.assignment-meta strong {
  flex-basis: 100%;
  padding-left: 20px;
  color: var(--ink-2);
  font-size: 11px;
  font-weight: 500;
  line-height: 1.65;
}

.assignment-health {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  margin-top: 11px;
  padding: 8px 10px;
  border-radius: 9px;
  background: #f8f2e9;
  color: #8f6c38;
}

.assignment-health svg {
  flex-shrink: 0;
  margin-top: 2px;
}

.assignment-health p {
  font-size: 11px;
  line-height: 1.7;
}

.assignment-note {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  margin-top: 8px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.7;
}

.assignment-note span {
  flex-shrink: 0;
  padding: 1px 6px;
  border-radius: 5px;
  background: var(--mint-2);
  color: var(--pine-soft);
  font-size: 10px;
}

.assignment-note p {
  flex: 1;
}

.assignment-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
  padding-top: 11px;
  border-top: 1px solid var(--line);
}

.assignment-actions > .btn:first-child {
  margin-right: auto;
}

.accepted-tip,
.started-tip,
.done-tip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--muted);
  font-size: 11px;
}

.started-tip {
  color: #2f6f55;
  font-weight: 500;
}

.done-tip svg,
.accepted-tip svg {
  color: var(--pine-soft);
}

.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* dialogs */
.detail-dialog__top {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 7px 10px;
  padding-bottom: 13px;
  border-bottom: 1px solid var(--line);
}

.detail-dialog__top > span:not(.status-badge) {
  color: var(--muted);
  font-size: 11px;
}

.detail-dialog__top > strong {
  margin-left: auto;
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 17px;
}

.detail-dialog__section {
  padding: 14px 0 0;
}

.detail-dialog__section h4 {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 8px;
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 16px;
}

.detail-dialog__section h4 small {
  margin-left: auto;
  color: var(--faint);
  font-family: var(--font-sans);
  font-size: 10px;
  font-weight: 400;
}

.detail-dialog__section > p {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  margin-bottom: 5px;
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.7;
}

.detail-dialog__section > p svg {
  flex-shrink: 0;
  margin-top: 2px;
  color: var(--pine-soft);
}

.detail-dialog__section > p.note {
  margin-top: 7px;
  padding: 8px 10px;
  border-radius: 8px;
  background: #faf5ec;
  color: #7e6338;
}

.detail-dialog__section.health {
  margin-top: 13px;
  padding: 12px 13px;
  border-radius: 12px;
  background: #f5f8f2;
}

.health-parts {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 4px 16px;
}

.detail-dialog__section .health-parts p {
  margin: 0;
  color: var(--ink-2);
  font-size: 11px;
  line-height: 1.7;
}

.detail-dialog__section.record {
  padding-top: 15px;
}

.record-item {
  margin-top: 8px;
  padding: 10px 12px;
  border-radius: 10px;
  background: #f8f7f2;
}

.record-item span {
  display: block;
  margin-bottom: 2px;
  color: var(--faint);
  font-size: 10px;
}

.record-item p {
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.8;
}

.detail-dialog__placeholder {
  margin-top: 13px;
  padding: 12px;
  border-radius: 10px;
  background: var(--mint-2);
  color: var(--muted);
  font-size: 11px;
  line-height: 1.7;
}

.complete-target {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 4px 9px;
  margin-bottom: 14px;
  padding: 11px 12px;
  border-radius: 10px;
  background: var(--mint-2);
}

.complete-target span {
  color: var(--faint);
  font-size: 11px;
}

.complete-target strong {
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 18px;
}

.complete-target small {
  margin-left: auto;
  color: var(--muted);
  font-size: 11px;
}

.form-field {
  margin-bottom: 12px;
}

.form-field label {
  display: block;
  margin-bottom: 5px;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
}

.form-field label em {
  color: var(--coral);
  font-style: normal;
}

.form-field label small {
  margin-left: 4px;
  color: var(--faint);
  font-size: 10px;
  font-weight: 400;
}

.form-field.full {
  grid-column: 1 / -1;
}

.complete-tip {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.65;
}

.complete-tip svg {
  flex-shrink: 0;
  margin-top: 1px;
  color: var(--pine-soft);
}

@media (max-width: 900px) {
  .staff-stats {
    grid-template-columns: repeat(2, 1fr);
  }

  .assignment-meta {
    grid-template-columns: 1fr 1fr;
  }

  .assignment-meta > div:first-child {
    grid-column: 1 / -1;
  }
}

@media (max-width: 620px) {
  .staff-topbar__inner,
  .staff-main {
    width: calc(100% - 24px);
  }

  .staff-topbar__badge,
  .staff-topbar__actions .top-link:first-child {
    display: none;
  }

  .staff-main {
    padding-top: 14px;
  }

  .staff-hero {
    padding: 22px 18px;
  }

  .staff-hero__seal {
    display: none;
  }

  .staff-stats {
    gap: 8px;
  }

  .staff-stat {
    padding: 11px;
    gap: 7px;
  }

  .staff-stat__icon {
    width: 33px;
    height: 33px;
    border-radius: 9px;
  }

  .staff-stat strong {
    font-size: 21px;
  }

  .staff-toolbar {
    align-items: flex-start;
    flex-direction: column;
  }

  .assignment-card {
    flex-direction: column;
  }

  .assignment-date {
    flex-direction: row;
    justify-content: flex-start;
    gap: 6px;
    width: 100%;
    padding: 8px 15px;
    text-align: left;
  }

  .assignment-date strong {
    font-size: 24px;
  }

  .assignment-body {
    padding: 13px 14px 12px;
  }

  .assignment-body > h2 {
    font-size: 17px;
  }

  .assignment-meta {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .assignment-meta > div:first-child {
    grid-column: auto;
  }

  .assignment-actions > .btn:first-child {
    margin-right: 0;
  }

  .health-parts {
    grid-template-columns: 1fr;
  }
}
</style>
