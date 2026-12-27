<template>
  <div class="page checkout-page">
    <section class="page-hero checkout-hero">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/cart">预约清单</router-link><span class="sep">/</span><span>确认订单</span>
        </div>
        <span class="eyebrow">CONFIRM & BOOK</span>
        <h1>确认订单信息</h1>
        <p>请核对服务地址与上门安排。涉及康护服务的订单，健康档案会作为服务者了解情况的依据。</p>
      </div>
    </section>

    <div class="container">
      <div v-if="loading" class="checkout-layout">
        <div class="skeleton" style="height: 520px; border-radius: 22px"></div>
        <div class="skeleton" style="height: 420px; border-radius: 22px"></div>
      </div>

      <EmptyState v-else-if="loadError || items.length === 0" title="没有可结算的项目" description="预约清单可能已更新，请返回重新选择需要预约或购买的项目。" action-text="返回预约清单" action-to="/cart" />

      <div v-else class="checkout-layout">
        <div class="checkout-main">
          <!-- 01 Address -->
          <section class="checkout-section">
            <div class="section-title">
              <span class="section-title__num">01</span>
              <div>
                <h2>服务地址</h2>
                <p>{{ hasService ? '服务者将按此地址上门，请填写准确的门牌信息。' : '实物商品将寄送至以下地址，请核对联系人与电话。' }}</p>
              </div>
              <button type="button" class="text-link section-title__action" @click="openAddressDialog"><Plus :size="15" /> 新增地址</button>
            </div>

            <div v-if="addresses.length > 0" class="address-grid">
              <button
                v-for="address in addresses"
                :key="address.id"
                type="button"
                class="address-option"
                :class="{ selected: selectedAddressId === address.id }"
                @click="selectedAddressId = address.id"
              >
                <span class="radio-dot"></span>
                <span class="address-option__body">
                  <span class="address-option__head">
                    <strong>{{ address.contactName }}</strong>
                    <span>{{ address.contactPhone }}</span>
                    <em>{{ address.tag || '家' }}</em>
                    <em v-if="address.isDefault === 1" class="default">默认</em>
                  </span>
                  <span class="address-option__text">{{ address.region }} {{ address.detail }}</span>
                </span>
              </button>
            </div>
            <div v-else class="inline-empty">
              <MapPin :size="23" />
              <p>还没有可用的服务地址，先添加一个地址再提交订单。</p>
              <button type="button" class="btn btn-soft btn-sm" @click="openAddressDialog">添加地址</button>
            </div>
          </section>

          <!-- 02 Appointment or delivery -->
          <section class="checkout-section">
            <div class="section-title">
              <span class="section-title__num">02</span>
              <div>
                <h2>{{ hasService ? '预约上门时间' : '配送安排' }}</h2>
                <p>{{ hasService ? '预约时间为期望上门时段，具体到达时间由服务者与您提前沟通确认。' : '实物商品无需选择上门时段，平台将按订单安排发货或配送。' }}</p>
              </div>
            </div>

            <template v-if="hasService">
              <div class="schedule-grid">
                <div>
                  <label class="field-label" for="appointment-date">服务日期</label>
                  <div class="date-field">
                    <CalendarDays :size="17" />
                    <input id="appointment-date" v-model="appointmentDate" type="date" :min="today" />
                  </div>
                </div>
                <div>
                  <span class="field-label">上门时段</span>
                  <div class="slot-list">
                    <button
                      v-for="slot in timeSlots"
                      :key="slot"
                      type="button"
                      class="slot-btn"
                      :class="{ selected: appointmentTime === slot }"
                      @click="appointmentTime = slot"
                    >
                      {{ slot }}
                    </button>
                  </div>
                </div>
              </div>
              <div class="field-block">
                <label class="field-label" for="service-note">服务备注 <small>选填</small></label>
                <textarea id="service-note" v-model="serviceNote" maxlength="300" rows="3" placeholder="可以告诉服务者：楼层与电梯情况、宠物提醒、希望重点关注的事项…"></textarea>
                <span class="field-count">{{ serviceNote.length }} / 300</span>
              </div>
            </template>
            <div v-else class="goods-note">
              <span class="goods-note__icon"><Truck :size="24" :stroke-width="1.6" /></span>
              <div>
                <strong>实物商品订单</strong>
                <p>本次订单仅包含健康商城商品。支付后订单进入待发货 / 配送安排，发货前可在订单详情中申请退款。</p>
              </div>
            </div>
            <div v-if="!hasService" class="field-block goods-field">
              <label class="field-label" for="goods-note">订单备注 <small>选填</small></label>
              <textarea id="goods-note" v-model="serviceNote" maxlength="300" rows="2" placeholder="可填写收货时间偏好或配送提醒…"></textarea>
            </div>
          </section>

          <!-- 03 Family / health -->
          <section v-if="hasService" class="checkout-section">
            <div class="section-title">
              <span class="section-title__num">03</span>
              <div>
                <h2>服务对象与健康档案</h2>
                <p>选择本次接受服务或照护的家庭成员，服务者可提前了解过敏史、行动能力与照护注意事项。</p>
              </div>
              <router-link to="/account/family" target="_blank" class="text-link section-title__action">管理档案 <ArrowUpRight :size="14" /></router-link>
            </div>

            <div v-if="family.length > 0" class="family-grid">
              <button
                v-for="member in family"
                :key="member.id"
                type="button"
                class="family-option"
                :class="{ selected: selectedFamilyId === member.id }"
                @click="selectedFamilyId = member.id"
              >
                <span class="radio-dot"></span>
                <span>
                  <strong>{{ member.name }}</strong>
                  <small>{{ member.relation }} · {{ member.gender }} · {{ member.age }} 岁</small>
                </span>
              </button>
              <button type="button" class="family-option family-option--none" :class="{ selected: selectedFamilyId === null }" @click="selectedFamilyId = null">
                <span class="radio-dot"></span>
                <span>
                  <strong>暂不关联</strong>
                  <small>稍后在订单中补充说明</small>
                </span>
              </button>
            </div>
            <div v-else class="inline-empty">
              <HeartPulse :size="23" />
              <p>还没有家庭成员的健康档案，建议先为服务对象建立档案，服务者上门时更有准备。</p>
              <router-link to="/account/family" target="_blank" class="btn btn-soft btn-sm">去建立档案</router-link>
            </div>

            <div v-if="selectedFamily" class="health-card">
              <div class="health-card__head">
                <div>
                  <span class="health-card__avatar">{{ selectedFamily.name.slice(0, 1) }}</span>
                  <div>
                    <strong>{{ selectedFamily.name }} 的健康档案</strong>
                    <small>{{ selectedFamily.relation }} · {{ selectedFamily.gender }} · {{ selectedFamily.age }} 岁 {{ selectedFamily.phone ? `· ${selectedFamily.phone}` : '' }}</small>
                  </div>
                </div>
                <span class="pill pill-soft">仅供本次服务参考</span>
              </div>
              <div class="health-grid">
                <div><span>过敏史</span><p>{{ selectedFamily.allergies }}</p></div>
                <div><span>既往病史</span><p>{{ selectedFamily.medicalHistory }}</p></div>
                <div><span>行动能力</span><p>{{ selectedFamily.mobility }}</p></div>
                <div><span>照护备注</span><p>{{ selectedFamily.careNotes }}</p></div>
              </div>
            </div>
          </section>

          <!-- 04 Payment -->
          <section class="checkout-section">
            <div class="section-title">
              <span class="section-title__num">{{ hasService ? '04' : '03' }}</span>
              <div>
                <h2>支付方式</h2>
                <p>本项目为演示环境，使用模拟支付，不会产生真实扣款。</p>
              </div>
            </div>
            <div class="pay-grid">
              <button type="button" class="pay-option" :class="{ selected: payMethod === 'WECHAT' }" @click="payMethod = 'WECHAT'">
                <span class="pay-option__icon pay-option__icon--wechat"><MessageCircle :size="22" /></span>
                <span><strong>微信支付</strong><small>模拟支付</small></span>
                <CheckCircle2 v-if="payMethod === 'WECHAT'" :size="19" class="pay-check" />
              </button>
              <button type="button" class="pay-option" :class="{ selected: payMethod === 'ALIPAY' }" @click="payMethod = 'ALIPAY'">
                <span class="pay-option__icon pay-option__icon--alipay"><Wallet :size="22" /></span>
                <span><strong>支付宝</strong><small>模拟支付</small></span>
                <CheckCircle2 v-if="payMethod === 'ALIPAY'" :size="19" class="pay-check" />
              </button>
            </div>
          </section>
        </div>

        <aside class="checkout-aside">
          <div class="summary-card">
            <span class="eyebrow">ORDER SUMMARY</span>
            <h2>订单确认</h2>

            <div class="summary-items">
              <div v-for="item in items" :key="`${item.itemType}-${item.itemId}`" class="summary-item">
                <span class="summary-item__art"><ArtPanel :cover-key="item.coverKey" size="sm" /></span>
                <div>
                  <strong class="line-clamp-2">{{ item.name }}</strong>
                  <small>{{ itemTypeLabel(item.itemType) }} · {{ money(item.price) }} × {{ item.quantity }}</small>
                </div>
                <span>{{ money(item.subtotal) }}</span>
              </div>
            </div>

            <div class="summary-total">
              <span>应付合计</span>
              <strong>{{ money(itemsAmount) }}</strong>
            </div>

            <div v-if="hasService && selectedFamily" class="summary-person">
              <HeartPulse :size="15" />
              <span>服务对象：{{ selectedFamily.name }}（{{ selectedFamily.relation }}）</span>
            </div>
            <div v-if="hasService" class="summary-person">
              <CalendarDays :size="15" />
              <span>{{ formatDateFull(appointmentDate) }} {{ appointmentTime }}</span>
            </div>

            <button type="button" class="btn btn-coral btn-lg btn-block" :disabled="submitting" @click="submitOrder">
              <LoaderCircle v-if="submitting" :size="17" class="spin" />
              <ShieldCheck v-else :size="17" />
              {{ submitting ? '正在提交…' : `提交订单并模拟支付 ${money(itemsAmount)}` }}
            </button>
            <p class="secure-tip"><LockKeyhole :size="13" /> 订单与支付均在平台内完成，可在“我的订单”随时查看进度</p>

            <div class="summary-notice">
              <Info :size="15" />
              <p>服务开始前如计划有变，可在订单详情中申请退款；款项审核通过后按原支付方式退回。</p>
            </div>
          </div>
        </aside>
      </div>
    </div>

    <el-dialog v-model="addressDialog" title="新增服务地址" width="560px" append-to-body :close-on-click-modal="false">
      <div class="address-form">
        <div class="form-grid">
          <div class="form-field">
            <label>联系人 <em>*</em></label>
            <el-input v-model="addressForm.contactName" maxlength="20" placeholder="请输入联系人姓名" />
          </div>
          <div class="form-field">
            <label>联系电话 <em>*</em></label>
            <el-input v-model="addressForm.contactPhone" maxlength="11" placeholder="请输入 11 位手机号" />
          </div>
          <div class="form-field full">
            <label>所在地区 <em>*</em></label>
            <el-input v-model="addressForm.region" maxlength="80" placeholder="例如：湖北省 武汉市 洪山区 珞南街道" />
          </div>
          <div class="form-field full">
            <label>详细地址 <em>*</em></label>
            <el-input v-model="addressForm.detail" maxlength="200" placeholder="小区、楼栋、单元、门牌号" />
          </div>
          <div class="form-field full">
            <label>地址标签</label>
            <div class="tag-picker">
              <button v-for="tag in addressTags" :key="tag" type="button" :class="{ active: addressForm.tag === tag }" @click="addressForm.tag = tag">{{ tag }}</button>
            </div>
          </div>
        </div>
        <p class="address-form__tip"><ShieldCheck :size="14" /> 地址仅用于本次订单履约，服务者接单后才会看到必要信息。</p>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="addressDialog = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="savingAddress" @click="saveNewAddress">{{ savingAddress ? '保存中…' : '保存并使用' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowUpRight,
  CalendarDays,
  CheckCircle2,
  HeartPulse,
  Info,
  LoaderCircle,
  LockKeyhole,
  MapPin,
  MessageCircle,
  Plus,
  ShieldCheck,
  Truck,
  Wallet,
} from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { Address, CartView, FamilyMember, ItemType, OrderView, PackageDetail, Product, ServiceItem } from '@/types'
import { addDays, formatDateFull, itemTypeLabel, money, todayInShanghai } from '@/utils/format'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

