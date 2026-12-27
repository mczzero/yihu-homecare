<template>
  <div class="page caregivers-page">
    <section class="page-hero team-hero">
      <div class="container team-hero__inner">
        <div>
          <div class="breadcrumb">
            <router-link to="/">首页</router-link><span class="sep">/</span><span>康护团队</span>
          </div>
          <span class="eyebrow">PEOPLE BEHIND THE CARE</span>
          <h1>专业，是一群人的认真</h1>
          <p>持证护士、康复治疗师、母婴护理师、养老护理员与专业家政师。除了技能，我们更看重愿意倾听、讲得清楚，也做得细致。</p>
        </div>
        <div class="team-hero__badge">
          <ShieldCheck :size="27" :stroke-width="1.5" />
          <div>
            <strong>资质审核 · 平台备案</strong>
            <span>每位服务者均经过资料审核与平台服务规范培训</span>
          </div>
        </div>
      </div>
    </section>

    <div class="container">
      <div v-if="loading" class="team-grid">
        <div v-for="n in 6" :key="n" class="skeleton team-skeleton"></div>
      </div>
      <div v-else class="team-grid">
        <article v-for="member in members" :key="member.id" class="member-card">
          <div class="member-card__head">
            <span class="member-card__avatar" :style="{ background: member.avatarColor }">
              {{ member.name.slice(0, 1) }}
              <i><BadgeCheck :size="17" /></i>
            </span>
            <div class="member-card__identity">
              <h2>{{ member.name }}</h2>
              <p>{{ member.title }}</p>
            </div>
            <span class="member-card__years">{{ member.years }} 年从业</span>
          </div>

          <div class="member-card__rating">
            <span><Star :size="14" fill="currentColor" /> {{ Number(member.rating).toFixed(1) }}</span>
            <i></i>
            <span>已服务 {{ member.ordersCount.toLocaleString('zh-CN') }} 人次</span>
          </div>

          <div class="member-card__tags">
            <span v-for="tag in splitText(member.specialties)" :key="tag">{{ tag }}</span>
          </div>

          <p class="member-card__intro">{{ member.intro }}</p>

          <div class="member-card__certs">
            <span class="member-card__label">专业资质</span>
            <div>
              <span v-for="cert in splitText(member.certifications)" :key="cert">
                <Award :size="13" /> {{ cert }}
              </span>
            </div>
          </div>

          <div class="member-card__quote">
            <span class="quote-mark">“</span>
            <p>{{ splitText(member.tags).slice(0, 2).join('，') }}</p>
          </div>
        </article>
      </div>

      <div class="team-bottom">
        <div>
          <span class="eyebrow">MATCHING</span>
          <h2>实际服务者，如何为您匹配？</h2>
        </div>
        <div class="match-steps">
          <div><span>01</span><p>根据服务类型与需求匹配专业方向</p></div>
          <div><span>02</span><p>结合预约日期与服务者档期确认安排</p></div>
          <div><span>03</span><p>派单后，在订单详情中展示服务者信息</p></div>
        </div>
        <router-link to="/services" class="btn btn-primary">查看可预约服务 <ArrowRight :size="16" /></router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ArrowRight, Award, BadgeCheck, ShieldCheck, Star } from 'lucide-vue-next'
import { api } from '@/api/http'
import type { Caregiver } from '@/types'
import { splitText } from '@/utils/format'

const loading = ref(true)
const members = ref<Caregiver[]>([])

