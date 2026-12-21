<template>
	<view class="button" :class="['but-'+type]" :style="{color:color,'font-size':fontSize}" @click="onClick()">{{value}}</view>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps({
  /** 图标类型 big min med-blue orange grey */
  type: { type: String, default: '' },
  /** 图标颜色 */
  color: { type: String, default: '' },
  /** 图标大小 */
  size: { type: [Number, String], default: 12 },
  /** 按钮文字 */
  value: { type: String, default: '确定' }
})

const emit = defineEmits<{ (e: 'click'): void }>()

const fontSize = computed(() => {
  const size = Number(props.size)
  return `${isNaN(size) ? 12 : size}px`
})

function onClick() {
  emit('click')
}
</script>

<style>
	.button{
		color:#ffffff;
		text-align: center;
		display: inline-block;
	}
	.but-med-blue {
		background: linear-gradient(130deg, #8a8fef, #4f57eb);
		padding: 10rpx 40rpx;
		border-radius: 100rpx;	
	}
	.but-med-orange {
		background: #4f57eb;
		background: linear-gradient(130deg, #ffbe03, #ff9b00);
		padding: 10rpx 40rpx;
		border-radius: 100rpx;	
	}
	.but-med-blue-empty {
		color: #4f57eb;
		padding: 6rpx 30rpx;
		border-radius: 100rpx;	
		border:solid 1px #4f57eb;
	}
	.but-med-gray-empty {
		color: #C8C7CC;
		padding: 6rpx 30rpx;
		border-radius: 100rpx;
		border:solid 1px #C8C7CC;
	}
	.but-big-orange {
		background: linear-gradient(130deg, #ffbe03, #ff9b00);
		padding: 10rpx 40rpx;
		border-radius: 100rpx;
		flex: 1;
	}
	.but-big-blue {
		background: linear-gradient(130deg, #8a8fef, #4f57eb);
		padding: 10rpx 0rpx;
		line-height: 2;
		border-radius: 100rpx;
		width: 100%;
		flex: 1;
	}
	.but-big-gray {
		background: #dbdee7;
		padding: 10rpx 0rpx;
		line-height: 2;
		border-radius: 100rpx;
		width: 100%;
		flex: 1;
	}
</style>
