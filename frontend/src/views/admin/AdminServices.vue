<template>
  <div class="admin-page">
    <div class="page-heading">
      <div>
        <span class="eyebrow">SERVICE CATALOG</span>
        <h1>服务管理</h1>
        <p>维护康护服务的名称、价格、分类与上架状态，所有修改会实时反映到用户端。</p>
      </div>
      <button type="button" class="btn btn-primary btn-sm" @click="openCreate"><Plus :size="15" /> 新增服务</button>
    </div>

    <div class="table-panel">
      <div class="table-panel__head">
        <div class="toolbar">
          <el-input v-model="filters.keyword" placeholder="搜索服务名称、标签" clearable style="width: 220px" @keyup.enter="search">
            <template #prefix><Search :size="15" /></template>
          </el-input>
          <el-select v-model="filters.categoryId" placeholder="全部分类" clearable style="width: 140px" @change="search">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 120px" @change="search">
            <el-option label="已上架" :value="1" /><el-option label="已下架" :value="0" />
          </el-select>
          <button type="button" class="btn btn-primary btn-sm" @click="search">查询</button>
          <button type="button" class="btn btn-ghost btn-sm" @click="reset">重置</button>
        </div>
        <span class="table-count">共 {{ result.total }} 项服务</span>
      </div>

      <div v-loading="loading">
        <el-table :data="result.records" style="width: 100%">
          <el-table-column label="服务项目" min-width="245">
            <template #default="{ row }">
              <div class="service-cell">
                <span class="service-cell__art"><ArtPanel :cover-key="row.coverKey" size="sm" /></span>
                <div>
                  <div class="admin-cell-main">{{ row.name }}</div>
                  <div class="admin-cell-sub line-clamp-1">{{ row.subtitle }}</div>
                  <div class="cell-tags"><span v-for="tag in splitText(row.tags).slice(0, 3)" :key="tag">{{ tag }}</span></div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="分类" min-width="100">
            <template #default="{ row }"><span class="pill pill-soft">{{ row.categoryName }}</span></template>
          </el-table-column>
          <el-table-column label="价格 / 单位" min-width="124">
            <template #default="{ row }">
              <strong class="amount-cell">{{ money(row.price) }}</strong>
              <div class="admin-cell-sub">/ {{ row.unit }} <span v-if="row.originalPrice > row.price">原价 {{ money(row.originalPrice) }}</span></div>
            </template>
          </el-table-column>
          <el-table-column label="销量 / 评分" min-width="110">
            <template #default="{ row }">
              <div class="admin-cell-main">{{ row.sales.toLocaleString('zh-CN') }} 次</div>
              <div class="admin-cell-sub"><Star :size="11" fill="currentColor" /> {{ Number(row.rating).toFixed(1) }}</div>
            </template>
          </el-table-column>
          <el-table-column label="推荐" min-width="80" align="center">
            <template #default="{ row }"><span v-if="row.isFeatured === 1" class="pill pill-gold">首页推荐</span><span v-else class="muted-dash">—</span></template>
          </el-table-column>
          <el-table-column label="状态" min-width="94" align="center">
            <template #default="{ row }">
              <button type="button" class="status-toggle" :class="{ on: row.status === 1 }" @click="toggleStatus(row)">{{ row.status === 1 ? '已上架' : '已下架' }}</button>
            </template>
          </el-table-column>
          <el-table-column label="更新时间" min-width="125">
            <template #default="{ row }"><span class="date-cell">{{ formatDateTime(row.updatedAt).slice(0, 10) }}</span></template>
          </el-table-column>
          <el-table-column label="操作" width="92" align="center" fixed="right">
            <template #default="{ row }"><button type="button" class="text-link" @click="openEdit(row)"><Pencil :size="13" /> 编辑</button></template>
          </el-table-column>
        </el-table>
      </div>

      <div v-if="result.total > filters.size" class="table-panel__foot">
        <el-pagination v-model:current-page="filters.page" :page-size="filters.size" :total="result.total" layout="total, prev, pager, next" background @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑服务' : '新增服务'" width="760px" append-to-body :close-on-click-modal="false">
      <div class="form-grid">
        <div class="form-field">
          <label>服务名称 <em>*</em></label>
          <el-input v-model="form.name" maxlength="80" placeholder="例如：术后居家康复训练" />
        </div>
        <div class="form-field">
          <label>服务分类 <em>*</em></label>
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </div>
        <div class="form-field full">
          <label>服务副标题</label>
          <el-input v-model="form.subtitle" maxlength="150" placeholder="一句话说明服务特色" />
        </div>
        <div class="form-field">
          <label>现价（元）<em>*</em></label>
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="10" controls-position="right" style="width: 100%" />
        </div>
        <div class="form-field">
          <label>原价（元）</label>
          <el-input-number v-model="form.originalPrice" :min="0.01" :precision="2" :step="10" controls-position="right" style="width: 100%" />
        </div>
        <div class="form-field">
          <label>计价单位 <em>*</em></label>
          <el-input v-model="form.unit" maxlength="10" placeholder="次 / 小时 / 天" />
        </div>
        <div class="form-field">
          <label>服务时长（分钟）</label>
          <el-input-number v-model="form.duration" :min="1" :max="1440" controls-position="right" style="width: 100%" />
        </div>
        <div class="form-field">
          <label>封面主题 <em>*</em></label>
          <el-select v-model="form.coverKey" style="width: 100%">
            <el-option v-for="(label, key) in serviceCoverOptions" :key="key" :label="label" :value="key" />
          </el-select>
        </div>
        <div class="form-field">
          <label>评分</label>
          <el-input-number v-model="form.rating" :min="1" :max="5" :precision="1" :step="0.1" controls-position="right" style="width: 100%" />
        </div>
        <div class="form-field full">
          <label>服务标签 <small>英文逗号分隔，用于卡片展示和搜索</small></label>
          <el-input v-model="form.tags" maxlength="200" placeholder="护士上门,术后护理,一对一" />
        </div>
        <div class="form-field full">
          <label>服务说明 <em>*</em></label>
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="1200" placeholder="详细介绍服务内容、适用情况与注意事项" />
        </div>
        <div class="form-field full">
          <label>适合人群</label>
          <el-input v-model="form.suitableFor" maxlength="400" placeholder="例如：术后恢复期人群、行动不便长者" />
        </div>
        <div class="form-field full">
          <label>服务内容 <small>用竖线 | 分隔各项内容</small></label>
          <el-input v-model="form.serviceScope" type="textarea" :rows="2" placeholder="伤口评估|无菌换药|敷料指导" />
        </div>
        <div class="form-field full">
          <label>服务流程 <small>用竖线 | 分隔各步骤</small></label>
          <el-input v-model="form.steps" type="textarea" :rows="2" placeholder="在线预约|护士评估|上门服务|健康回访" />
        </div>
        <div class="form-field switch-field">
          <label>上架状态</label>
          <div><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" /></div>
        </div>
        <div class="form-field switch-field">
          <label>首页推荐</label>
          <div><el-switch v-model="form.isFeatured" :active-value="1" :inactive-value="0" active-text="推荐" inactive-text="不推荐" /></div>
        </div>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="dialogVisible = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="saving" @click="save">{{ saving ? '保存中…' : '保存服务' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Pencil, Plus, Search, Star } from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import { api } from '@/api/http'
