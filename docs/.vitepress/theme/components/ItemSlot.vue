<script setup lang="ts">
import { computed } from 'vue'
import { withBase } from 'vitepress'
import { data, itemName } from '../refinedrituals'

const props = withDefaults(defineProps<{ id?: string | null; count?: number; label?: boolean }>(), {
  id: null,
  count: 1,
  label: false,
})

const name = computed(() => (props.id ? itemName(props.id) : ''))
const src = computed(() => (props.id ? withBase(data.icons[props.id]) : null))
</script>

<template>
  <span class="ar-item">
    <span class="ar-slot" :title="name" :aria-label="name" role="img">
      <img v-if="src" class="pixelated" :src="src" alt="" loading="lazy" />
      <span v-if="count > 1" class="ar-count">{{ count }}</span>
    </span>
    <span v-if="label && id" class="ar-label">{{ name }}</span>
  </span>
</template>

<style scoped>
.ar-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  vertical-align: middle;
}

.ar-slot {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  flex: none;
  background: var(--ar-slot-bg);
  border: 2px solid;
  border-color: var(--ar-slot-dark) var(--ar-slot-light) var(--ar-slot-light) var(--ar-slot-dark);
}

.ar-slot img {
  width: 32px;
  height: 32px;
  object-fit: cover;
  object-position: top;
}

.ar-count {
  font: 600 12px/1 var(--vp-font-family-mono);
  color: #fff;
  text-shadow: 1px 1px 0 #3f3f3f;
  position: absolute;
  right: 1px;
  bottom: -1px;
}

.ar-label {
  font-weight: 500;
}
</style>