interface CheckoutItem {
  itemType: ItemType
  itemId: number
  name: string
  subtitle: string
  unit: string
  coverKey: string
  price: number
  quantity: number
  subtotal: number
}

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(true)
const loadError = ref(false)
const submitting = ref(false)
const idempotencyKey = ref('')
const items = ref<CheckoutItem[]>([])
const addresses = ref<Address[]>([])
const family = ref<FamilyMember[]>([])
const selectedAddressId = ref<number | null>(null)
const selectedFamilyId = ref<number | null>(null)
const today = todayInShanghai()
const appointmentDate = ref(addDays(today, 1))
const appointmentTime = ref('上午 08:00-12:00')
const serviceNote = ref('')
const payMethod = ref<'WECHAT' | 'ALIPAY'>('WECHAT')
const timeSlots = ['上午 08:00-12:00', '下午 14:00-18:00', '晚间 18:00-20:00']

const addressDialog = ref(false)
const savingAddress = ref(false)
const addressTags = ['家', '父母家', '公司', '其他']
const addressForm = reactive({ contactName: '', contactPhone: '', region: '', detail: '', tag: '家' })

const directInfo = computed(() => {
  const type = typeof route.query.type === 'string' ? route.query.type : ''
  const id = Number(route.query.id)
  if ((type === 'SERVICE' || type === 'PRODUCT' || type === 'PACKAGE') && Number.isFinite(id) && id > 0) {
    return { itemType: type as ItemType, itemId: id, quantity: Math.max(1, Number(route.query.qty) || 1) }
  }
  return null
})

