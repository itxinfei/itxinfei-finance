<template>
	<view class="content confirmWithdrawal">
		<topBar title="确认提现信息" />
		
		<view class="cardsBlock">
			<view class="items"><view class="tit">提现金额</view><view class="val">{{utils.priceFormat(amount)}} 元</view></view>
			<view class="items"><view class="tit">手续费</view><view class="val">0.00 元</view></view>
			<view class="items"><view class="tit">实际提现金额</view><view class="val">{{utils.priceFormat(amount)}} 元</view></view>
		</view>
		
		<view class="cardsBlock">
			<view class="items"><view class="tit">开户名</view><view class="val">{{fullName}}</view></view>
			<view class="items"><view class="tit">银行卡号</view><view class="val">{{cardsInfo.bankName}} (尾号{{cardNumber}})</view></view>
		</view>
		
		<view class="des"><text class="icon">&#xe610;</text>预计明日23:59之前提现到账 详见 <text class="withdrawalBandle"> 提现说明</text></view>
		<view class="butBox"><ButtonItems type="big-blue" size="14" value="确认提现" @click="submitHandle"></ButtonItems></view>
	</view>
</template>

<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'
import * as utils from '@/utils/utils'

let cardsInfo = reactive({})
const cardNumber = ref('')
const amount = ref('')
const fullName = ref('')
function getCardsInfo() {

				request({
					url: 'consumer/my/bank-cards',
				}).then(res => {
					Object.assign(cardsInfo, res.data.result)
					let num = res.data.result.cardNumber
					let name = res.data.result.fullName
					fullName.value = name.replace(name.charAt(0), '*')
					cardNumber.value = num.substr(num.length-4)
				}).catch(err => {
					uni.showToast({
						icon: 'none',
						title: err.data.msg
					});
				})
			
}
function submitHandle() {

				request({
					url: 'consumer/my/withdraw-records',
					loading: true,
					params:{
						amount: amount.value,
						callbackUrl:`${utils.getBaseUrl()}/#/pages/common/success?st=3`
					}
				}).then(res => {
					const urlData = res.data.result
					const url = `${urlData.depositoryUrl}?serviceName=${urlData.serviceName}&platformNo=${urlData.platformNo}&reqData=${urlData.reqData}&signature=${urlData.signature}`
					window.location.href = url
				}).catch(err => {
					uni.showToast({
						icon: 'none',
						title: err.data.msg
					});
				})
			
}
onLoad((options) => {
			amount.value = options.amount ?? ''

			getCardsInfo()	
		})

</script>

<style lang="scss" scoped="true">
	.confirmWithdrawal{
		.items{
			display: flex;
			justify-content: space-between;
			line-height: 80rpx;
			font-size: 28rpx;
			.tit{
				color:$uni-text-color-grey;
			}
		}
		.gray{
			color:$uni-text-color-grey;
			margin-left: 20rpx;
		}
		.withdrawalBandle{
			color:$uni-color-primary;
			line-height: 50rpx;
		}
		.des{
			color:$uni-text-color-grey;
			font-size: 24rpx;
			padding:0 30rpx;
			.icon{
				font-size: 24rpx;
				margin-right: 10rpx;
			}
		}
		.butBox{
			padding: 10px 30rpx;
			
		}
	}
</style>

