<template>
	<view class="content plan">
		<topBar title='还款计划'/>
		<view class="title">
			每期等额还款，共计 12期，还款日将按期自动扣款
		</view>
		<view class="items" v-for="(it,ind) in num">
			<view class="tit">
				<view><text class="pri">100.41</text> 元</view>
				<view>04月19日</view>
			</view>
			<view class="des">含息费20.90 元</view>
		</view>
	</view>
</template>
<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'

const num = reactive([1,2,3,4,5,6])
function goPath(url) {

				uni.switchTab(url);
			
}
</script>

<style scoped lang="scss">
	.plan{
		.title{
			color:$uni-text-color-grey;
			line-height: 100rpx;
			font-size: 28rpx;
			padding:0 30rpx;
		}
		.items{
			box-shadow: 0 0 4rpx 0 $uni-border-color;
			padding:30rpx;
			font-size: 28rpx;
			.tit{
				color:$uni-text-color-greyb;
				display: flex;
				justify-content: space-between;
				.pri{
					font-size: 40rpx;
				}
			}
			.des{
				color:$uni-text-color-grey;
				line-height: 60rpx;
			}
		}
	}
</style>