const cartIds = computed<number[]>(() => {
  const raw = typeof route.query.cartIds === 'string' ? route.query.cartIds : ''
  return raw
    .split(',')
    .map((s) => Number(s.trim()))
    .filter((n) => Number.isFinite(n) && n > 0)
})

const hasService = computed(() => items.value.some((item) => item.itemType !== 'PRODUCT'))
const itemsAmount = computed(() => items.value.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0))
const selectedFamily = computed(() => family.value.find((member) => member.id === selectedFamilyId.value) || null)

function createIdempotencyKey(): string {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID()
  }
  return `checkout-${Date.now()}-${Math.random().toString(36).slice(2, 12)}`
}

async function resolveItems(): Promise<CheckoutItem[]> {
  if (directInfo.value) {
    const { itemType, itemId } = directInfo.value
    let quantity = directInfo.value.quantity
    if (itemType === 'SERVICE') {
      const service = await api.get<ServiceItem>(`/catalog/services/${itemId}`)
      quantity = Math.min(99, quantity)
      return [{ itemType, itemId, name: service.name, subtitle: service.subtitle, unit: service.unit, coverKey: service.coverKey, price: Number(service.price), quantity, subtotal: Number(service.price) * quantity }]
    }
    if (itemType === 'PRODUCT') {
      const product = await api.get<Product>(`/catalog/products/${itemId}`)
      if (product.stock <= 0) throw new Error('商品暂时售罄')
      quantity = Math.min(quantity, product.stock, 99)
      return [{ itemType, itemId, name: product.name, subtitle: product.subtitle, unit: product.unit, coverKey: product.coverKey, price: Number(product.price), quantity, subtotal: Number(product.price) * quantity }]
    }
    const pack = await api.get<PackageDetail>(`/catalog/packages/${itemId}`)
    quantity = Math.max(1, Math.min(quantity, 10))
    const info = pack.packageInfo
    return [{ itemType, itemId, name: info.name, subtitle: info.subtitle, unit: info.unit, coverKey: info.coverKey, price: Number(info.price), quantity, subtotal: Number(info.price) * quantity }]
  }

  const cart = await api.get<CartView>('/trade/cart')
  const wanted = cartIds.value.length > 0 ? cartIds.value : cart.items.filter((i) => i.valid).map((i) => i.id)
  return cart.items
    .filter((line) => wanted.includes(line.id) && line.valid)
    .map((line) => ({
      itemType: line.itemType,
      itemId: line.itemId,
      name: line.name,
      subtitle: line.subtitle,
      unit: line.unit,
      coverKey: line.coverKey,
      price: Number(line.price),
      quantity: line.quantity,
      subtotal: Number(line.price) * line.quantity,
    }))
}

