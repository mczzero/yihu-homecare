<template>
  <div class="admin-page">
    <div class="page-heading">
      <div>
        <span class="eyebrow">CARE TEAM</span>
        <h1>服务者管理</h1>
        <p>维护康护服务者的资料与接单状态。新增服务者时，平台会同步创建一个服务者登录账号。</p>
      </div>
      <button type="button" class="btn btn-primary btn-sm" @click="openCreate"><UserRoundPlus :size="15" /> 新增服务者</button>
    </div>

    <div class="toolbar-bar">
      <div class="toolbar">
        <el-input v-model="filters.keyword" placeholder="搜索姓名、职称、擅长领域" clearable style="width: 280px" @keyup.enter="load">
          <template #prefix><Search :size="15" /></template>
        </el-input>
        <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 130px" @change="load">
          <el-option label="可接单" :value="1" /><el-option label="已暂停" :value="0" />
        </el-select>
        <button type="button" class="btn btn-primary btn-sm" @click="load">查询</button>
        <button type="button" class="btn btn-ghost btn-sm" @click="resetFilters">重置</button>
      </div>
      <span class="count-text">共 {{ members.length }} 位服务者</span>
    </div>

    <div v-if="loading" class="caregiver-grid">
      <div v-for="n in 4" :key="n" class="skeleton" style="height: 280px; border-radius: 20px"></div>
    </div>
    <EmptyState v-else-if="members.length === 0" title="没有找到服务者" description="调整筛选条件，或新增一位符合平台要求的服务者。">
      <template #action><button type="button" class="btn btn-primary btn-sm" @click="openCreate">新增服务者</button></template>
    </EmptyState>
    <div v-else class="caregiver-grid">
      <article v-for="person in members" :key="person.id" class="caregiver-card" :class="{ paused: person.status === 0 }">
        <div class="caregiver-card__head">
          <span class="caregiver-card__avatar" :style="{ background: person.avatarColor }">{{ person.name.slice(0, 1) }}</span>
          <div class="caregiver-card__who">
            <h3>{{ person.name }} <span class="pill" :class="person.status === 1 ? 'pill-soft' : 'pill-gold'">{{ person.status === 1 ? '可接单' : '已暂停' }}</span></h3>
            <p>{{ person.title }} · {{ person.years }} 年从业</p>
          </div>
          <button type="button" class="edit-btn" aria-label="编辑服务者资料" @click="openEdit(person)"><Pencil :size="15" /></button>
        </div>
        <div class="caregiver-card__tags">
          <span v-for="tag in splitText(person.specialties)" :key="tag">{{ tag }}</span>
        </div>
        <p class="caregiver-card__intro line-clamp-2">{{ person.intro }}</p>
        <div class="caregiver-card__certs">
          <Award :size="14" />
          <span>{{ person.certifications || '已通过平台服务资质审核' }}</span>
        </div>
        <div class="caregiver-card__foot">
          <span><Star :size="13" fill="currentColor" /> {{ Number(person.rating).toFixed(1) }}</span>
          <span>已服务 {{ person.ordersCount.toLocaleString('zh-CN') }} 人次</span>
          <button type="button" class="toggle-text" :class="{ resume: person.status === 0 }" @click="toggleStatus(person)">{{ person.status === 1 ? '暂停接单' : '恢复接单' }}</button>
        </div>
      </article>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑服务者资料' : '新增服务者'" width="720px" append-to-body :close-on-click-modal="false">
      <div class="form-grid">
        <template v-if="!editingId">
          <div class="form-field">
            <label>登录账号 <em>*</em></label>
            <el-input v-model="form.username" maxlength="20" placeholder="3-20 位字母、数字或下划线" />
          </div>
          <div class="form-field">
            <label>手机号 <em>*</em></label>
            <el-input v-model="form.phone" maxlength="11" placeholder="用于登录，11 位手机号" />
          </div>
          <div class="form-field full">
            <label>初始密码 <small>留空则使用默认密码 123456</small></label>
            <el-input v-model="form.password" maxlength="30" placeholder="请设置初始登录密码（选填）" />
          </div>
        </template>
        <div class="form-field">
          <label>姓名 <em>*</em></label>
          <el-input v-model="form.name" maxlength="30" placeholder="请输入真实姓名" />
        </div>
        <div class="form-field">
          <label>职称 / 岗位 <em>*</em></label>
          <el-input v-model="form.title" maxlength="60" placeholder="例如：主管护师 · 伤口造口专科护士" />
        </div>
        <div class="form-field">
          <label>从业年限 <em>*</em></label>
          <el-input-number v-model="form.years" :min="0" :max="60" controls-position="right" style="width: 100%" />
        </div>
        <div class="form-field">
          <label>头像底色</label>
          <div class="color-picker">
            <button v-for="color in avatarColors" :key="color" type="button" :style="{ background: color }" :class="{ active: form.avatarColor === color }" @click="form.avatarColor = color"></button>
          </div>
        </div>
        <div class="form-field full">
          <label>擅长领域 <em>*</em> <small>英文逗号分隔</small></label>
          <el-input v-model="form.specialties" maxlength="200" placeholder="伤口造口护理,术后居家护理,糖尿病足护理" />
        </div>
        <div class="form-field full">
          <label>平台标签 <em>*</em> <small>英文逗号分隔，展示在团队卡片上</small></label>
          <el-input v-model="form.tags" maxlength="200" placeholder="三甲医院 12 年护理经验,伤口造口专科护士,耐心细致" />
        </div>
        <div class="form-field full">
          <label>持证信息 <small>英文逗号分隔</small></label>
          <el-input v-model="form.certifications" maxlength="200" placeholder="护士执业证,伤口造口专科护士证" />
        </div>
        <div class="form-field full">
          <label>个人简介 <em>*</em></label>
          <el-input v-model="form.intro" type="textarea" :rows="3" maxlength="1000" placeholder="介绍服务经验、专业特长与服务理念" />
        </div>
      </div>
      <p class="dialog-tip"><ShieldCheck :size="14" /> {{ editingId ? '修改基础资料不会影响该服务者的登录账号与密码。' : '创建后服务者可使用登录账号进入“服务者工作台”，初始状态为可接单。' }}</p>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="dialogVisible = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="saving" @click="save">{{ saving ? '保存中…' : editingId ? '保存修改' : '创建服务者' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Award, Pencil, Search, ShieldCheck, Star, UserRoundPlus } from 'lucide-vue-next'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { Caregiver } from '@/types'
