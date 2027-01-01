// @ts-ignore
import raw from '../data/data.json'

export interface Recipe {
  id: string
  pattern: string[]
  key: Record<string, string>
  result: { id: string; count: number }
}

export interface ConfigOption {
  name: string
  default: string
  range: string
  versions: string[]
}

export interface ModSupport {
  timeout: number
  versions: string[]
}

export const data = raw as unknown as {
  names: Record<string, string>
  icons: Record<string, string>
  recipes: Recipe[]
  mods: Record<string, ModSupport>
  config: ConfigOption[]
  versions: { minecraft: string; refinedstorage: string }[]
}

const TAG_NAMES: Record<string, string> = {
  '#c:ingots/quartz_enriched_iron': 'Quartz Enriched Iron',
  '#c:glass_blocks': 'Glass',
}

export function itemName(id: string): string {
  if (data.names[id]) return data.names[id]
  if (TAG_NAMES[id]) return TAG_NAMES[id]
  const path = id.replace(/^#/, '').split(':').pop() ?? id
  return path
    .split('_')
    .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
    .join(' ')
}

export function duration(ticks: number): string {
  const seconds = ticks / 20
  if (seconds < 60) return `${seconds} seconds`
  const minutes = seconds / 60
  return minutes === 1 ? '1 minute' : `${minutes} minutes`
}