async function load() {
  loading.value = true
  loadError.value = false
  submitting.value = false
  idempotencyKey.value = createIdempotencyKey()
  try {
    const [addressList, familyList] = await Promise.all([
      api.get<Address[]>('/auth/addresses'),
      api.get<FamilyMember[]>('/auth/family'),
    ])
    addresses.value = addressList
    family.value = familyList
    selectedAddressId.value = addressList.find((a) => a.isDefault === 1)?.id ?? addressList[0]?.id ?? null
    items.value = await resolveItems()
    if (items.value.length === 0) {
      loadError.value = true
      return
    }
    if (hasService.value) {
      const self = familyList.find((m) => m.relation === '本人')
      selectedFamilyId.value = self?.id ?? familyList[0]?.id ?? null
    } else {
      selectedFamilyId.value = null
    }
    appointmentDate.value = addDays(todayInShanghai(), 1)
    appointmentTime.value = '上午 08:00-12:00'
  } catch {
    loadError.value = true
  } finally {
    loading.value = false
  }
}

function validateAddressForm() {
  const { contactName, contactPhone, region, detail } = addressForm
  if (!contactName.trim()) return '请输入联系人姓名'
  if (!/^1[3-9]\d{9}$/.test(contactPhone.trim())) return '请输入正确的 11 位手机号'
  if (!region.trim()) return '请输入所在地区'
  if (!detail.trim()) return '请输入详细地址'
  return ''
}