import { splitText } from '@/utils/format'

const loading = ref(true)
const saving = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const members = ref<Caregiver[]>([])
const filters = reactive({ keyword: '', status: undefined as number | undefined })
const avatarColors = ['#DCEBE4', '#DCE6EC', '#F5E4DA', '#E8E3D2', '#E4E2EE', '#EFE5D8']
const form = reactive({
  name: '', title: '', specialties: '', tags: '', certifications: '', intro: '',
  years: 5, avatarColor: '#DCEBE4', username: '', phone: '', password: '',
})

async function load() {
  loading.value = true
  try {
    members.value = await api.get<Caregiver[]>('/care/admin/caregivers', {
      keyword: filters.keyword.trim() || undefined,
      status: filters.status,
    })
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  filters.keyword = ''
  filters.status = undefined
  load()
}

function resetForm() {
  Object.assign(form, {
    name: '', title: '', specialties: '', tags: '', certifications: '', intro: '',
    years: 5, avatarColor: '#DCEBE4', username: '', phone: '', password: '',
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(person: Caregiver) {
  editingId.value = person.id
  Object.assign(form, {
    name: person.name, title: person.title, specialties: person.specialties,
    tags: person.tags, certifications: person.certifications || '', intro: person.intro,
    years: person.years, avatarColor: person.avatarColor || '#DCEBE4',
    username: '', phone: '', password: '',
  })
  dialogVisible.value = true
}

function validate(): string {
  if (!editingId.value) {
    if (!/^[a-zA-Z0-9_]{3,20}$/.test(form.username.trim())) return '登录账号需为 3-20 位字母、数字或下划线'
    if (!/^1[3-9]\d{9}$/.test(form.phone.trim())) return '请输入正确的 11 位手机号'
    if (form.password && form.password.length < 6) return '初始密码至少 6 位'
  }
  if (!form.name.trim()) return '请填写服务者姓名'
  if (!form.title.trim()) return '请填写职称或岗位'
  if (!form.specialties.trim()) return '请填写擅长领域'
  if (!form.tags.trim()) return '请填写平台标签'
  if (!form.intro.trim()) return '请填写个人简介'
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
    if (editingId.value) {
      await api.put(`/care/admin/caregivers/${editingId.value}`, {
        name: form.name.trim(), title: form.title.trim(), specialties: form.specialties.trim(),
        tags: form.tags.trim(), certifications: form.certifications.trim(), intro: form.intro.trim(),
        years: form.years, avatarColor: form.avatarColor,
      })
      ElMessage.success('服务者资料已更新')
    } else {
      await api.post('/care/admin/caregivers', {
        name: form.name.trim(), title: form.title.trim(), specialties: form.specialties.trim(),
        tags: form.tags.trim(), certifications: form.certifications.trim(), intro: form.intro.trim(),
        years: form.years, avatarColor: form.avatarColor,
        username: form.username.trim(), phone: form.phone.trim(), password: form.password || undefined,
      })
      ElMessage.success(`服务者已创建，初始密码为 ${form.password || '123456'}`)
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(person: Caregiver) {
  const next = person.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(
      next === 0 ? `暂停「${person.name}」接单后，其账号将无法登录，也不能被派单。` : `恢复「${person.name}」接单后，其账号可以重新登录工作台。`,
      next === 0 ? '暂停接单' : '恢复接单',
      { confirmButtonText: next === 0 ? '确认暂停' : '确认恢复', cancelButtonText: '取消', type: 'warning' },
    )
    const updated = await api.patch<Caregiver>(`/care/admin/caregivers/${person.id}/status`, { status: next })
    person.status = updated.status
    ElMessage.success(next === 1 ? '服务者已恢复接单' : '服务者已暂停接单')
  } catch {
    // 用户取消
  }
}

onMounted(load)
</script>

<style scoped>
.toolbar-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.count-text {
  color: var(--muted);
  font-size: 12px;
}

.caregiver-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.caregiver-card {
  padding: 18px 18px 14px;
  border: 1px solid var(--line);
  border-radius: 19px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.caregiver-card.paused {
  background: #fbfaf6;
}

.caregiver-card__head {
  display: flex;
  align-items: center;
  gap: 11px;
}

.caregiver-card__avatar {
  display: inline-grid;
  place-items: center;
  width: 48px;
  height: 48px;
  flex-shrink: 0;
  border-radius: 50%;
  color: var(--pine-deep);
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 600;
}

.caregiver-card__who {
  flex: 1;
  min-width: 0;
}

.caregiver-card__who h3 {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  font-size: 18px;
  line-height: 1.4;
}

.caregiver-card__who h3 .pill {
  padding: 1px 7px;
  font-family: var(--font-sans);
  font-size: 9px;
  font-weight: 500;
}

.caregiver-card__who p {
  margin-top: 2px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.5;
}

.edit-btn {
  display: inline-grid;
  place-items: center;
  width: 31px;
  height: 31px;
  flex-shrink: 0;
  border: 1px solid var(--line);
  border-radius: 9px;
  background: transparent;
  color: var(--muted);
}

.edit-btn:hover {
  color: var(--pine);
  background: var(--mint-2);
}

.caregiver-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin: 13px 0 8px;
}

.caregiver-card__tags span {
  padding: 2px 8px;
  border-radius: 6px;
  background: var(--mint-2);
  color: var(--pine-soft);
  font-size: 10px;
  line-height: 1.7;
}

.caregiver-card__intro {
  min-height: 40px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.7;
}

.caregiver-card__certs {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin-top: 9px;
  color: var(--muted);
  font-size: 10px;
  line-height: 1.65;
}

.caregiver-card__certs svg {
  flex-shrink: 0;
  margin-top: 1px;
  color: var(--gold);
}

.caregiver-card__foot {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 12px;
  padding-top: 11px;
  border-top: 1px solid var(--line);
  color: var(--muted);
  font-size: 10px;
}

.caregiver-card__foot span:first-child {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  color: #9a7439;
  font-family: var(--font-display);
  font-size: 13px;
  font-weight: 600;
}

.toggle-text {
  margin-left: auto;
  padding: 4px 8px;
  border: 1px solid var(--line);
  border-radius: 7px;
  background: transparent;
  color: var(--muted);
  font-size: 10px;
}

.toggle-text:hover {
  color: var(--coral-deep);
  border-color: rgba(217, 120, 88, 0.35);
}

.toggle-text.resume {
  color: var(--pine);
  background: var(--mint-2);
  border-color: transparent;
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

.color-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  padding-top: 4px;
}

.color-picker button {
  width: 28px;
  height: 28px;
  border: 2px solid transparent;
  border-radius: 50%;
  box-shadow: 0 0 0 1px var(--line);
}

.color-picker button.active {
  border-color: var(--paper);
  box-shadow: 0 0 0 2px var(--pine);
}

.dialog-tip {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.65;
}

.dialog-tip svg {
  flex-shrink: 0;
  margin-top: 1px;
  color: var(--pine-soft);
}

@media (max-width: 820px) {
  .caregiver-grid {
    grid-template-columns: 1fr;
  }
}
</style>
