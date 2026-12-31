<script setup lang="ts">
import { data, duration } from '../refinedrituals'

defineProps<{ mod: string }>()
</script>

<template>{{ duration(data.timeouts[mod]) }}</template>