function openAddressDialog() {
  Object.assign(addressForm, { contactName: '', contactPhone: '', region: '', detail: '', tag: '家' })
  if (userStore.user && addresses.value.length === 0) {
    addressForm.contactName = userStore.user.nickname
    addressForm.contactPhone = userStore.user.phone
  }
  addressDialog.value = true
}

async function saveNewAddress() {
  const error = validateAddressForm()
  if (error) {
    ElMessage.warning(error)
    return
  }
  if (savingAddress.value) return
  savingAddress.value = true
  try {
    const created = await api.post<Address>('/auth/addresses', {
      contactName: addressForm.contactName.trim(),
      contactPhone: addressForm.contactPhone.trim(),
      region: addressForm.region.trim(),
      detail: addressForm.detail.trim(),
      tag: addressForm.tag,
      isDefault: addresses.value.length === 0,
    })
    addresses.value = await api.get<Address[]>('/auth/addresses')
    selectedAddressId.value = created.id
    addressDialog.value = false
    ElMessage.success('地址已保存并选中')
  } finally {
    savingAddress.value = false
  }
}

async function submitOrder() {
  if (submitting.value) return
  if (!selectedAddressId.value) {
    ElMessage.warning('请先选择或添加服务地址')
    return
  }
  if (hasService.value) {
    if (!appointmentDate.value) {
      ElMessage.warning('请选择上门服务日期')
      return
    }
    if (appointmentDate.value < todayInShanghai()) {
      ElMessage.warning('预约日期不能早于今天')
      return
    }
    if (!appointmentTime.value) {
      ElMessage.warning('请选择上门服务时段')
      return
    }
  }
  if (items.value.length === 0) return

  submitting.value = true
  let createdId: number | null = null
  try {
    const payload: Record<string, unknown> = {
      addressId: selectedAddressId.value,
      appointmentDate: hasService.value ? appointmentDate.value : null,
      appointmentTime: hasService.value ? appointmentTime.value : null,
      familyMemberId: hasService.value ? selectedFamilyId.value : null,
      serviceNote: serviceNote.value.trim() || undefined,
    }
    if (directInfo.value) {
      payload.directItem = { itemType: directInfo.value.itemType, itemId: directInfo.value.itemId, quantity: items.value[0].quantity }
    } else {
      payload.cartItemIds = cartIds.value.length > 0 ? cartIds.value : (await api.get<CartView>('/trade/cart')).items.filter((i) => i.valid).map((i) => i.id)
    }
    const created = await api.post<OrderView>('/trade/orders', payload, {
      headers: { 'Idempotency-Key': idempotencyKey.value },
    })
    createdId = created.order.id
    try {
      await api.post<OrderView>(`/trade/orders/${createdId}/pay`, { method: payMethod.value })
      ElMessage.success('订单已提交，模拟支付成功')
      await cartStore.load()
      router.replace(`/orders/${createdId}`)
    } catch {
      ElMessage.warning('订单已创建，请在订单详情中继续支付')
      await cartStore.load()
      router.replace(`/orders/${createdId}`)
    }
  } catch {
    if (createdId) {
      router.replace(`/orders/${createdId}`)
    }
  } finally {
    submitting.value = false
  }
}

