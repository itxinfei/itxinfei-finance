<template>
	<view class="content lendSuccess">
		<topBar sub="完成" title="出借成功" noBack @click="goPath('/pages/lend/main')" name="tit"></topBar>
		<view class="cardsBlock successCard">
			<view class="title">购买成功</view>
			<view class="des">购买金额 {{utils.priceFormat(callBackData.amount)}}元</view>
			<view class="title">回款方式</view>
			<view class="des">{{callBackData.project.repaymentWay}}</view>
			<view class="title">预计收益 {{utils.priceFormat(callBackData.expectedIncome)}}元</view>
			<view class="last">年利率{{utils.ratePercent(callBackData.project.annualRate)}}% 项目期限 {{callBackData.project.period/30}}个月</view>
		</view>
	</view>
</template>

<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import * as utils from '@/utils/utils'

const submitOpen = ref(true)
let callBackData = reactive({})
const submitBut = computed(() => {

				return submitOpen.value ? 'big-blue' : 'big-gray'
			
})
function goPath(url) {

				uni.switchTab({url})
			
}
onLoad(() => {

			const storedData = uni.getStorageSync('lendDataInfo')
			if (storedData) Object.assign(callBackData, storedData)
		})

</script>

<style lang="scss">
	.lendSuccess{
		.successCard{
			padding-left:50rpx;
			.title, .des, .last{
				position: relative;
				padding: 0 0 0 60rpx;
				margin-bottom: 10rpx;
				
			}
			.last{
				color:$uni-text-color-grey;
			}
			.des{
				color:$uni-text-color-grey;
				margin-bottom: 80rpx;
			}
			.title::after{
				position: absolute;
				content: '';
				left: 0;
				top:8rpx;
				width:20rpx;
				height: 20rpx;
				border-radius: 100%;
				background: #4f57eb;
			}
			.des::after{
				position: absolute;
				content: '';
				left: 10rpx;
				top:4rpx;
				width:2rpx;
				height: 100rpx;
				border-radius: 100%;
				background: #cdd0ff;
			}
		}
	}
</style>
