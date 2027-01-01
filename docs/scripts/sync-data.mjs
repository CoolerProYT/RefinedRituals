import { copyFileSync, mkdirSync, readdirSync, readFileSync, writeFileSync } from 'node:fs'
import { basename, dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const docs = join(dirname(fileURLToPath(import.meta.url)), '..')
const root = join(docs, '..')
const resources = join(root, 'src/main/resources')
const assets = join(resources, 'assets/refinedrituals')
const data = join(resources, 'data/refinedrituals')

const readJson = (file) => JSON.parse(readFileSync(file, 'utf8'))
const jsonFiles = (dir) => readdirSync(dir).filter((file) => file.endsWith('.json')).sort()

const lang = readJson(join(assets, 'lang/en_us.json'))
const names = {}
for (const [key, value] of Object.entries(lang)) {
  const match = key.match(/^(?:item|block)\.refinedrituals\.([a-z0-9_]+)$/)
  if (match) names[`refinedrituals:${match[1]}`] = value
}

const ingredientId = (ingredient) => (typeof ingredient === 'string' ? ingredient : ingredient.tag ? `#${ingredient.tag}` : ingredient.item)
const recipes = jsonFiles(join(data, 'recipe')).map((file) => {
  const json = readJson(join(data, 'recipe', file))
  return { id: basename(file, '.json'), pattern: json.pattern, key: Object.fromEntries(Object.entries(json.key).map(([symbol, ingredient]) => [symbol, ingredientId(ingredient)])), result: { id: json.result.id, count: json.result.count ?? 1 } }
})

const profiles = join(data, 'refinedrituals/ritual_profile')
const timeouts = {}
for (const mod of readdirSync(profiles)) {
  timeouts[mod] = Math.max(...jsonFiles(join(profiles, mod)).map((file) => readJson(join(profiles, mod, file)).timeout))
}

const configSource = readFileSync(join(root, 'src/main/java/com/coolerpromc/refinedrituals/config/ServerConfig.java'), 'utf8')
const config = [...configSource.matchAll(/\.define\w*\("(\w+)",\s*([^,)]+)(?:,\s*([\d.]+),\s*([\d.]+)\))?/g)].map(([, name, value, min, max]) => ({
  name,
  default: value.startsWith('List') ? '[]' : value,
  range: min && max ? `${min} to ${max}` : '',
}))
if (config.length < 6) throw new Error(`Only found ${config.length} config options in ServerConfig.java`)

const properties = readFileSync(join(root, 'gradle.properties'), 'utf8')
const property = (name) => properties.match(new RegExp(`^${name}=(.*)$`, 'm'))[1].trim()
const current = { minecraft: property('minecraft_version'), refinedstorage: property('refinedstorage_version_range').match(/^\[([^,\]]+)/)[1], timeouts, config }
const versions = [current, ...readJson(join(docs, 'versions.json')).filter((version) => version.minecraft !== current.minecraft)]
versions.sort((a, b) => b.minecraft.localeCompare(a.minecraft, 'en', { numeric: true }))

const mods = {}
const options = {}
for (const { minecraft, timeouts, config } of versions) {
  for (const [mod, timeout] of Object.entries(timeouts)) {
    mods[mod] ??= { timeout, versions: [] }
    mods[mod].versions.push(minecraft)
  }
  for (const option of config) {
    options[option.name] ??= { ...option, versions: [] }
    options[option.name].versions.push(minecraft)
  }
}
const allOptions = Object.values(options)
allOptions.sort((a, b) => (a.name === 'disabledMods') - (b.name === 'disabledMods'))

mkdirSync(join(docs, 'public/block'), { recursive: true })
mkdirSync(join(docs, 'public/items'), { recursive: true })
for (const file of ['ritual_assembler.png', 'ritual_assembler_lights.png']) {
  copyFileSync(join(assets, 'textures/block', file), join(docs, 'public/block', file))
}
copyFileSync(join(assets, 'textures/item/ritual_linker.png'), join(docs, 'public/items/ritual_linker.png'))

function drawBlock(texture, leftShade, rightShade) {
  const href = `data:image/png;base64,${readFileSync(texture).toString('base64')}`
  const w = Math.SQRT1_2
  const h = w / 2
  const v = Math.sqrt(3) / 2
  const [left, middle, right] = [80 - 100 * w, 80, 80 + 100 * w]
  const y = (n) => (160 - 200 * h - 100 * v) / 2 + n
  const face = (...matrix) => `<image href="${href}" width="100.4" height="100.4" preserveAspectRatio="none" style="image-rendering:pixelated" transform="matrix(${matrix.map((n) => n.toFixed(4)).join(' ')})"/>`
  const shade = (opacity, ...points) => `<path d="M${points.map((point) => point.map((n) => n.toFixed(2)).join(' ')).join('L')}Z" opacity="${opacity}"/>`
  return [
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 160 160">',
    face(w, h, -w, h, middle, y(0)),
    face(w, h, 0, v, left, y(100 * h)),
    face(w, -h, 0, v, middle, y(200 * h)),
    shade(leftShade, [left, y(100 * h)], [middle, y(200 * h)], [middle, y(200 * h + 100 * v)], [left, y(100 * h + 100 * v)]),
    shade(rightShade, [middle, y(200 * h)], [right, y(100 * h)], [right, y(100 * h + 100 * v)], [middle, y(200 * h + 100 * v)]),
    '</svg>\n',
  ].join('')
}
writeFileSync(join(docs, 'public/logo.svg'), drawBlock(join(assets, 'textures/block/ritual_assembler.png'), 0.2, 0.4))

const icons = {
  'refinedrituals:ritual_assembler': '/logo.svg',
  'refinedrituals:ritual_linker': '/items/ritual_linker.png',
  '#c:ingots/quartz_enriched_iron': '/refinedstorage/quartz_enriched_iron.png',
  '#c:glass_blocks': 'https://storage.googleapis.com/coolerpromc/textures/minecraft/glass.png',
}
for (const file of readdirSync(join(docs, 'public/refinedstorage'))) icons[`refinedstorage:${basename(file, '.png')}`] = `/refinedstorage/${file}`
for (const recipe of recipes) {
  for (const id of [recipe.result.id, ...Object.values(recipe.key)]) {
    if (!icons[id]) throw new Error(`${id} in ${recipe.id} has no icon. Add its texture to docs/public and list it in sync-data.mjs`)
  }
}

mkdirSync(join(docs, '.vitepress/data'), { recursive: true })
writeFileSync(join(docs, '.vitepress/data/data.json'), JSON.stringify({ names, icons, recipes, mods, config: allOptions, versions: versions.map(({ minecraft, refinedstorage }) => ({ minecraft, refinedstorage })) }, null, 2))
console.log(`Synced ${recipes.length} recipes, ${Object.keys(mods).length} mods and ${allOptions.length} config options for Minecraft ${versions.map((version) => version.minecraft).join(', ')}.`)
