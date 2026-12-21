<template>
	<view class="uni-tab-bar audit">
		<topBar title='审核中' />
		<view class="cardsBlock">
			<view class="act">
				<view class="card"><text class="icon">&#xe616;</text></view>
				<view>填写基本信息</view>
			</view>
			<view class="ellipsis"> <text class="lab" v-for="(it, ind) in num" :key="ind">•</text> </view>
			<view class="notbegun">
				<view class="card"><text class="icon">&#xe618;</text></view>
				<view>信用审批</view>
			</view>
		</view>
		<view class="icoImg">
			<view class="timeIcon"><image src="../../static/img/timeIco.png" class="time"></image></view>
			<view class="">资料审核中</view>
		</view>
		<view class="butbox"><ButtonItems value="返回首页" @click="goPath" type="big-blue"/></view>
	</view>
</template>
<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'

const num = reactive([1,2,3,4,5,6])
function goPath() {

				uni.switchTab({
					url: '/pages/borrow/borrow'
				});
			
}
</script>

<style scoped lang="scss">
	.audit{
		.cardsBlock{
			margin-top: 40rpx;
			text-align: center;
			display: flex;
			padding: 50rpx 30rpx;
			.ellipsis{
				flex: 1;
				color:#d2d7ff;
				line-height: 80rpx;
				.lab{
					margin: 0 20rpx;
				}
			}
			.act{
				color:#d2d7ff;
				.icon{
					font-size: 80rpx;
					margin-bottom: 20rpx;
				}
			}
			.notbegun{
				color:#ccc;
				.icon{
					font-size: 80rpx;
					margin-bottom: 20rpx;
				}
			}
		}
		.icoImg{
			text-align: center;
			color:$uni-color-primary;
			padding: 40rpx 0;
			.timeIcon{
				.time{
					width: 139rpx;
					height: 139rpx;
				}
			}
		}
		.butbox{
			padding: 0 80rpx;
		}
	}
</style>

