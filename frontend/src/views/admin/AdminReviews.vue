<template>
  <div class="admin-page">
    <div class="page-heading">
      <div>
        <span class="eyebrow">REVIEW MANAGEMENT</span>
        <h1>评价管理</h1>
        <p>真实评价是家庭选择服务的重要参考。您可以回复评价，或在核实不当内容后隐藏该评价。</p>
      </div>
    </div>

    <div class="table-panel">
      <div class="table-panel__head">
        <div class="toolbar">
          <el-input v-model="filters.keyword" placeholder="搜索评价内容、用户、服务项目" clearable style="width: 270px" @keyup.enter="search">
            <template #prefix><Search :size="15" /></template>
          </el-input>
          <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 130px" @change="search">
            <el-option label="已显示" :value="1" /><el-option label="已隐藏" :value="0" />
          </el-select>
          <button type="button" class="btn btn-primary btn-sm" @click="search">查询</button>
          <button type="button" class="btn btn-ghost btn-sm" @click="reset">重置</button>
        </div>
        <span class="table-count">共 {{ result.total }} 条评价</span>
      </div>

      <div v-if="loading" class="review-admin-grid" style="padding: 20px">
        <div v-for="n in 4" :key="n" class="skeleton" style="height: 210px; border-radius: 15px"></div>
      </div>
      <EmptyState v-else-if="result.records.length === 0" title="没有找到评价" description="调整筛选条件，或等待客户在订单完成后提交评价。" />
      <div v-else class="review-admin-grid">
        <article v-for="review in result.records" :key="review.id" class="review-admin-card" :class="{ hidden: review.status === 0 }">
          <div class="review-admin-card__head">
            <span class="review-avatar">{{ review.userName.slice(0, 1) }}</span>
            <div>
              <strong>{{ review.userName }}</strong>
              <small>{{ formatDateTime(review.createdAt) }} · 订单 {{ review.orderId }}</small>
            </div>
            <span class="review-state" :class="{ off: review.status === 0 }">{{ review.status === 1 ? '已显示' : '已隐藏' }}</span>
          </div>
          <div class="review-admin-card__item">
            <span class="pill pill-soft">{{ itemTypeLabel(review.itemType) }}</span>
            <strong>{{ review.itemName }}</strong>
            <span class="review-stars"><Star v-for="n in review.rating" :key="n" :size="12" fill="currentColor" /> {{ review.rating }}.0</span>
          </div>
          <p class="review-admin-card__content">{{ review.content }}</p>
          <div v-if="splitText(review.tags).length > 0" class="review-admin-card__tags">
            <span v-for="tag in splitText(review.tags)" :key="tag">{{ tag }}</span>
          </div>
          <div v-if="review.reply" class="review-admin-card__reply">
            <strong>平台回复</strong>
            <p>{{ review.reply }}</p>
          </div>
          <div class="review-admin-card__actions">
            <button type="button" class="text-link" @click="openReply(review)"><MessageSquareText :size="14" /> {{ review.reply ? '修改回复' : '回复评价' }}</button>
            <button type="button" class="text-link" :class="{ danger: review.status === 1 }" @click="toggleStatus(review)">
              <EyeOff v-if="review.status === 1" :size="14" /><Eye v-else :size="14" /> {{ review.status === 1 ? '隐藏评价' : '恢复显示' }}
            </button>
          </div>
        </article>
      </div>

      <div v-if="result.total > filters.size" class="table-panel__foot">
        <el-pagination v-model:current-page="filters.page" :page-size="filters.size" :total="result.total" layout="total, prev, pager, next" background @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="replyDialog" title="回复客户评价" width="520px" append-to-body :close-on-click-modal="false">
      <div class="reply-dialog">
        <div class="reply-quote">
          <span>{{ currentReview?.userName }} 的评价 · {{ currentReview?.itemName }}</span>
          <p>{{ currentReview?.content }}</p>
        </div>
        <label class="dialog-label" for="admin-reply">回复内容 <em>*</em></label>
        <textarea id="admin-reply" v-model="replyContent" maxlength="500" rows="4" placeholder="用温和、具体的语言回应客户，避免涉及个人隐私或医疗诊断承诺…"></textarea>
        <span class="dialog-count">{{ replyContent.length }} / 500</span>
      </div>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="replyDialog = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="saving" @click="saveReply">{{ saving ? '发布中…' : '发布回复' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Eye, EyeOff, MessageSquareText, Search, Star } from 'lucide-vue-next'
import EmptyState from '@/components/EmptyState.vue'
import { api } from '@/api/http'
import type { PageResult, Review } from '@/types'
import { formatDateTime, itemTypeLabel, splitText } from '@/utils/format'

const loading = ref(true)
const saving = ref(false)
const replyDialog = ref(false)
const currentReview = ref<Review | null>(null)
const replyContent = ref('')
const result = ref<PageResult<Review>>({ records: [], total: 0, page: 1, size: 8 })
const filters = reactive({ keyword: '', status: undefined as number | undefined, page: 1, size: 8 })

