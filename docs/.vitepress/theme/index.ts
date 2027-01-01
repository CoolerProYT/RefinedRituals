import { h } from 'vue'
import DefaultTheme from 'vitepress/theme'
import type { Theme } from 'vitepress'
import BlockModel from './components/BlockModel.vue'
import ConfigTable from './components/ConfigTable.vue'
import ItemSlot from './components/ItemSlot.vue'
import RecipeCard from './components/RecipeCard.vue'
import Versions from './components/Versions.vue'
import VersionTable from './components/VersionTable.vue'
import WaitTime from './components/WaitTime.vue'
import './style.css'

export default {
  extends: DefaultTheme,
  Layout: () =>
    h(DefaultTheme.Layout, null, {
      'home-hero-image': () => h(BlockModel, { class: 'ar-hero-block', size: 190, spin: true, working: true, interactive: true }),
      'nav-bar-title-before': () => h(BlockModel, { class: 'ar-nav-block', size: 20 }),
    }),
  enhanceApp({ app }) {
    app.component('BlockModel', BlockModel)
    app.component('ConfigTable', ConfigTable)
    app.component('ItemSlot', ItemSlot)
    app.component('RecipeCard', RecipeCard)
    app.component('Versions', Versions)
    app.component('VersionTable', VersionTable)
    app.component('WaitTime', WaitTime)
  },
} satisfies Theme
