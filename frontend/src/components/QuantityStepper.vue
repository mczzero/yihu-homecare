<template>
  <div class="stepper" :class="{ 'is-disabled': disabled }">
    <button type="button" :disabled="disabled || modelValue <= min" aria-label="减少数量" @click="change(-1)">
      <Minus :size="14" />
    </button>
    <span>{{ modelValue }}</span>
    <button type="button" :disabled="disabled || modelValue >= max" aria-label="增加数量" @click="change(1)">
      <Plus :size="14" />
    </button>
  </div>
</template>

<script setup lang="ts">
import { Minus, Plus } from 'lucide-vue-next'

const props = withDefaults(
  defineProps<{
    modelValue: number
    min?: number
    max?: number
    disabled?: boolean
  }>(),
  { min: 1, max: 99, disabled: false },
)
const emit = defineEmits<{ (e: 'update:modelValue', value: number): void }>()

function change(delta: number) {
  if (props.disabled) return
  const next = Math.min(props.max, Math.max(props.min, props.modelValue + delta))
  if (next !== props.modelValue) emit('update:modelValue', next)
}
</script>

<style scoped>
.stepper {
  display: inline-flex;
  align-items: center;
  height: 34px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: var(--paper);
  overflow: hidden;
}

.stepper button {
  width: 32px;
  height: 100%;
  border: 0;
  background: transparent;
  color: var(--ink-2);
  display: grid;
  place-items: center;
  transition: background 0.2s ease;
}

.stepper button:hover:not(:disabled) {
  background: var(--mint-2);
  color: var(--pine);
}

.stepper button:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.stepper span {
  width: 30px;
  text-align: center;
  font-size: 13px;
  font-weight: 600;
  line-height: 1;
}

.stepper.is-disabled {
  opacity: 0.6;
}
</style>
