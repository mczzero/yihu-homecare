<template>
  <div class="account-panel">
    <div class="account-panel__head">
      <span class="eyebrow">MY PROFILE</span>
      <h2>个人资料</h2>
      <p>保持联系信息准确，康护顾问才能在上门安排有变化时及时联系到您。</p>
    </div>

    <section class="panel panel-pad profile-head">
      <span class="profile-avatar">{{ initial }}</span>
      <div class="profile-head__identity">
        <h3>{{ userStore.user?.nickname || '颐护用户' }}</h3>
        <p>@{{ userStore.user?.username }} <i></i> {{ roleLabel }}</p>
      </div>
      <span class="pill pill-soft">已加入 {{ joinedText }}</span>
    </section>

    <section class="panel panel-pad">
      <div class="panel-title-row">
        <h3>基本资料</h3>
      </div>
      <div class="form-grid">
        <el-form-item label="称呼">
          <el-input v-model.trim="profileForm.nickname" maxlength="20" placeholder="请输入您的称呼" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model.trim="profileForm.phone" maxlength="11" placeholder="请输入 11 位手机号" />
        </el-form-item>
        <el-form-item label="登录账号">
          <el-input :model-value="userStore.user?.username" disabled />
        </el-form-item>
        <el-form-item label="账号角色">
          <el-input :model-value="roleLabel" disabled />
        </el-form-item>
      </div>
      <div class="form-actions">
        <button type="button" class="btn btn-primary" :disabled="savingProfile" @click="saveProfile">{{ savingProfile ? '保存中…' : '保存个人资料' }}</button>
      </div>
    </section>

    <section class="panel panel-pad">
      <div class="panel-title-row">
        <h3>修改登录密码</h3>
        <span class="panel-hint"><LockKeyhole :size="14" /> 建议定期更换密码</span>
      </div>
      <div class="form-grid">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password autocomplete="current-password" placeholder="请输入当前登录密码" />
        </el-form-item>
        <div></div>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password autocomplete="new-password" placeholder="6-30 位新密码" />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password autocomplete="new-password" placeholder="请再次输入新密码" />
        </el-form-item>
      </div>
      <div class="form-actions">
        <button type="button" class="btn btn-outline" :disabled="savingPassword" @click="changePassword">{{ savingPassword ? '提交中…' : '更新登录密码' }}</button>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { LockKeyhole } from 'lucide-vue-next'
import { api } from '@/api/http'
import type { UserInfo } from '@/types'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const profileForm = reactive({ nickname: '', phone: '' })
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const savingProfile = ref(false)
const savingPassword = ref(false)

const initial = computed(() => userStore.user?.nickname?.slice(0, 1) || '颐')
const roleLabel = computed(() => (userStore.user?.role === 'CUSTOMER' ? '颐护会员' : userStore.user?.role === 'ADMIN' ? '平台管理员' : '康护服务者'))
const joinedText = computed(() => {
  const raw = userStore.user?.createdAt
  return raw ? `${raw.slice(0, 4)} 年 ${Number(raw.slice(5, 7))} 月` : '—'
})

function fillForm() {
  profileForm.nickname = userStore.user?.nickname || ''
  profileForm.phone = userStore.user?.phone || ''
}

async function saveProfile() {
  if (!profileForm.nickname) {
    ElMessage.warning('请填写您的称呼')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(profileForm.phone)) {
    ElMessage.warning('请输入正确的 11 位手机号')
    return
  }
  if (savingProfile.value) return
  savingProfile.value = true
  try {
    const updated = await api.put<UserInfo>('/auth/me', { ...profileForm })
    userStore.updateLocalUser(updated)
    ElMessage.success('个人资料已更新')
  } finally {
    savingProfile.value = false
  }
}

async function changePassword() {
  if (!passwordForm.oldPassword) {
    ElMessage.warning('请输入原密码')
    return
  }
  if (passwordForm.newPassword.length < 6 || passwordForm.newPassword.length > 30) {
    ElMessage.warning('新密码长度需为 6-30 位')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  if (savingPassword.value) return
  savingPassword.value = true
  try {
    await api.put('/auth/password', { oldPassword: passwordForm.oldPassword, newPassword: passwordForm.newPassword })
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    ElMessage.success('登录密码已更新，下次登录请使用新密码')
  } finally {
    savingPassword.value = false
  }
}

onMounted(fillForm)
</script>

<style scoped>
.account-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.account-panel__head {
  margin-bottom: 4px;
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

.profile-head {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 13px;
}

.profile-avatar {
  display: inline-grid;
  place-items: center;
  width: 58px;
  height: 58px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--pine);
  color: #fffaf1;
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 600;
}

.profile-head__identity {
  flex: 1;
  min-width: 150px;
}

.profile-head__identity h3 {
  font-size: 21px;
  line-height: 1.4;
}

.profile-head__identity p {
  color: var(--muted);
  font-size: 12px;
  line-height: 1.6;
}

.profile-head__identity i {
  display: inline-block;
  width: 1px;
  height: 10px;
  margin: 0 6px;
  background: var(--line-strong);
  vertical-align: -1px;
}

.panel-hint {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--faint);
  font-size: 11px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 5px;
}

.account-panel :deep(.el-form-item) {
  margin-bottom: 15px;
}
</style>
