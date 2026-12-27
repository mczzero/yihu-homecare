<template>
  <div class="account-panel">
    <div class="account-panel__head head-row">
      <div>
        <span class="eyebrow">FAMILY HEALTH PROFILE</span>
        <h2>家庭健康档案</h2>
        <p>提前记录家人的过敏史、既往病史与照护注意事项，预约康护服务时可以直接选择，服务者也能更有准备。</p>
      </div>
      <button type="button" class="btn btn-primary btn-sm" @click="openCreate"><Plus :size="15" /> 新增成员档案</button>
    </div>

    <div class="privacy-note">
      <ShieldCheck :size="17" />
      <p>健康档案仅在您主动选择用于订单时，向该订单的服务者展示必要信息，用于了解服务对象情况与保障安全。</p>
    </div>

    <div v-if="loading" class="family-grid">
      <div v-for="n in 2" :key="n" class="skeleton" style="height: 310px; border-radius: 19px"></div>
    </div>
    <EmptyState v-else-if="members.length === 0" title="还没有家庭成员档案" description="为家里需要照护的长者或自己建立一份健康档案，预约服务时会更省心。">
      <template #action>
        <button type="button" class="btn btn-primary btn-sm" @click="openCreate">建立第一份档案</button>
      </template>
    </EmptyState>
    <div v-else class="family-grid">
      <article v-for="member in members" :key="member.id" class="member-card">
        <div class="member-card__head">
          <span class="member-card__avatar">{{ member.name.slice(0, 1) }}</span>
          <div class="member-card__identity">
            <h3>{{ member.name }} <small>{{ member.relation }}</small></h3>
            <p>{{ member.gender }} · {{ member.age }} 岁 <span v-if="member.phone">· {{ member.phone }}</span></p>
          </div>
          <div class="member-card__actions">
            <button type="button" aria-label="编辑档案" title="编辑档案" @click="openEdit(member)"><Pencil :size="15" /></button>
            <button type="button" aria-label="删除档案" title="删除档案" @click="removeMember(member)"><Trash2 :size="15" /></button>
          </div>
        </div>
        <dl class="member-card__grid">
          <div class="wide">
            <dt><CircleAlert :size="13" /> 过敏史</dt>
            <dd>{{ member.allergies || '无已知过敏史' }}</dd>
          </div>
          <div class="wide">
            <dt><Stethoscope :size="13" /> 既往病史</dt>
            <dd>{{ member.medicalHistory || '暂无' }}</dd>
          </div>
          <div>
            <dt><PersonStanding :size="13" /> 行动能力</dt>
            <dd>{{ member.mobility || '行动自如' }}</dd>
          </div>
          <div>
            <dt><Phone :size="13" /> 联系电话</dt>
            <dd>{{ member.phone || '未填写' }}</dd>
          </div>
          <div class="wide care-note">
            <dt><HeartHandshake :size="13" /> 照护备注</dt>
            <dd>{{ member.careNotes || '暂无特殊照护备注' }}</dd>
          </div>
        </dl>
      </article>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑家庭成员档案' : '新增家庭成员档案'" width="620px" append-to-body :close-on-click-modal="false">
      <div class="form-grid">
        <div class="form-field">
          <label>姓名 <em>*</em></label>
          <el-input v-model="form.name" maxlength="20" placeholder="请输入姓名" />
        </div>
        <div class="form-field">
          <label>与本人关系 <em>*</em></label>
          <el-select v-model="form.relation" placeholder="请选择关系" style="width: 100%">
            <el-option v-for="item in relations" :key="item" :label="item" :value="item" />
          </el-select>
        </div>
        <div class="form-field">
          <label>性别 <em>*</em></label>
          <el-select v-model="form.gender" style="width: 100%">
            <el-option label="男" value="男" /><el-option label="女" value="女" />
          </el-select>
        </div>
        <div class="form-field">
          <label>年龄 <em>*</em></label>
          <el-input-number v-model="form.age" :min="0" :max="120" controls-position="right" style="width: 100%" />
        </div>
        <div class="form-field">
          <label>联系电话</label>
          <el-input v-model="form.phone" maxlength="11" placeholder="选填，方便服务者联系" />
        </div>
        <div class="form-field">
          <label>行动能力</label>
          <el-select v-model="form.mobility" style="width: 100%">
            <el-option v-for="item in mobilityOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </div>
        <div class="form-field full">
          <label>过敏史 <small>药物、食物或接触物过敏</small></label>
          <el-input v-model="form.allergies" maxlength="200" placeholder="例如：青霉素过敏；如无请填“无已知过敏史”" />
        </div>
        <div class="form-field full">
          <label>既往病史</label>
          <el-input v-model="form.medicalHistory" type="textarea" :rows="2" maxlength="500" placeholder="例如：高血压、糖尿病、手术史等" />
        </div>
        <div class="form-field full">
          <label>照护备注</label>
          <el-input v-model="form.careNotes" type="textarea" :rows="2" maxlength="500" placeholder="例如：夜间起夜需陪同、低盐饮食、吞咽较慢等" />
        </div>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="dialogVisible = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="saving" @click="save">{{ saving ? '保存中…' : '保存档案' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CircleAlert, HeartHandshake, Pencil, PersonStanding, Phone, Plus, ShieldCheck, Stethoscope, Trash2 } from 'lucide-vue-next'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { FamilyMember } from '@/types'

