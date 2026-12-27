<template>
	<view class="content pay">
		<topBar title="充值" />
		<view class="cardsBlock">
			<view class="backInfo">
				<image src="../../static/img/backIco.png" class="backIco"></image>
				<view>
					<view class="title">{{cardsInfo.bankName}} 尾号{{cardNumber}}</view>
					<view>单笔2000 单日100,000</view>
				</view>
			</view>
		</view>
		<view class="cardsBlock">
			<view class="title">充值金额</view>
			<view class="inputBox"><text class="monIcon">￥</text><m-input type="text" class="number" @input="setNumber" placeholder="请输入充值金额" /><text>元</text></view>
			<view class="allQuota">可用金额： {{utils.priceFormat(balance)}}元</view>
		</view>
		<view class="butBox"><ButtonItems type="big-blue" size="14" value="充值" @click="submitHandle"></ButtonItems></view>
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
const balance = ref('')
function setNumber(event) {

				amount.value = event
			
}
function getCardsInfo() {

				request({
					url: 'consumer/my/bank-cards',
				}).then(res => {
					Object.assign(cardsInfo, res.data.result)
					let num = res.data.result.cardNumber
					cardNumber.value = num.substr(num.length-4)
				}).catch(err => {
					uni.showToast({
						icon: 'none',
						title: err.data.msg
					});
				})
			
}
function submitHandle() {

				if(amount.value <= 0 ){
					uni.showToast({
						icon: 'none',
						title: '请输入正缺的充值金额！',
					});
					return false
				}
				request({
					url: 'consumer/my/recharge-records',
					loading: true,
					params:{
						amount: amount.value,
						callbackUrl:`${utils.getBaseUrl()}/#/pages/common/success?st=2`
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
			balance.value = options.balance ?? ''

			getCardsInfo()	
		})

</script>

<style lang="scss" scoped="true">
	.pay{
		.backInfo{
			display: flex;
			font-size: 28rpx;
			color:$uni-text-color-grey;
			line-height: 42rpx;
			.backIco{
				width: 84rpx;
				height: 84rpx;
				border-radius: 100%;
				margin-right: 20rpx;
			}
			.title{
				color:$uni-text-color-greyb;
			}
		}
		.inputBox{
			display: flex;
			.monIcon{
				position: relative;
				top:5px;
				margin-right: 10rpx;
			}
		}
		.title{
			margin-bottom: 30rpx;
			
		}
		.number{
			flex: 1;
		}
		.allQuota{
			padding: 20rpx 0;
			color:$uni-text-color-grey;
			margin-top:10rpx;
			border-top:solid 1px $uni-border-color;
		}
		.butBox{
			padding: 10px 30rpx;
			
		}
	}
</style>
