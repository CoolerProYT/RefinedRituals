<script setup lang="ts">
import { computed } from 'vue'
import { data, itemName } from '../refinedrituals'
import ItemSlot from './ItemSlot.vue'

const props = defineProps<{ id: string }>()

const recipe = computed(() => data.recipes.find((entry) => entry.id === props.id))
const cells = computed(() => {
  const { pattern, key } = recipe.value!
  return Array.from({ length: 9 }, (_, i) => key[pattern[Math.floor(i / 3)]?.[i % 3] ?? ''] ?? null)
})
const ingredients = computed(() => {
  const counts = new Map<string, number>()
  for (const cell of cells.value) if (cell) counts.set(cell, (counts.get(cell) ?? 0) + 1)
  return [...counts].map(([id, count]) => `${count}x ${itemName(id)}`).join(', ')
})
</script>

<template>
  <div v-if="recipe" class="ar-recipe">
    <div class="grid">
      <ItemSlot v-for="(cell, i) in cells" :id="cell" :key="i" />
    </div>
    <span class="arrow">➜</span>
    <div class="result">
      <ItemSlot :id="recipe.result.id" :count="recipe.result.count" label />
      <p class="ar-muted">{{ ingredients }}</p>
    </div>
  </div>
</template>

<style scoped>
.ar-recipe {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 16px;
  margin: 16px 0;
  padding: 14px 18px;
  border: 1px solid var(--vp-c-divider);
  border-radius: 10px;
  background: var(--vp-c-bg-soft);
}

.grid {
  display: grid;
  grid-template-columns: repeat(3, 36px);
}

.arrow {
  font-size: 22px;
  color: var(--vp-c-text-2);
}

.result {
  flex: 1;
  min-width: 200px;
}

.ar-muted {
  margin: 6px 0 0;
  line-height: 1.5;
}
</style>