async function load() {
  loading.value = true
  try {
    result.value = await api.get<PageResult<Review>>('/trade/admin/reviews', {
      keyword: filters.keyword.trim() || undefined,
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
  filters.status = undefined
  filters.page = 1
  load()
}

function openReply(review: Review) {
  currentReview.value = review
  replyContent.value = review.reply || ''
  replyDialog.value = true
}

async function saveReply() {
  if (!currentReview.value) return
  if (replyContent.value.trim().length < 2) {
    ElMessage.warning('请填写回复内容')
    return
  }
  if (saving.value) return
  saving.value = true
  try {
    const updated = await api.put<Review>(`/trade/admin/reviews/${currentReview.value.id}/reply`, { reply: replyContent.value.trim() })
    currentReview.value.reply = updated.reply
    const row = result.value.records.find((r) => r.id === updated.id)
    if (row) row.reply = updated.reply
    replyDialog.value = false
    ElMessage.success('评价回复已发布')
  } finally {
    saving.value = false
  }
}

async function toggleStatus(review: Review) {
  const next = review.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(
      next === 0 ? '隐藏后，该评价将不会在用户端服务或套餐详情中展示，但仍保留在后台记录中。' : '恢复后，该评价将重新在用户端展示。',
      next === 0 ? '隐藏评价' : '恢复显示评价',
      { confirmButtonText: next === 0 ? '确认隐藏' : '确认恢复', cancelButtonText: '取消', type: 'warning' },
    )
    const updated = await api.patch<Review>(`/trade/admin/reviews/${review.id}/status`, { status: next })
    review.status = updated.status
    ElMessage.success(next === 1 ? '评价已恢复显示' : '评价已隐藏')
  } catch {
    // 用户取消
  }
}

onMounted(load)
</script>

<style scoped>
.table-count {
  color: var(--muted);
  font-size: 12px;
}

.review-admin-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  padding: 18px;
  background: #f8f6f0;
}

.review-admin-card {
  display: flex;
  flex-direction: column;
  padding: 17px 17px 13px;
  border: 1px solid var(--line);
  border-radius: 16px;
  background: var(--paper);
}

.review-admin-card.hidden {
  background: #f6f4ef;
  opacity: 0.78;
}

.review-admin-card__head {
  display: flex;
  align-items: center;
  gap: 9px;
}

.review-avatar {
  display: inline-grid;
  place-items: center;
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--mint);
  color: var(--pine);
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
}

.review-admin-card__head > div {
  flex: 1;
  min-width: 0;
}

.review-admin-card__head strong {
  display: block;
  color: var(--ink);
  font-size: 12px;
  line-height: 1.5;
}

.review-admin-card__head small {
  display: block;
  color: var(--faint);
  font-size: 10px;
  line-height: 1.5;
}

.review-state {
  flex-shrink: 0;
  padding: 3px 8px;
  border-radius: 999px;
  background: #e0eee5;
  color: #2f6f55;
  font-size: 10px;
  font-weight: 500;
}

.review-state.off {
  background: #e9e9e5;
  color: var(--muted);
}

.review-admin-card__item {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px 8px;
  margin: 12px 0 8px;
  padding: 8px 10px;
  border-radius: 9px;
  background: #f8f7f2;
}

.review-admin-card__item .pill {
  padding: 1px 6px;
  font-size: 9px;
}

.review-admin-card__item strong {
  color: var(--ink-2);
  font-size: 11px;
  font-weight: 500;
}

.review-stars {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  margin-left: auto;
  color: #c49450;
  font-family: var(--font-display);
  font-size: 12px;
  font-weight: 600;
}

.review-admin-card__content {
  flex: 1;
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.85;
}

.review-admin-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 8px;
}

.review-admin-card__tags span {
  padding: 2px 7px;
  border-radius: 5px;
  background: var(--mint-2);
  color: var(--pine-soft);
  font-size: 10px;
}

.review-admin-card__reply {
  margin-top: 10px;
  padding: 9px 11px;
  border-left: 2px solid var(--gold);
  border-radius: 0 8px 8px 0;
  background: #faf5ec;
}

.review-admin-card__reply strong {
  display: block;
  color: #896834;
  font-size: 10px;
}

.review-admin-card__reply p {
  margin-top: 2px;
  color: var(--ink-2);
  font-size: 11px;
  line-height: 1.7;
}

.review-admin-card__actions {
  display: flex;
  gap: 17px;
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid var(--line);
}

.review-admin-card__actions .text-link {
  font-size: 11px;
  font-weight: 500;
}

.review-admin-card__actions .danger {
  color: var(--coral-deep);
}

.reply-quote {
  margin-bottom: 13px;
  padding: 11px 12px;
  border-radius: 10px;
  background: #f9f6ef;
}

.reply-quote span {
  display: block;
  margin-bottom: 3px;
  color: var(--faint);
  font-size: 10px;
}

.reply-quote p {
  color: var(--ink-2);
  font-size: 12px;
  line-height: 1.75;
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

.reply-dialog textarea {
  width: 100%;
  padding: 11px 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  outline: none;
  background: #fffefb;
  color: var(--ink);
  font-size: 12px;
  line-height: 1.75;
  resize: vertical;
}

.reply-dialog textarea:focus {
  border-color: var(--pine);
}

.dialog-count {
  display: block;
  margin-top: 4px;
  color: var(--faint);
  font-size: 10px;
  text-align: right;
}

@media (max-width: 920px) {
  .review-admin-grid {
    grid-template-columns: 1fr;
  }
}
</style>
