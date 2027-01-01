<script setup lang="ts">
import { data, duration } from '../refinedrituals'

defineProps<{ mod: string }>()
</script>

<template>{{ duration(data.mods[mod].timeout) }}</template>
