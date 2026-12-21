<template>
	<view class="m-icon" :class="['m-icon-'+type]" :style="{color:color,'font-size':fontSize}" @click="onClick()"></view>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps({
  /** 图标类型 */
  type: { type: String, default: '' },
  /** 图标颜色 */
  color: { type: String, default: '' },
  /** 图标大小 */
  size: { type: [Number, String], default: 24 }
})

const emit = defineEmits<{ (e: 'click'): void }>()

const fontSize = computed(() => {
  const size = Number(props.size)
  return `${isNaN(size) ? 24 : size}px`
})

function onClick() {
  emit('click')
}
</script>

<style>
	@import "./m-icon.css";
</style>
