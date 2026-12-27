<template>
  <div class="art-panel" :class="[`tone-${meta.tone}`, `art-panel--${size}`]" aria-hidden="true">
    <span class="art-panel__sun"></span>
    <span class="art-panel__ring art-panel__ring--one"></span>
    <span class="art-panel__ring art-panel__ring--two"></span>
    <span class="art-panel__dot art-panel__dot--one"></span>
    <span class="art-panel__dot art-panel__dot--two"></span>
    <div class="art-panel__tile">
      <component :is="meta.icon" :size="iconSize" :stroke-width="1.2" />
    </div>
    <svg class="art-panel__pulse" viewBox="0 0 260 40" fill="none" preserveAspectRatio="none">
      <path d="M0 25h58l8-12 12 24 14-34 13 31 9-9h146" stroke="currentColor" stroke-width="1.3" stroke-linecap="round" stroke-linejoin="round" />
    </svg>
    <span v-if="label" class="art-panel__label">{{ label }}</span>
  </div>
</template>

<script setup lang="ts">
import { computed, type Component } from 'vue'
import {
  Accessibility,
  Activity,
  Armchair,
  Baby,
  Bandage,
  Bath,
  BedDouble,
  ClipboardPlus,
  CookingPot,
  Droplets,
  Dumbbell,
  HandHeart,
  Heart,
  HeartHandshake,
  HeartPulse,
  Layers,
  Milk,
  Package,
  PersonStanding,
  Pill,
  Sparkles,
  Stethoscope,
  Syringe,
  WashingMachine,
  Waves,
  Wind,
} from 'lucide-vue-next'

const props = withDefaults(
  defineProps<{
    coverKey?: string
    size?: 'sm' | 'md' | 'lg' | 'hero'
    label?: string
  }>(),
  { coverKey: 'care', size: 'md', label: '' },
)

const artCatalog: Record<string, { icon: Component; tone: 'sage' | 'rose' | 'sky' | 'sand' | 'gold' }> = {
  wound: { icon: Stethoscope, tone: 'sage' },
  blood: { icon: Syringe, tone: 'rose' },
  catheter: { icon: HeartPulse, tone: 'sky' },
  followup: { icon: ClipboardPlus, tone: 'sage' },
  rehab: { icon: Activity, tone: 'sand' },
  mobility: { icon: PersonStanding, tone: 'sky' },
  postpartum: { icon: Heart, tone: 'rose' },
  doula: { icon: Baby, tone: 'sand' },
  bath: { icon: Bath, tone: 'gold' },
  escort: { icon: HeartHandshake, tone: 'sage' },
  cleaning: { icon: Sparkles, tone: 'sky' },
  organize: { icon: Package, tone: 'sand' },
  appliance: { icon: WashingMachine, tone: 'sage' },
  kitchen: { icon: CookingPot, tone: 'sky' },
  wheelchair: { icon: Accessibility, tone: 'sky' },
  nursingbed: { icon: BedDouble, tone: 'sage' },
  oxygen: { icon: Wind, tone: 'sky' },
  bpmonitor: { icon: HeartPulse, tone: 'rose' },
  glucose: { icon: Droplets, tone: 'rose' },
  pads: { icon: Layers, tone: 'sand' },
  dressing: { icon: Bandage, tone: 'sage' },
  airbed: { icon: Waves, tone: 'sky' },
  milk: { icon: Milk, tone: 'sand' },
  protein: { icon: Dumbbell, tone: 'sage' },
  diaper: { icon: Baby, tone: 'rose' },
  showerchair: { icon: Armchair, tone: 'sky' },
  pillbox: { icon: Pill, tone: 'rose' },
  supplies: { icon: Package, tone: 'sage' },
  pkg_postop: { icon: HeartPulse, tone: 'sage' },
  pkg_maternity: { icon: Baby, tone: 'rose' },
  pkg_elder: { icon: HandHeart, tone: 'gold' },
  pkg_clean: { icon: Sparkles, tone: 'sky' },
  care: { icon: HeartHandshake, tone: 'sage' },
}

const meta = computed(() => artCatalog[props.coverKey] || artCatalog.care)
const iconSize = computed(() => ({ sm: 46, md: 66, lg: 92, hero: 118 })[props.size])
</script>

