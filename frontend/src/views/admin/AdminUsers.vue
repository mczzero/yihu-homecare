<template>
  <div class="admin-page">
    <div class="page-heading">
      <div>
        <span class="eyebrow">USER MANAGEMENT</span>
        <h1>用户管理</h1>
        <p>查看平台注册用户与角色。客户账号可在此启用或停用，服务者账号请在“服务者管理”中启停。</p>
      </div>
    </div>

    <div class="table-panel">
      <div class="table-panel__head">
        <div class="toolbar">
          <el-input v-model="filters.keyword" placeholder="搜索用户名、称呼、手机号" clearable style="width: 240px" @keyup.enter="search">
            <template #prefix><Search :size="15" /></template>
          </el-input>
          <el-select v-model="filters.role" placeholder="全部角色" clearable style="width: 130px" @change="search">
            <el-option label="客户" value="CUSTOMER" /><el-option label="服务者" value="STAFF" /><el-option label="管理员" value="ADMIN" />
          </el-select>
          <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 120px" @change="search">
            <el-option label="启用" :value="1" /><el-option label="停用" :value="0" />
          </el-select>
          <button type="button" class="btn btn-primary btn-sm" @click="search">查询</button>
          <button type="button" class="btn btn-ghost btn-sm" @click="reset">重置</button>
        </div>
        <span class="table-count">共 {{ result.total }} 个账号</span>
      </div>

      <div v-loading="loading">
        <el-table :data="result.records" style="width: 100%">
          <el-table-column label="用户" min-width="210">
            <template #default="{ row }">
              <div class="user-cell">
                <span class="user-cell__avatar" :class="`role-${row.role.toLowerCase()}`">{{ row.nickname.slice(0, 1) }}</span>
                <div>
                  <div class="admin-cell-main">{{ row.nickname }} <small v-if="row.id === userStore.user?.id" class="self-tag">当前账号</small></div>
                  <div class="admin-cell-sub">@{{ row.username }} · ID {{ row.id }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="角色" min-width="100">
            <template #default="{ row }">
              <span class="role-pill" :class="`role-pill--${row.role.toLowerCase()}`">{{ roleLabel(row.role) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="手机号" min-width="130">
            <template #default="{ row }"><span class="phone-cell">{{ row.phone }}</span></template>
          </el-table-column>
          <el-table-column label="注册时间" min-width="135">
            <template #default="{ row }"><span class="date-cell">{{ formatDateTime(row.createdAt) }}</span></template>
          </el-table-column>
          <el-table-column label="账号状态" min-width="110" align="center">
            <template #default="{ row }">
              <button
                v-if="row.role === 'CUSTOMER'"
                type="button"
                class="status-toggle"
                :class="{ on: row.status === 1 }"
                @click="toggleStatus(row)"
              >{{ row.status === 1 ? '已启用' : '已停用' }}</button>
              <span v-else class="status-fixed" :class="{ off: row.status === 0 }">{{ row.status === 1 ? '正常' : '已停用' }} · 其他入口管理</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="118" align="center">
            <template #default="{ row }">
              <router-link v-if="row.role === 'CUSTOMER'" :to="{ path: '/admin/orders', query: { keyword: row.nickname } }" class="text-link">查看订单</router-link>
              <router-link v-else-if="row.role === 'STAFF'" to="/admin/caregivers" class="text-link">服务者管理</router-link>
              <span v-else class="muted-dash">—</span>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-if="result.total > filters.size" class="table-panel__foot">
        <el-pagination v-model:current-page="filters.page" :page-size="filters.size" :total="result.total" layout="total, prev, pager, next" background @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from 'lucide-vue-next'
import { api } from '@/api/http'
import type { PageResult, UserInfo } from '@/types'
import { formatDateTime } from '@/utils/format'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(true)
const result = ref<PageResult<UserInfo>>({ records: [], total: 0, page: 1, size: 10 })
const filters = reactive({ keyword: '', role: '', status: undefined as number | undefined, page: 1, size: 10 })

function roleLabel(role: string) {
  return role === 'CUSTOMER' ? '客户' : role === 'STAFF' ? '服务者' : '管理员'
}

async function load() {
  loading.value = true
  try {
    result.value = await api.get<PageResult<UserInfo>>('/auth/admin/users', {
      keyword: filters.keyword.trim() || undefined,
      role: filters.role || undefined,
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
  filters.role = ''
  filters.status = undefined
  filters.page = 1
  load()
}

async function toggleStatus(user: UserInfo) {
  const next = user.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(
      next === 0 ? `停用客户「${user.nickname}」后，该账号将无法登录平台。` : `恢复客户「${user.nickname}」的登录与下单权限。`,
      next === 0 ? '停用客户账号' : '启用客户账号',
      { confirmButtonText: next === 0 ? '确认停用' : '确认启用', cancelButtonText: '取消', type: 'warning' },
    )
    await api.patch(`/auth/admin/users/${user.id}/status`, { status: next })
    user.status = next
    ElMessage.success(next === 1 ? '客户账号已启用' : '客户账号已停用')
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

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-cell__avatar {
  display: inline-grid;
  place-items: center;
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  border-radius: 50%;
  font-family: var(--font-display);
  font-size: 15px;
  font-weight: 600;
}

.role-customer { background: var(--mint); color: var(--pine); }
.role-staff { background: var(--coral-soft); color: var(--coral-deep); }
.role-admin { background: var(--gold-soft); color: #806033; }

.self-tag {
  margin-left: 4px;
  padding: 1px 5px;
  border-radius: 4px;
  background: var(--mint-2);
  color: var(--pine-soft);
  font-size: 9px;
  font-weight: 400;
}

.role-pill {
  display: inline-flex;
  padding: 3px 9px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 500;
}

.role-pill--customer { background: var(--mint-2); color: var(--pine-soft); }
.role-pill--staff { background: var(--coral-soft); color: var(--coral-deep); }
.role-pill--admin { background: var(--gold-soft); color: #866533; }

.phone-cell,
.date-cell {
  color: var(--muted);
  font-size: 12px;
}

.status-toggle {
  padding: 4px 11px;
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

.status-fixed {
  color: var(--faint);
  font-size: 10px;
  line-height: 1.5;
}

.status-fixed.off {
  color: var(--coral-deep);
}

.muted-dash {
  color: var(--faint);
}

.table-panel :deep(.el-table__inner-wrapper::before) {
  display: none;
}
</style>
