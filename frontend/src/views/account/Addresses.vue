<template>
  <div class="account-panel">
    <div class="account-panel__head head-row">
      <div>
        <span class="eyebrow">SERVICE ADDRESSES</span>
        <h2>服务地址</h2>
        <p>管理服务上门与商品收货地址，最多可保存多个常用地址。</p>
      </div>
      <button type="button" class="btn btn-primary btn-sm" @click="openCreate"><Plus :size="15" /> 新增地址</button>
    </div>

    <div v-if="loading" class="address-grid">
      <div v-for="n in 2" :key="n" class="skeleton" style="height: 170px; border-radius: 18px"></div>
    </div>
    <EmptyState v-else-if="addresses.length === 0" title="还没有保存地址" description="添加一个常用的家庭地址，预约服务时就能更快完成下单。" action-text="添加第一个地址">
      <template #action>
        <button type="button" class="btn btn-primary btn-sm" @click="openCreate">添加地址</button>
      </template>
    </EmptyState>
    <div v-else class="address-grid">
      <article v-for="address in addresses" :key="address.id" class="address-card" :class="{ default: address.isDefault === 1 }">
        <div class="address-card__head">
          <span class="address-card__icon"><MapPin :size="19" :stroke-width="1.6" /></span>
          <div>
            <strong>{{ address.contactName }} <small>{{ address.contactPhone }}</small></strong>
            <span class="address-card__tags">
              <em>{{ address.tag || '家' }}</em>
              <em v-if="address.isDefault === 1" class="default">默认地址</em>
            </span>
          </div>
        </div>
        <p class="address-card__text">{{ address.region }} {{ address.detail }}</p>
        <div class="address-card__actions">
          <button type="button" class="text-link" @click="openEdit(address)"><Pencil :size="14" /> 编辑</button>
          <button type="button" class="text-link danger" @click="removeAddress(address)"><Trash2 :size="14" /> 删除</button>
        </div>
      </article>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑服务地址' : '新增服务地址'" width="560px" append-to-body :close-on-click-modal="false">
      <div class="form-grid">
        <div class="form-field">
          <label>联系人 <em>*</em></label>
          <el-input v-model="form.contactName" maxlength="20" placeholder="请输入联系人姓名" />
        </div>
        <div class="form-field">
          <label>联系电话 <em>*</em></label>
          <el-input v-model="form.contactPhone" maxlength="11" placeholder="请输入 11 位手机号" />
        </div>
        <div class="form-field full">
          <label>所在地区 <em>*</em></label>
          <el-input v-model="form.region" maxlength="80" placeholder="例如：湖北省 武汉市 洪山区 珞南街道" />
        </div>
        <div class="form-field full">
          <label>详细地址 <em>*</em></label>
          <el-input v-model="form.detail" maxlength="200" placeholder="小区、楼栋、单元、门牌号" />
        </div>
        <div class="form-field full">
          <label>地址标签</label>
          <div class="tag-picker">
            <button v-for="tag in tags" :key="tag" type="button" :class="{ active: form.tag === tag }" @click="form.tag = tag">{{ tag }}</button>
          </div>
        </div>
        <div class="form-field full">
          <label class="checkbox-line">
            <input v-model="form.isDefault" type="checkbox" />
            设为默认地址
          </label>
        </div>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="dialogVisible = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="saving" @click="save">{{ saving ? '保存中…' : '保存地址' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MapPin, Pencil, Plus, Trash2 } from 'lucide-vue-next'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { Address } from '@/types'

const loading = ref(true)
const addresses = ref<Address[]>([])
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const saving = ref(false)
const tags = ['家', '父母家', '公司', '其他']
const form = reactive({
  contactName: '',
  contactPhone: '',
  region: '',
  detail: '',
  tag: '家',
  isDefault: false,
})

async function load() {
  loading.value = true
  try {
    addresses.value = await api.get<Address[]>('/auth/addresses')
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, { contactName: '', contactPhone: '', region: '', detail: '', tag: '家', isDefault: false })
}

function openCreate() {
  editingId.value = null
  resetForm()
  if (addresses.value.length === 0) form.isDefault = true
  dialogVisible.value = true
}