<style scoped>
.art-panel {
  --art-bg-1: #dfece4;
  --art-bg-2: #edf4ed;
  --art-ink: #245247;
  --art-accent: #dc7e5c;
  position: relative;
  width: 100%;
  height: 100%;
  min-height: 164px;
  overflow: hidden;
  isolation: isolate;
  color: var(--art-ink);
  background:
    radial-gradient(circle at 80% 18%, rgba(255, 253, 248, 0.78), transparent 28%),
    linear-gradient(138deg, var(--art-bg-1) 0%, var(--art-bg-2) 100%);
}

.art-panel--sm { min-height: 124px; }
.art-panel--lg { min-height: 300px; }
.art-panel--hero { min-height: 380px; }

.tone-rose {
  --art-bg-1: #f3dfd4;
  --art-bg-2: #faeee6;
  --art-ink: #8d4d3e;
  --art-accent: #cf9662;
}

.tone-sky {
  --art-bg-1: #dbe8e8;
  --art-bg-2: #eef4f1;
  --art-ink: #315d67;
  --art-accent: #d48762;
}

.tone-sand {
  --art-bg-1: #eee2cb;
  --art-bg-2: #f7f0e2;
  --art-ink: #735a31;
  --art-accent: #33695d;
}

.tone-gold {
  --art-bg-1: #efe2ca;
  --art-bg-2: #f8f0e2;
  --art-ink: #76562c;
  --art-accent: #3e7263;
}

.art-panel::after {
  content: "";
  position: absolute;
  inset: 0;
  z-index: -1;
  background-image: radial-gradient(rgba(255, 253, 248, 0.36) 0.7px, transparent 0.7px);
  background-size: 7px 7px;
  opacity: 0.55;
}

.art-panel__sun {
  position: absolute;
  width: 52%;
  aspect-ratio: 1;
  right: -10%;
  top: -38%;
  border-radius: 50%;
  background: rgba(255, 252, 244, 0.42);
}

.art-panel__ring {
  position: absolute;
  border: 1px solid currentColor;
  border-radius: 50%;
  opacity: 0.16;
  pointer-events: none;
}

.art-panel__ring--one {
  width: 240px;
  height: 240px;
  right: -88px;
  bottom: -110px;
}

.art-panel__ring--two {
  width: 166px;
  height: 166px;
  right: -51px;
  bottom: -73px;
}

.art-panel__dot {
  position: absolute;
  border-radius: 50%;
}

.art-panel__dot--one {
  width: 9px;
  height: 9px;
  top: 18%;
  left: 14%;
  background: var(--art-accent);
  opacity: 0.88;
}

.art-panel__dot--two {
  width: 5px;
  height: 5px;
  top: 30%;
  left: 22%;
  background: currentColor;
  opacity: 0.35;
}

.art-panel__tile {
  position: absolute;
  left: 50%;
  top: 47%;
  width: clamp(96px, 43%, 142px);
  aspect-ratio: 1;
  display: grid;
  place-items: center;
  padding: 12px;
  color: var(--art-ink);
  background: rgba(255, 252, 244, 0.54);
  border: 1px solid rgba(255, 252, 244, 0.72);
  border-radius: 33% 33% 36% 34%;
  box-shadow: 0 18px 34px rgba(63, 80, 68, 0.1), inset 0 0 0 6px rgba(255, 252, 244, 0.2);
  transform: translate(-50%, -50%) rotate(-7deg);
  backdrop-filter: blur(4px);
}

.art-panel__tile :deep(svg) {
  transform: rotate(7deg);
}

.art-panel__pulse {
  position: absolute;
  left: 2%;
  right: 2%;
  bottom: 8%;
  width: 96%;
  height: 26px;
  opacity: 0.24;
  color: var(--art-accent);
}

.art-panel__label {
  position: absolute;
  left: 16px;
  top: 15px;
  z-index: 2;
  padding: 4px 9px;
  border-radius: 999px;
  color: var(--art-ink);
  background: rgba(255, 252, 244, 0.64);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.art-panel--hero .art-panel__tile {
  width: clamp(150px, 42%, 220px);
}

.art-panel--lg .art-panel__tile {
  width: clamp(124px, 40%, 178px);
}

.art-panel--lg .art-panel__pulse,
.art-panel--hero .art-panel__pulse {
  height: 40px;
  bottom: 10%;
}
</style>
