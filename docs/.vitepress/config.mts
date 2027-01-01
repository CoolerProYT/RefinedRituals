import { defineConfig } from 'vitepress'

const base = process.env.DOCS_BASE ?? '/RefinedRituals/'

const mods = [
  { text: 'Mystical Agriculture', link: '/mods/mystical-agriculture' },
  { text: 'Occultism', link: '/mods/occultism' },
  { text: 'Neo Vitae', link: '/mods/neo-vitae' },
  { text: 'Just Dire Things', link: '/mods/just-dire-things' },
  { text: 'Extended Crafting', link: '/mods/extended-crafting' },
  { text: 'Powah', link: '/mods/powah' },
  { text: 'Forbidden & Arcanus', link: '/mods/forbidden-arcanus' },
  { text: 'Roots Classic', link: '/mods/roots-classic' },
  { text: 'Ars Nouveau', link: '/mods/ars-nouveau' },
  { text: 'Draconic Evolution', link: '/mods/draconic-evolution' },
  { text: 'Actually Additions', link: '/mods/actually-additions' },
  { text: 'Malum', link: '/mods/malum' },
  { text: 'Nature\'s Aura', link: '/mods/natures-aura' },
]

export default defineConfig({
  title: 'Refined Rituals',
  description: 'A Refined Storage addon that autocrafts altar and ritual recipes from other mods. For Minecraft 1.21.1 and 26.1.2 on NeoForge.',
  lang: 'en-US',
  base,
  cleanUrls: true,
  srcExclude: ['README.md', 'scripts/**'],
  head: [
    ['link', { rel: 'icon', type: 'image/svg+xml', href: `${base}logo.svg` }],
    ['meta', { name: 'theme-color', content: '#2f9fe0' }],
  ],
  themeConfig: {
    nav: [
      { text: 'Guide', link: '/guide/getting-started', activeMatch: '^/guide/' },
      { text: 'Mods', link: '/mods/', activeMatch: '^/mods/' },
      { text: 'Datapacks', link: '/datapacks/', activeMatch: '^/datapacks/' },
      { text: 'FAQ', link: '/faq' },
    ],
    sidebar: [
      {
        text: 'Guide',
        items: [
          { text: 'Getting started', link: '/guide/getting-started' },
          { text: 'Making patterns', link: '/guide/patterns' },
          { text: 'The assembler screen', link: '/guide/assembler' },
          { text: 'Other addons', link: '/guide/addons' },
          { text: 'Config', link: '/guide/config' },
        ],
      },
      { text: 'Supported mods', items: [{ text: 'All mods', link: '/mods/' }, ...mods] },
      {
        text: 'Datapacks',
        items: [
          { text: 'Add your own altar', link: '/datapacks/' },
          { text: 'All profile fields', link: '/datapacks/fields' },
          { text: 'Tags', link: '/datapacks/tags' },
        ],
      },
      { text: 'Help', items: [{ text: 'FAQ', link: '/faq' }] },
    ],
    socialLinks: [
      { icon: 'github', link: 'https://github.com/CoolerProYT/RefinedRituals' },
      { icon: 'discord', link: 'https://discord.gg/hvFfqsqQm8' },
    ],
    search: { provider: 'local' },
    outline: { level: [2, 3] },
    footer: { message: 'Released under the MIT License.' },
  },
})