watch(
  () => route.fullPath,
  () => {
    load()
  },
  { immediate: true },
)
</script>

<style scoped>
.checkout-hero {
  background:
    radial-gradient(circle at 84% 18%, rgba(224, 238, 229, 0.92), transparent 31%),
    var(--cream);
}

.checkout-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 340px;
  align-items: start;
  gap: 24px;
  padding-bottom: 30px;
}

.checkout-main {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.checkout-section {
  padding: 25px 26px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.section-title {
  display: flex;
  align-items: flex-start;
  gap: 11px;
  margin-bottom: 19px;
}

.section-title__num {
  color: var(--coral);
  font-family: var(--font-display);
  font-size: 23px;
  font-weight: 600;
  line-height: 1.2;
}

.section-title > div {
  flex: 1;
  min-width: 0;
}

.section-title h2 {
  font-size: 22px;
  line-height: 1.4;
}

.section-title p {
  margin-top: 4px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.7;
}

.section-title__action {
  flex-shrink: 0;
  margin-top: 4px;
  font-size: 12px;
}

.address-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 11px;
}

.address-option {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  width: 100%;
  padding: 15px 14px;
  border: 1px solid var(--line);
  border-radius: 14px;
  background: #fcfaf5;
  color: var(--ink);
  text-align: left;
  transition: border-color 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;
}

.address-option:hover {
  border-color: var(--line-strong);
}

.address-option.selected {
  border-color: var(--pine);
  background: #f4f8f4;
  box-shadow: 0 0 0 1px var(--pine) inset;
}

.radio-dot {
  display: inline-block;
  width: 16px;
  height: 16px;
  flex-shrink: 0;
  margin-top: 3px;
  border: 1.5px solid var(--line-strong);
  border-radius: 50%;
  background: #fff;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.selected > .radio-dot {
  border: 4.5px solid var(--pine);
}

.address-option__body {
  min-width: 0;
  flex: 1;
}

.address-option__head {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 5px 8px;
  margin-bottom: 5px;
}

.address-option__head strong {
  font-size: 13px;
  line-height: 1.5;
}

.address-option__head > span {
  color: var(--muted);
  font-size: 12px;
}

.address-option__head em {
  padding: 1px 6px;
  border-radius: 5px;
  background: var(--mint-2);
  color: var(--pine-soft);
  font-size: 10px;
  font-style: normal;
  line-height: 1.6;
}

.address-option__head em.default {
  background: var(--coral-soft);
  color: var(--coral-deep);
}

.address-option__text {
  display: block;
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.75;
}

.inline-empty {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 9px 11px;
  padding: 17px;
  border: 1px dashed var(--line-strong);
  border-radius: 13px;
  color: var(--pine-soft);
  background: #fbfaf6;
}

.inline-empty p {
  flex: 1;
  min-width: 180px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.7;
}

.schedule-grid {
  display: grid;
  grid-template-columns: 0.72fr 1.28fr;
  gap: 18px;
  align-items: start;
}

.field-label {
  display: block;
  margin-bottom: 7px;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 600;
}

.field-label small {
  color: var(--faint);
  font-weight: 400;
}

.date-field {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 43px;
  padding: 0 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: #fffefb;
  color: var(--muted);
}

.date-field:focus-within {
  border-color: var(--pine);
}

.date-field input {
  flex: 1;
  min-width: 0;
  height: 100%;
  border: none;
  outline: none;
  background: transparent;
  color: var(--ink-2);
  font-size: 13px;
}

.slot-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.slot-btn {
  padding: 9px 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: #fffefb;
  color: var(--ink-2);
  font-size: 12px;
  transition: border-color 0.2s ease, background 0.2s ease, color 0.2s ease;
}

.slot-btn:hover {
  border-color: var(--pine);
  color: var(--pine);
}

.slot-btn.selected {
  border-color: var(--pine);
  background: var(--pine);
  color: #fffaf1;
}

.field-block {
  position: relative;
  margin-top: 18px;
}

.field-block textarea {
  width: 100%;
  padding: 11px 13px;
  border: 1px solid var(--line);
  border-radius: 11px;
  outline: none;
  background: #fffefb;
  color: var(--ink);
  font-size: 13px;
  line-height: 1.7;
  resize: vertical;
}

.field-block textarea:focus {
  border-color: var(--pine);
}

.field-count {
  position: absolute;
  right: 11px;
  bottom: 8px;
  color: var(--faint);
  font-size: 10px;
}

.goods-note {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  border-radius: 13px;
  background: var(--mint-2);
}

.goods-note__icon {
  display: inline-grid;
  place-items: center;
  width: 42px;
  height: 42px;
  flex-shrink: 0;
  border-radius: 12px;
  background: var(--paper);
  color: var(--pine-soft);
}

.goods-note strong {
  display: block;
  color: var(--ink);
  font-size: 13px;
  line-height: 1.6;
}

.goods-note p {
  margin-top: 2px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.75;
}

.goods-field {
  margin-top: 15px;
}

.family-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 9px;
}

