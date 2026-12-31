<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { withBase } from 'vitepress'

const props = withDefaults(defineProps<{ size?: number; spin?: boolean; working?: boolean; interactive?: boolean }>(), {
  size: 200,
  spin: false,
  working: false,
  interactive: false,
})

const FACES = ['front', 'back', 'left', 'right', 'top', 'bottom']
const SPEED = 0.018

const rotateX = ref(-26)
const rotateY = ref(-38)
const dragging = ref(false)
let frame = 0
let lastTime = 0
let lastPointer = { x: 0, y: 0 }

const style = computed(() => ({
  '--size': `${props.size}px`,
  '--texture': `url(${withBase('/block/ritual_assembler.png')})`,
  '--lights': `url(${withBase('/block/ritual_assembler_lights.png')})`,
}))
const transform = computed(() => `rotateX(${rotateX.value}deg) rotateY(${rotateY.value}deg)`)

function turn(time: number) {
  if (lastTime && !dragging.value) rotateY.value = (rotateY.value + (time - lastTime) * SPEED) % 360
  lastTime = time
  frame = requestAnimationFrame(turn)
}

function startDrag(event: PointerEvent) {
  if (!props.interactive) return
  dragging.value = true
  lastPointer = { x: event.clientX, y: event.clientY }
  ;(event.currentTarget as HTMLElement).setPointerCapture(event.pointerId)
}

function drag(event: PointerEvent) {
  if (!dragging.value) return
  rotateY.value += (event.clientX - lastPointer.x) * 0.5
  rotateX.value = Math.max(-80, Math.min(80, rotateX.value - (event.clientY - lastPointer.y) * 0.5))
  lastPointer = { x: event.clientX, y: event.clientY }
}

onMounted(() => {
  if (props.spin && !matchMedia('(prefers-reduced-motion: reduce)').matches) frame = requestAnimationFrame(turn)
})
onBeforeUnmount(() => cancelAnimationFrame(frame))
</script>

<template>
  <span
    class="ar-block"
    :class="{ interactive, dragging }"
    :style="style"
    role="img"
    aria-label="Ritual Assembler"
    @pointerdown="startDrag"
    @pointermove="drag"
    @pointerup="dragging = false"
    @pointercancel="dragging = false"
  >
    <span class="cube" :style="{ transform }">
      <span v-for="face in FACES" :key="face" class="face" :class="face">
        <span v-if="working" class="lights" />
      </span>
    </span>
  </span>
</template>

<style scoped>
.ar-block {
  display: inline-block;
  width: calc(var(--size) * 1.6);
  height: calc(var(--size) * 1.6);
  padding: calc(var(--size) * 0.3);
  perspective: calc(var(--size) * 6);
  user-select: none;
}

.interactive {
  cursor: grab;
  touch-action: pan-y;
}

.dragging {
  cursor: grabbing;
}

.cube {
  position: relative;
  display: block;
  width: var(--size);
  height: var(--size);
  transform-style: preserve-3d;
}

.face,
.lights {
  position: absolute;
  inset: 0;
  image-rendering: pixelated;
}

.face {
  backface-visibility: hidden;
}

.face::before {
  content: '';
  position: absolute;
  inset: 0;
  background: var(--texture) 0 0 / 100% 100%;
  image-rendering: pixelated;
  filter: brightness(var(--shade));
}

.lights {
  background: var(--lights) 0 0 / 100% 800%;
  animation: lights 1.2s steps(8, jump-none) infinite;
}

.front {
  --shade: 0.86;
  transform: translateZ(calc(var(--size) / 2));
}

.back {
  --shade: 0.86;
  transform: rotateY(180deg) translateZ(calc(var(--size) / 2));
}

.left {
  --shade: 0.68;
  transform: rotateY(-90deg) translateZ(calc(var(--size) / 2));
}

.right {
  --shade: 0.68;
  transform: rotateY(90deg) translateZ(calc(var(--size) / 2));
}

.top {
  --shade: 1;
  transform: rotateX(90deg) translateZ(calc(var(--size) / 2));
}

.bottom {
  --shade: 0.5;
  transform: rotateX(-90deg) translateZ(calc(var(--size) / 2));
}

@keyframes lights {
  to {
    background-position: 0 100%;
  }
}

@media (prefers-reduced-motion: reduce) {
  .lights {
    animation: none;
  }
}
</style>
