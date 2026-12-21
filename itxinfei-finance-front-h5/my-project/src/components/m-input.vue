<template>
	<view class="m-input-view">
		<input :focus="focus_" :type="inputType" :value="modelValue" @input="onInput" class="m-input-input" :placeholder="placeholder"
		 :password="type==='password'&&!showPassword" @focus="onFocus" @blur="onBlur" />
		<!-- 优先显示密码可见按钮 -->
		<view v-if="clearable_&&!displayable_&&modelValue.length" class="m-input-icon">
			<m-icon color="#666666" type="clear" size="20" @click="clear"></m-icon>
		</view>
		<view v-if="displayable_" class="m-input-icon">
			<m-icon :color="showPassword?'#666666':'#cccccc'" type="eye" size="20" @click="display"></m-icon>
		</view>
	</view>
</template>

<script setup lang="ts">
import { ref, computed, nextTick } from 'vue'
import MIcon from '@/components/m-icon/m-icon.vue'

const props = defineProps({
  /** 输入类型 */
  type: { type: String, default: 'text' },
  /** 值（v-model） */
  modelValue: { type: String, default: '' },
  /** 占位符 */
  placeholder: { type: String, default: '' },
  /** 是否显示清除按钮 */
  clearable: { type: [Boolean, String], default: false },
  /** 是否显示密码可见按钮 */
  displayable: { type: [Boolean, String], default: false },
  /** 自动获取焦点 */
  focus: { type: [Boolean, String], default: false }
})

const emit = defineEmits<{ (e: 'update:modelValue', value: string): void }>()

const showPassword = ref(false)
const isFocus = ref(false)

const inputType = computed(() => {
  return props.type === 'password' ? 'text' : props.type
})

const clearable_ = computed(() => {
  return String(props.clearable) !== 'false'
})

const displayable_ = computed(() => {
  return String(props.displayable) !== 'false'
})

const focus_ = computed(() => {
  return String(props.focus) !== 'false'
})

function clear() {
  emit('update:modelValue', '')
}

function display() {
  showPassword.value = !showPassword.value
}

function onFocus() {
  isFocus.value = true
}

function onBlur() {
  nextTick(() => {
    isFocus.value = false
  })
}

function onInput(e: Event) {
  const target = e.target as { value: string }
  emit('update:modelValue', target.value)
}
</script>

<style>
	.m-input-view {
		display: flex;
		flex-direction: row;
		align-items: center;
		width: 100%;
		flex: 1;
		padding: 0 10rpx;
	}

	.m-input-input {
		flex: 1;
		font-size: 28rpx;
		width: 100%;
	}

	.m-input-icon {
		width: 20px;
	}
</style>