import type { Category, PageResult, ServiceItem } from '@/types'
import { formatDateTime, money, splitText } from '@/utils/format'

const loading = ref(true)
const saving = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const categories = ref<Category[]>([])
const result = ref<PageResult<ServiceItem>>({ records: [], total: 0, page: 1, size: 8 })
const filters = reactive({ keyword: '', categoryId: undefined as number | undefined, status: undefined as number | undefined, page: 1, size: 8 })

const serviceCoverOptions: Record<string, string> = {
  wound: '伤口 / 换药', blood: '采血 / 检验', catheter: '管路护理', followup: '慢病随访',
  rehab: '康复训练', mobility: '偏瘫康复', postpartum: '产后修复', doula: '月嫂照护',
  bath: '助浴照护', escort: '就医陪诊', cleaning: '居家保洁', organize: '收纳整理',
  appliance: '家电清洗', kitchen: '油烟机清洗', care: '通用康护',
}

const form = reactive({
  categoryId: 1,
  name: '',
  subtitle: '',
  description: '',
  price: 128,
  originalPrice: 158,
  unit: '次',
  duration: 60,
  suitableFor: '',
  serviceScope: '',
  steps: '在线预约|服务前沟通|专业上门|服务后回访',
  coverKey: 'care',
  tags: '',
  rating: 5,
  status: 1,
  isFeatured: 0,
})

async function load() {
  loading.value = true
  try {
    result.value = await api.get<PageResult<ServiceItem>>('/catalog/admin/services', {
      keyword: filters.keyword.trim() || undefined,
      categoryId: filters.categoryId,
      status: filters.status,
      page: filters.page,
      size: filters.size,
    })
  } finally {
    loading.value = false
  }
}

