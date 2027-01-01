<script setup lang="ts">
import { data } from '../refinedrituals'
import Versions from './Versions.vue'

const DESCRIPTIONS: Record<string, string> = {
  autoDetectRadius: 'How far an unlinked assembler looks for an altar, in blocks.',
  maxLinkDistance: 'How far away a linked altar can be, in blocks.',
  pollInterval: 'How often the assembler checks a running craft, in ticks. A higher number is easier on the server.',
  timeoutMultiplier: 'Makes the assembler wait longer before it gives up. 2 means twice as long.',
  orbPowerRate: 'How much FE per tick your network gives to an Energizing Orb. 0 turns this off.',
  injectorPowerRate: 'How much FE per tick your network gives to all Draconic Evolution injectors of a craft together. 0 turns this off.',
  standPowerRate: 'How much FE per tick your network gives to all Display Stands of an Empowerer together. 0 turns this off.',
  disabledMods: 'Mods the assembler should ignore.',
}
</script>

<template>
  <table>
    <thead>
      <tr>
        <th>Option</th>
        <th>Default</th>
        <th>Range</th>
        <th>What it does</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="option in data.config" :key="option.name">
        <td><code>{{ option.name }}</code></td>
        <td><code>{{ option.default }}</code></td>
        <td>{{ option.range }}</td>
        <td>
          {{ DESCRIPTIONS[option.name] }}
          <Versions v-if="option.versions.length < data.versions.length" :only="option.versions.join(' ')" />
        </td>
      </tr>
    </tbody>
  </table>
</template>
