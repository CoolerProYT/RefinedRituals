<script setup lang="ts">
import { data } from '../refinedrituals'
</script>

<template>
  <table>
    <thead>
      <tr>
        <th>Minecraft</th>
        <th>Refined Storage</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="version in data.versions" :key="version.minecraft">
        <td>{{ version.minecraft }}</td>
        <td>{{ version.refinedstorage }} or newer</td>
      </tr>
    </tbody>
  </table>
</template>