onMounted(async () => {
  try {
    members.value = await api.get<Caregiver[]>('/care/caregivers', { limit: 30 })
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.team-hero {
  background:
    radial-gradient(circle at 80% 10%, rgba(222, 237, 228, 0.94), transparent 32%),
    radial-gradient(circle at 15% 100%, rgba(239, 224, 205, 0.64), transparent 26%),
    var(--cream);
}

.team-hero__inner {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 34px;
}

.team-hero__badge {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
  max-width: 300px;
  padding: 17px 18px;
  border: 1px solid rgba(23, 64, 57, 0.11);
  border-radius: 17px;
  background: rgba(255, 253, 248, 0.7);
  color: var(--pine-soft);
}

.team-hero__badge svg {
  flex-shrink: 0;
}

.team-hero__badge strong {
  display: block;
  color: var(--ink);
  font-size: 13px;
  line-height: 1.5;
}

.team-hero__badge span {
  display: block;
  margin-top: 2px;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.65;
}

.team-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.team-skeleton {
  height: 465px;
  border-radius: 22px;
}

.member-card {
  position: relative;
  display: flex;
  flex-direction: column;
  padding: 23px 22px 19px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--paper);
  box-shadow: var(--shadow-sm);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.member-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.member-card__head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.member-card__avatar {
  position: relative;
  display: inline-grid;
  place-items: center;
  width: 62px;
  height: 62px;
  flex-shrink: 0;
  border-radius: 50%;
  color: var(--pine-deep);
  font-family: var(--font-display);
  font-size: 26px;
  font-weight: 600;
}

.member-card__avatar i {
  position: absolute;
  right: -3px;
  bottom: -2px;
  display: inline-grid;
  place-items: center;
  width: 23px;
  height: 23px;
  border: 2px solid var(--paper);
  border-radius: 50%;
  background: var(--pine);
  color: #fffaf1;
}

.member-card__identity {
  min-width: 0;
}

.member-card__identity h2 {
  font-size: 22px;
  line-height: 1.35;
}

.member-card__identity p {
  margin-top: 3px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.55;
}

.member-card__years {
  align-self: flex-start;
  margin-left: auto;
  padding: 3px 8px;
  border-radius: 6px;
  background: var(--gold-soft);
  color: #876634;
  font-size: 10px;
  font-weight: 600;
  white-space: nowrap;
}

.member-card__rating {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 17px 0 13px;
  color: var(--muted);
  font-size: 12px;
}

.member-card__rating span:first-child {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #997039;
  font-family: var(--font-display);
  font-size: 15px;
  font-weight: 600;
}

.member-card__rating i {
  width: 1px;
  height: 11px;
  background: var(--line-strong);
}

.member-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 13px;
}

.member-card__tags span {
  padding: 3px 9px;
  border-radius: 6px;
  background: var(--mint-2);
  color: var(--pine-soft);
  font-size: 11px;
  line-height: 1.6;
}

.member-card__intro {
  flex: 1;
  color: var(--muted);
  font-size: 13px;
  line-height: 1.9;
}

.member-card__certs {
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px dashed var(--line-strong);
}

.member-card__label {
  display: block;
  margin-bottom: 7px;
  color: var(--faint);
  font-size: 10px;
  letter-spacing: 0.08em;
}

.member-card__certs div {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 12px;
}

.member-card__certs div span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--ink-2);
  font-size: 11px;
}

.member-card__certs svg {
  color: var(--gold);
}

.member-card__quote {
  display: flex;
  gap: 4px;
  margin-top: 15px;
  padding: 10px 12px;
  border-radius: 10px;
  background: #f6f2e9;
  color: var(--ink-2);
}

.quote-mark {
  color: var(--coral);
  font-family: Georgia, serif;
  font-size: 24px;
  line-height: 1;
}

.member-card__quote p {
  font-family: var(--font-display);
  font-size: 12px;
  line-height: 1.75;
}

.team-bottom {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 24px 34px;
  margin-top: 34px;
  padding: 30px 32px;
  border-radius: 24px;
  background: var(--pine);
  color: #fffaf1;
}

.team-bottom > div:first-child {
  flex-shrink: 0;
}

.team-bottom h2 {
  margin-top: 8px;
  color: #fffaf1;
  font-size: 24px;
}

.match-steps {
  display: flex;
  flex: 1;
  flex-wrap: wrap;
  gap: 12px 22px;
}

.match-steps div {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  min-width: 140px;
  flex: 1;
  max-width: 220px;
}

.match-steps span {
  color: var(--gold);
  font-family: var(--font-display);
  font-size: 17px;
}

.match-steps p {
  color: rgba(255, 250, 241, 0.68);
  font-size: 12px;
  line-height: 1.7;
}

.team-bottom .btn {
  flex-shrink: 0;
  background: #fffaf1;
  color: var(--pine);
}

@media (max-width: 1020px) {
  .team-hero__inner {
    flex-direction: column;
    align-items: flex-start;
  }

  .team-hero__badge {
    max-width: 420px;
  }

  .team-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .team-grid {
    grid-template-columns: 1fr;
  }

  .team-bottom {
    padding: 24px 20px;
  }
}
</style>
