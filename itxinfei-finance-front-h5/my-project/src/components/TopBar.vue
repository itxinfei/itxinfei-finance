<template>
	<view :class="TopBar">
		<view class="goBack" v-if="!noBack" @click="goBack()">  <m-icon :color="color" type="arrowleft" />  </view>
		<view class="tit">{{title}}</view>
		<view class="subTit" @tap="subClick" v-if="sub">{{sub}}</view>
	</view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import MIcon from '@/components/m-icon/m-icon.vue'

const props = defineProps({
  title: { type: String, default: '' },
  type: { type: String, default: '' },
  sub: { type: String, default: '' },
  noBack: { type: Boolean, default: false }
})

const emit = defineEmits<{ (e: 'click'): void }>()

const TopBar = computed(() => {
  return props.type === 'blue' ? 'TopBar blue' : 'TopBar'
})

const color = computed(() => {
  return props.type === 'blue' ? '#fff' : '#666'
})

function goBack() {
  uni.navigateBack()
}

function subClick() {
  emit('click')
}
</script>

<style scoped="true" lang="scss">
	.TopBar{
		width: 100%;
		height: 90rpx;
		background: #fff;
		line-height: 90rpx;
		text-align: center;
		font-size: 32rpx;
		color: #666;
		position: relative;
		box-shadow: 0 2rpx 4rpx 4rpx #f4f4f4;
		.goBack{
			position: absolute;
			left:20rpx;
			line-height: 90rpx;
			font-size: 32rpx;
		}
		.tit{
			text-align: center;
		}
		.subTit{
			position: absolute;
			font-size: 26rpx;
			color:$uni-color-primary;
			top:2rpx;
			right:20rpx;
			line-height: 90rpx;
		}
	}
	.blue{
		background: $uni-color-primary;
		color:#fff;
		box-shadow: none;
	}
</style>