function openEdit(address: Address) {
  editingId.value = address.id
  Object.assign(form, {
    contactName: address.contactName,
    contactPhone: address.contactPhone,
    region: address.region,
    detail: address.detail,
    tag: address.tag || '家',
    isDefault: address.isDefault === 1,
  })
  dialogVisible.value = true
}

function validate(): string {
  if (!form.contactName.trim()) return '请输入联系人姓名'
  if (!/^1[3-9]\d{9}$/.test(form.contactPhone.trim())) return '请输入正确的 11 位手机号'
  if (!form.region.trim()) return '请输入所在地区'
  if (!form.detail.trim()) return '请输入详细地址'
  return ''
}

async function save() {
  const error = validate()
  if (error) {
    ElMessage.warning(error)
    return
  }
  if (saving.value) return
  saving.value = true
  try {
    const payload = {
      contactName: form.contactName.trim(),
      contactPhone: form.contactPhone.trim(),
      region: form.region.trim(),
      detail: form.detail.trim(),
      tag: form.tag,
      isDefault: form.isDefault,
    }
    if (editingId.value) {
      await api.put(`/auth/addresses/${editingId.value}`, payload)
      ElMessage.success('地址已更新')
    } else {
      await api.post('/auth/addresses', payload)
      ElMessage.success('地址已添加')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function removeAddress(address: Address) {
  try {
    await ElMessageBox.confirm(`确定删除「${address.contactName} · ${address.region}」这个地址吗？`, '删除地址', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await api.delete(`/auth/addresses/${address.id}`)
    ElMessage.success('地址已删除')
    await load()
  } catch {
    // 用户取消
  }
}

onMounted(load)
</script>

<style scoped>
.account-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.head-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 14px;
  flex-wrap: wrap;
}

.account-panel__head h2 {
  margin: 8px 0 6px;
  font-size: 28px;
}

.account-panel__head p {
  color: var(--muted);
  font-size: 13px;
  line-height: 1.7;
}

.address-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.address-card {
  display: flex;
  flex-direction: column;
  padding: 19px 19px 15px;
  border: 1px solid var(--line);
  border-radius: 19px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
  transition: border-color 0.2s ease, transform 0.2s ease;
}

.address-card:hover {
  transform: translateY(-2px);
  border-color: var(--line-strong);
}

.address-card.default {
  border-color: rgba(23, 64, 57, 0.34);
  background: linear-gradient(145deg, #fffdf8, #f7fbf7);
}

.address-card__head {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.address-card__icon {
  display: inline-grid;
  place-items: center;
  width: 38px;
  height: 38px;
  flex-shrink: 0;
  border-radius: 11px;
  background: var(--mint-2);
  color: var(--pine);
}

.address-card__head strong {
  display: block;
  color: var(--ink);
  font-size: 14px;
  line-height: 1.5;
}

.address-card__head strong small {
  margin-left: 6px;
  color: var(--muted);
  font-size: 12px;
  font-weight: 400;
}

.address-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 4px;
}

.address-card__tags em {
  padding: 1px 7px;
  border-radius: 5px;
  background: var(--mint-2);
  color: var(--pine-soft);
  font-size: 10px;
  font-style: normal;
  line-height: 1.7;
}

.address-card__tags em.default {
  background: var(--coral-soft);
  color: var(--coral-deep);
}

.address-card__text {
  flex: 1;
  margin: 13px 0 14px;
  color: var(--ink-2);
  font-size: 13px;
  line-height: 1.8;
}

.address-card__actions {
  display: flex;
  gap: 17px;
  padding-top: 11px;
  border-top: 1px solid var(--line);
  font-size: 12px;
}

.address-card__actions .text-link {
  font-size: 12px;
  font-weight: 500;
}

.address-card__actions .text-link.danger {
  color: var(--coral-deep);
}

.form-field {
  margin-bottom: 13px;
}

.form-field label {
  display: block;
  margin-bottom: 6px;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
}

.form-field label em {
  color: var(--coral);
  font-style: normal;
}

.form-field.full {
  grid-column: 1 / -1;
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

.checkbox-line {
  display: flex !important;
  align-items: center;
  gap: 7px;
  cursor: pointer;
}

.checkbox-line input {
  accent-color: var(--pine);
}

@media (max-width: 640px) {
  .address-grid {
    grid-template-columns: 1fr;
  }
}
</style>