.family-option {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px 11px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #fcfaf5;
  color: var(--ink);
  text-align: left;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.family-option:hover {
  border-color: var(--line-strong);
}

.family-option.selected {
  border-color: var(--pine);
  background: #f4f8f4;
}

.family-option strong {
  display: block;
  font-size: 13px;
  line-height: 1.45;
}

.family-option small {
  display: block;
  margin-top: 2px;
  color: var(--muted);
  font-size: 10px;
  line-height: 1.55;
}

.family-option--none {
  border-style: dashed;
}

.health-card {
  margin-top: 14px;
  padding: 15px;
  border: 1px solid rgba(23, 64, 57, 0.1);
  border-radius: 14px;
  background: #f4f8f3;
}

.health-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  flex-wrap: wrap;
  padding-bottom: 12px;
  border-bottom: 1px dashed rgba(23, 64, 57, 0.16);
}

.health-card__head > div {
  display: flex;
  align-items: center;
  gap: 9px;
}

.health-card__avatar {
  display: inline-grid;
  place-items: center;
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--pine);
  color: #fffaf1;
  font-family: var(--font-display);
  font-size: 15px;
  font-weight: 600;
}

.health-card__head strong {
  display: block;
  color: var(--ink);
  font-size: 12px;
  line-height: 1.5;
}

.health-card__head small {
  display: block;
  color: var(--muted);
  font-size: 10px;
  line-height: 1.5;
}

.health-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 11px 20px;
  padding-top: 12px;
}

.health-grid span {
  display: block;
  margin-bottom: 2px;
  color: var(--faint);
  font-size: 10px;
}

.health-grid p {
  color: var(--ink-2);
  font-size: 11px;
  line-height: 1.7;
}

.pay-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 11px;
}