const loading = ref(true)
const members = ref<FamilyMember[]>([])
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const saving = ref(false)
const relations = ['本人', '父亲', '母亲', '配偶', '子女', '其他']
const mobilityOptions = ['行动自如', '需助行器短距离行走', '半失能，需一人协助', '卧床，需全程照护']
const form = reactive({
  name: '',
  relation: '本人',
  gender: '女',
  age: 30 as number | undefined,
  phone: '',
  allergies: '',
  medicalHistory: '',
  mobility: '行动自如',
  careNotes: '',
})

async function load() {
  loading.value = true
  try {
    members.value = await api.get<FamilyMember[]>('/auth/family')
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, {
    name: '',
    relation: '本人',
    gender: '女',
    age: 30,
    phone: '',
    allergies: '',
    medicalHistory: '',
    mobility: '行动自如',
    careNotes: '',
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(member: FamilyMember) {
  editingId.value = member.id
  Object.assign(form, {
    name: member.name,
    relation: member.relation,
    gender: member.gender,
    age: member.age,
    phone: member.phone || '',
    allergies: member.allergies || '',
    medicalHistory: member.medicalHistory || '',
    mobility: member.mobility || '行动自如',
    careNotes: member.careNotes || '',
  })
  dialogVisible.value = true
}

function validate(): string {
  if (!form.name.trim()) return '请输入姓名'
  if (form.age === undefined || form.age === null) return '请输入年龄'
  if (form.phone && !/^1[3-9]\d{9}$/.test(form.phone.trim())) return '联系电话格式不正确'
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
      name: form.name.trim(),
      relation: form.relation,
      gender: form.gender,
      age: form.age,
      phone: form.phone.trim(),
      allergies: form.allergies.trim(),
      medicalHistory: form.medicalHistory.trim(),
      mobility: form.mobility,
      careNotes: form.careNotes.trim(),
    }
    if (editingId.value) {
      await api.put(`/auth/family/${editingId.value}`, payload)
      ElMessage.success('健康档案已更新')
    } else {
      await api.post('/auth/family', payload)
      ElMessage.success('健康档案已建立')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function removeMember(member: FamilyMember) {
  try {
    await ElMessageBox.confirm(`确定删除「${member.name}（${member.relation}）」的健康档案吗？`, '删除健康档案', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await api.delete(`/auth/family/${member.id}`)
    ElMessage.success('健康档案已删除')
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
  flex-wrap: wrap;
  gap: 14px;
}

.account-panel__head h2 {
  margin: 8px 0 6px;
  font-size: 28px;
}

.account-panel__head p {
  color: var(--muted);
  font-size: 13px;
  line-height: 1.75;
}

.privacy-note {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px 14px;
  border-radius: 12px;
  background: var(--mint-2);
  color: var(--pine-soft);
}

.privacy-note svg {
  flex-shrink: 0;
  margin-top: 2px;
}

.privacy-note p {
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.7;
}

.family-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 15px;
}

.member-card {
  padding: 19px 19px 15px;
  border: 1px solid var(--line);
  border-radius: 19px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
}

.member-card__head {
  display: flex;
  align-items: center;
  gap: 11px;
}

.member-card__avatar {
  display: inline-grid;
  place-items: center;
  width: 46px;
  height: 46px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--mint);
  color: var(--pine);
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 600;
}

.member-card__identity {
  flex: 1;
  min-width: 0;
}

.member-card__identity h3 {
  font-size: 20px;
  line-height: 1.4;
}

.member-card__identity h3 small {
  margin-left: 5px;
  padding: 2px 7px;
  border-radius: 5px;
  background: var(--mint-2);
  color: var(--pine-soft);
  font-family: var(--font-sans);
  font-size: 10px;
  font-weight: 500;
  vertical-align: 2px;
}

.member-card__identity p {
  margin-top: 3px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.5;
}

.member-card__actions {
  display: flex;
  gap: 3px;
}

.member-card__actions button {
  display: inline-grid;
  place-items: center;
  width: 30px;
  height: 30px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: transparent;
  color: var(--muted);
}

.member-card__actions button:hover {
  color: var(--pine);
  background: var(--mint-2);
}

.member-card__actions button:last-child:hover {
  color: var(--coral-deep);
  background: var(--coral-soft);
}

.member-card__grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 11px 15px;
  margin: 15px 0 0;
  padding-top: 13px;
  border-top: 1px dashed var(--line-strong);
}

.member-card__grid > div.wide {
  grid-column: 1 / -1;
}

.member-card__grid dt {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 3px;
  color: var(--faint);
  font-size: 10px;
  font-weight: 500;
}

.member-card__grid dt svg {
  color: var(--pine-soft);
}

.member-card__grid dd {
  margin: 0;
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.75;
}

.care-note {
  padding: 9px 11px;
  border-radius: 9px;
  background: #f8f5ed;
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
  margin-left: 5px;
  color: var(--faint);
  font-size: 10px;
  font-weight: 400;
}

.form-field.full {
  grid-column: 1 / -1;
}

@media (max-width: 680px) {
  .family-grid {
    grid-template-columns: 1fr;
  }
}
</style>
