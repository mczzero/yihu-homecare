<template>
  <div class="admin-page">
    <div class="page-heading">
      <div>
        <span class="eyebrow">PRODUCT CATALOG</span>
        <h1>商品管理</h1>
        <p>维护健康商城商品、库存与上下架状态。用户下单时库存实时锁定，退款通过后自动回补。</p>
      </div>
      <button type="button" class="btn btn-primary btn-sm" @click="openCreate"><Plus :size="15" /> 新增商品</button>
    </div>

    <div class="table-panel">
      <div class="table-panel__head">
        <div class="toolbar">
          <el-input v-model="filters.keyword" placeholder="搜索商品名称、标签" clearable style="width: 220px" @keyup.enter="search">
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
        <span class="table-count">共 {{ result.total }} 件商品</span>
      </div>

      <div v-loading="loading">
        <el-table :data="result.records" style="width: 100%">
          <el-table-column label="商品" min-width="245">
            <template #default="{ row }">
              <div class="product-cell">
                <span class="product-cell__art"><ArtPanel :cover-key="row.coverKey" size="sm" /></span>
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
          <el-table-column label="价格" min-width="112">
            <template #default="{ row }">
              <strong class="amount-cell">{{ money(row.price) }}</strong>
              <div class="admin-cell-sub">/ {{ row.unit }} <span v-if="row.originalPrice > row.price">原价 {{ money(row.originalPrice) }}</span></div>
            </template>
          </el-table-column>
          <el-table-column label="库存" min-width="110">
            <template #default="{ row }">
              <strong class="stock-cell" :class="{ low: row.stock <= 10, empty: row.stock === 0 }">{{ row.stock === 0 ? '售罄' : row.stock }}</strong>
              <div class="admin-cell-sub">{{ row.stock > 0 && row.stock <= 10 ? '库存偏低，建议补货' : row.stock > 10 ? '库存正常' : '请及时补货' }}</div>
            </template>
          </el-table-column>
          <el-table-column label="累计销量" min-width="86">
            <template #default="{ row }"><span class="sales-cell">{{ row.sales.toLocaleString('zh-CN') }}</span></template>
          </el-table-column>
          <el-table-column label="推荐" min-width="80" align="center">
            <template #default="{ row }"><span v-if="row.isFeatured === 1" class="pill pill-gold">首页推荐</span><span v-else class="muted-dash">—</span></template>
          </el-table-column>
          <el-table-column label="状态" min-width="90" align="center">
            <template #default="{ row }">
              <button type="button" class="status-toggle" :class="{ on: row.status === 1 }" @click="toggleStatus(row)">{{ row.status === 1 ? '已上架' : '已下架' }}</button>
            </template>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑商品' : '新增商品'" width="700px" append-to-body :close-on-click-modal="false">
      <div class="form-grid">
        <div class="form-field">
          <label>商品名称 <em>*</em></label>
          <el-input v-model="form.name" maxlength="80" placeholder="例如：上臂式电子血压计" />
        </div>
        <div class="form-field">
          <label>商品分类 <em>*</em></label>
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </div>
        <div class="form-field full">
          <label>商品副标题</label>
          <el-input v-model="form.subtitle" maxlength="150" placeholder="一句话说明商品特点" />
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
          <label>库存数量 <em>*</em></label>
          <el-input-number v-model="form.stock" :min="0" :max="99999" controls-position="right" style="width: 100%" />
        </div>
        <div class="form-field">
          <label>计价单位 <em>*</em></label>
          <el-input v-model="form.unit" maxlength="10" placeholder="台 / 包 / 罐 / 辆" />
        </div>
        <div class="form-field">
          <label>封面主题 <em>*</em></label>
          <el-select v-model="form.coverKey" style="width: 100%">
            <el-option v-for="(label, key) in productCoverOptions" :key="key" :label="label" :value="key" />
          </el-select>
        </div>
        <div class="form-field">
          <label>上架状态</label>
          <div class="switch-line"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" /></div>
        </div>
        <div class="form-field full">
          <label>商品标签 <small>英文逗号分隔</small></label>
          <el-input v-model="form.tags" maxlength="200" placeholder="品质严选,居家常备" />
        </div>
        <div class="form-field full">
          <label>商品说明 <em>*</em></label>
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="1500" placeholder="介绍商品特点、适用场景与使用注意事项" />
        </div>
        <div class="form-field switch-field">
          <label>首页推荐</label>
          <div><el-switch v-model="form.isFeatured" :active-value="1" :inactive-value="0" active-text="推荐" inactive-text="不推荐" /></div>
        </div>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="dialogVisible = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="saving" @click="save">{{ saving ? '保存中…' : '保存商品' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Pencil, Plus, Search } from 'lucide-vue-next'