.pay-option {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 13px;
  border: 1px solid var(--line);
  border-radius: 13px;
  background: #fcfaf5;
  color: var(--ink);
  text-align: left;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.pay-option:hover {
  border-color: var(--line-strong);
}

.pay-option.selected {
  border-color: var(--pine);
  background: #f4f8f4;
  box-shadow: 0 0 0 1px var(--pine) inset;
}

.pay-option__icon {
  display: inline-grid;
  place-items: center;
  width: 38px;
  height: 38px;
  flex-shrink: 0;
  border-radius: 11px;
}

.pay-option__icon--wechat {
  background: #e4f2e9;
  color: #2d8d58;
}

.pay-option__icon--alipay {
  background: #e4eef8;
  color: #357bb2;
}

.pay-option strong {
  display: block;
  font-size: 13px;
  line-height: 1.5;
}

.pay-option small {
  display: block;
  color: var(--muted);
  font-size: 10px;
  line-height: 1.5;
}

.pay-check {
  position: absolute;
  right: 11px;
  top: 11px;
  color: var(--pine);
}

.checkout-aside {
  position: sticky;
  top: 96px;
}

.summary-card {
  padding: 22px 20px 19px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--paper);
  box-shadow: var(--shadow-md);
}

.summary-card h2 {
  margin: 7px 0 15px;
  font-size: 23px;
}

.summary-items {
  display: flex;
  flex-direction: column;
  gap: 11px;
  padding-bottom: 15px;
  border-bottom: 1px dashed var(--line-strong);
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 9px;
}

.summary-item__art {
  width: 48px;
  height: 46px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 9px;
}

.summary-item__art :deep(.art-panel) {
  min-height: 100%;
}

.summary-item > div {
  flex: 1;
  min-width: 0;
}

.summary-item strong {
  display: block;
  color: var(--ink);
  font-size: 11px;
  font-weight: 500;
  line-height: 1.5;
}

.summary-item small {
  display: block;
  margin-top: 2px;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.4;
}

.summary-item > span:last-child {
  flex-shrink: 0;
  color: var(--ink-2);
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin: 14px 0 12px;
  color: var(--ink-2);
  font-size: 12px;
}

.summary-total strong {
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 29px;
  font-weight: 600;
}

.summary-person {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.6;
}

.summary-person svg {
  flex-shrink: 0;
  color: var(--pine-soft);
}

.summary-card > .btn {
  margin-top: 11px;
  height: auto;
  min-height: 50px;
  padding: 9px 13px;
  white-space: normal;
  line-height: 1.4;
}

.secure-tip {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin-top: 9px;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.6;
}

.secure-tip svg {
  flex-shrink: 0;
  margin-top: 1px;
}

.summary-notice {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  margin-top: 14px;
  padding: 11px 11px;
  border-radius: 10px;
  background: var(--gold-soft);
  color: #7d6235;
}

.summary-notice svg {
  flex-shrink: 0;
  margin-top: 1px;
}

.summary-notice p {
  font-size: 10px;
  line-height: 1.7;
}

.spin {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.address-form .form-field {
  margin-bottom: 13px;
}

.address-form .form-field label {
  display: block;
  margin-bottom: 6px;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
}

.address-form .form-field label em {
  color: var(--coral);
  font-style: normal;
}

.tag-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.tag-picker button {
  padding: 6px 13px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: transparent;
  color: var(--ink-2);
  font-size: 12px;
}

.tag-picker button.active {
  border-color: var(--pine);
  background: var(--mint-2);
  color: var(--pine);
  font-weight: 600;
}

.address-form__tip {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  margin-top: 4px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.65;
}

.address-form__tip svg {
  flex-shrink: 0;
  margin-top: 1px;
  color: var(--pine-soft);
}

@media (max-width: 1000px) {
  .checkout-layout {
    grid-template-columns: 1fr 300px;
    gap: 18px;
  }
}

@media (max-width: 860px) {
  .checkout-layout {
    grid-template-columns: 1fr;
  }

  .checkout-aside {
    position: static;
  }

  .summary-item__art {
    width: 58px;
    height: 54px;
  }
}

@media (max-width: 650px) {
  .checkout-section {
    padding: 19px 16px;
  }

  .address-grid,
  .family-grid,
  .pay-grid,
  .schedule-grid {
    grid-template-columns: 1fr;
  }

  .health-grid {
    grid-template-columns: 1fr;
  }

  .section-title__action {
    display: none;
  }
}
</style>
