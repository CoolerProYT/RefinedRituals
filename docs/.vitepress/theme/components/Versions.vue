<script setup lang="ts">
import { computed } from 'vue'
import { data } from '../refinedrituals'

const props = defineProps<{ mod?: string; only?: string }>()

const versions = computed(() => (props.mod ? data.mods[props.mod].versions : (props.only ?? '').split(' ')))
</script>

<template>
  <span class="ar-versions">
    <span v-for="version in versions" :key="version" class="ar-version">{{ version }}</span>
  </span>
</template>

<style scoped>
.ar-versions {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 4px;
  vertical-align: middle;
}

.ar-version {
  padding: 0 8px;
  border-radius: 10px;
  background: var(--vp-c-brand-soft);
  color: var(--vp-c-brand-1);
  font-size: 12px;
  font-weight: 600;
  line-height: 20px;
  white-space: nowrap;
}
</style>