import ArtPanel from '@/components/ArtPanel.vue'
import { api } from '@/api/http'
import type { Category, PageResult, Product } from '@/types'
import { money, splitText } from '@/utils/format'

const loading = ref(true)
const saving = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const categories = ref<Category[]>([])
const result = ref<PageResult<Product>>({ records: [], total: 0, page: 1, size: 8 })
const filters = reactive({ keyword: '', categoryId: undefined as number | undefined, status: undefined as number | undefined, page: 1, size: 8 })

const productCoverOptions: Record<string, string> = {
  wheelchair: '轮椅 / 辅具', nursingbed: '护理床', oxygen: '制氧机', bpmonitor: '血压计', glucose: '血糖仪',
  pads: '护理垫', dressing: '护理耗材', airbed: '气垫床', milk: '营养奶粉', protein: '蛋白粉',
  diaper: '纸尿裤', showerchair: '洗澡椅', pillbox: '提醒药盒', supplies: '通用好物',
}

const form = reactive({
  categoryId: 1,
  name: '',
  subtitle: '',
  description: '',
  price: 99,
  originalPrice: 129,
  stock: 20,
  unit: '件',
  coverKey: 'supplies',
  tags: '',
  status: 1,
  isFeatured: 0,
})

async function load() {
  loading.value = true
  try {
    result.value = await api.get<PageResult<Product>>('/catalog/admin/products', {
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
    price: 99, originalPrice: 129, stock: 20, unit: '件', coverKey: 'supplies', tags: '', status: 1, isFeatured: 0,
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: Product) {
  editingId.value = row.id
  Object.assign(form, {
    categoryId: row.categoryId,
    name: row.name,
    subtitle: row.subtitle || '',
    description: row.description || '',
    price: Number(row.price),
    originalPrice: Number(row.originalPrice),
    stock: row.stock,
    unit: row.unit,
    coverKey: row.coverKey || 'supplies',
    tags: row.tags || '',
    status: row.status,
    isFeatured: row.isFeatured,
  })
  dialogVisible.value = true
}

function validate(): string {
  if (!form.name.trim()) return '请填写商品名称'
  if (!form.description.trim()) return '请填写商品说明'
  if (!form.unit.trim()) return '请填写计价单位'
  if (!form.price || form.price <= 0) return '现价必须大于 0'
  if (form.stock < 0 || !Number.isInteger(form.stock)) return '库存需为不小于 0 的整数'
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
      tags: form.tags.trim() || '品质严选,居家常备',
      originalPrice: form.originalPrice || form.price,
    }
    if (editingId.value) {
      await api.put(`/catalog/admin/products/${editingId.value}`, payload)
      ElMessage.success('商品已更新')
    } else {
      await api.post('/catalog/admin/products', payload)
      ElMessage.success('商品已创建')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row: Product) {
  const next = row.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(
      next === 0 ? `下架「${row.name}」后，用户将无法在健康商城看到或购买该商品。` : `重新上架「${row.name}」并恢复用户端展示。`,
      next === 0 ? '下架商品' : '上架商品',
      { confirmButtonText: next === 0 ? '确认下架' : '确认上架', cancelButtonText: '取消', type: 'warning' },
    )
    const updated = await api.patch<Product>(`/catalog/admin/products/${row.id}/status`, { status: next })
    row.status = updated.status
    ElMessage.success(next === 1 ? '商品已上架' : '商品已下架')
  } catch {
    // 用户取消
  }
}

onMounted(async () => {
  categories.value = await api.get<Category[]>('/catalog/categories', { type: 'product' })
  await load()
})
</script>

<style scoped>
.table-count {
  color: var(--muted);
  font-size: 12px;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-cell__art {
  width: 58px;
  height: 54px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 10px;
}

.product-cell__art :deep(.art-panel) {
  min-height: 100%;
}

.product-cell > div {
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

.stock-cell {
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 17px;
  font-weight: 600;
}

.stock-cell.low {
  color: var(--coral-deep);
}

.stock-cell.empty {
  color: var(--muted);
}

.sales-cell {
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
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
}

.status-toggle.on {
  background: #e0eee5;
  color: #2f6f55;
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

.switch-line {
  padding-top: 6px;
}

.table-panel :deep(.el-table__inner-wrapper::before) {
  display: none;
}
</style>