function search() {
  filters.page = 1
  load()
}

function reset() {
  filters.keyword = ''
  filters.categoryId = undefined
  filters.status = undefined
  filters.page = 1
  load()
}

function resetForm() {
  Object.assign(form, {
    categoryId: categories.value[0]?.id || 1, name: '', subtitle: '', description: '',
    price: 128, originalPrice: 158, unit: '次', duration: 60, suitableFor: '',
    serviceScope: '', steps: '在线预约|服务前沟通|专业上门|服务后回访', coverKey: 'care',
    tags: '', rating: 5, status: 1, isFeatured: 0,
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: ServiceItem) {
  editingId.value = row.id
  Object.assign(form, {
    categoryId: row.categoryId,
    name: row.name,
    subtitle: row.subtitle || '',
    description: row.description || '',
    price: Number(row.price),
    originalPrice: Number(row.originalPrice),
    unit: row.unit,
    duration: row.duration || 60,
    suitableFor: row.suitableFor || '',
    serviceScope: row.serviceScope || '',
    steps: row.steps || '',
    coverKey: row.coverKey || 'care',
    tags: row.tags || '',
    rating: Number(row.rating),
    status: row.status,
    isFeatured: row.isFeatured,
  })
  dialogVisible.value = true
}

function validate(): string {
  if (!form.name.trim()) return '请填写服务名称'
  if (!form.subtitle.trim()) return '请填写服务副标题'
  if (!form.description.trim()) return '请填写服务说明'
  if (!form.unit.trim()) return '请填写计价单位'
  if (!form.tags.trim()) return '请填写至少一个服务标签'
  if (!form.price || form.price <= 0) return '现价必须大于 0'
  if (!form.serviceScope.trim()) return '请填写服务内容'
  if (!form.steps.trim()) return '请填写服务流程'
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
      ...form,
      name: form.name.trim(),
      subtitle: form.subtitle.trim(),
      description: form.description.trim(),
      unit: form.unit.trim(),
      tags: form.tags.trim(),
      originalPrice: form.originalPrice || form.price,
    }
    if (editingId.value) {
      await api.put(`/catalog/admin/services/${editingId.value}`, payload)
      ElMessage.success('服务已更新')
    } else {
      await api.post('/catalog/admin/services', payload)
      ElMessage.success('服务已创建')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row: ServiceItem) {
  const next = row.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(
      next === 0 ? `下架「${row.name}」后，用户将无法再预约该服务。` : `重新上架「${row.name}」并恢复用户端展示。`,
      next === 0 ? '下架服务' : '上架服务',
      { confirmButtonText: next === 0 ? '确认下架' : '确认上架', cancelButtonText: '取消', type: 'warning' },
    )
    const updated = await api.patch<ServiceItem>(`/catalog/admin/services/${row.id}/status`, { status: next })
    row.status = updated.status
    ElMessage.success(next === 1 ? '服务已上架' : '服务已下架')
  } catch {
    // 用户取消
  }
}

onMounted(async () => {
  categories.value = await api.get<Category[]>('/catalog/categories', { type: 'service' })
  await load()
})
</script>

<style scoped>
.table-count {
  color: var(--muted);
  font-size: 12px;
}

.service-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.service-cell__art {
  width: 58px;
  height: 54px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 10px;
}

.service-cell__art :deep(.art-panel) {
  min-height: 100%;
}

.service-cell > div {
  min-width: 0;
}

.cell-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin-top: 4px;
}

.cell-tags span {
  padding: 1px 5px;
  border-radius: 4px;
  background: #f2f2ed;
  color: var(--muted);
  font-size: 9px;
  line-height: 1.6;
}

.amount-cell {
  color: var(--coral-deep);
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 600;
}

.admin-cell-sub svg {
  display: inline;
  margin-right: 2px;
  color: #ad8746;
  vertical-align: -1px;
}

.muted-dash {
  color: var(--faint);
}

.status-toggle {
  padding: 4px 10px;
  border: none;
  border-radius: 999px;
  background: #ecece8;
  color: var(--muted);
  font-size: 11px;
  font-weight: 500;
  transition: background 0.2s ease;
}

.status-toggle.on {
  background: #e0eee5;
  color: #2f6f55;
}

.status-toggle:hover {
  filter: brightness(0.97);
}

.date-cell {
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

.switch-field > div {
  padding-top: 5px;
}

.table-panel :deep(.el-table__inner-wrapper::before) {
  display: none;
}
</style>
