<template>
	<view class="content withdrawal">
		<topBar title="提现" />
		
		<view class="recom box-dis-flex">
			<view class="labelItem labStateA">
				<view class="lab"><text class="icon">&#xe624;</text></view>
				<view class="but">提现申请</view>
			</view>
			<view class="labelItem interval">  • • • </view>
			<view class="labelItem labStateC">
				<view class="lab"><text class="icon">&#xe622;</text></view>
				<view class="but" >银行处理</view>
			</view>
			<view class="labelItem interval gray">  • • • </view>
			<view class="labelItem labStateC">
				<view class="lab" ><text class="icon">&#xe623;</text></view>
				<view class="but">提现成功</view>
			</view>
		</view>
		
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
			<view class="title">提现金额 <text class="gray">最高可提 {{utils.priceFormat(balance)}} 元</text></view>
			<view class="inputBox"><text class="monIcon">￥</text><m-input type="number" class="number" :value="amount" @input="setNumber" placeholder="请输入提现金额" />
			<text class="withdrawalBandle" @tap="setNumber('all')">全部提现</text>
			</view>
		</view>
		<view class="des"><text class="icon">&#xe610;</text>预计明日23:59之前提现到账 详见 <text class="withdrawalBandle"> 提现说明</text></view>
		<view class="butBox"><ButtonItems :type="subType ? 'big-blue' : 'big-gray'" size="14" value="提现" @click="submitHandle"></ButtonItems></view>
	</view>
</template>

<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'
import * as utils from '@/utils/utils'

let cardsInfo = reactive({})
const cardNumber = ref('')
let amount = ref('')
const subType = ref(false)
const balance = ref('')
function setNumber(event) {

				if (event > Number(balance.value)){
					amount.value = ''
					subType.value = false
					uni.showToast({
						icon: 'none',
						title: '提现金额输入有误 请从新输入',
					});
					return false
				}
				event === 'all' ? amount.value = balance.value :amount.value = event
				subType.value = true
			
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

				if (amount.value > 0){
					uni.navigateTo({url:`/pages/user/confirmWithdrawal?amount=${amount.value}`});
				}
			
}
onLoad((options) => {
			balance.value = options.balance ?? ''

			getCardsInfo()	
		})

</script>

<style lang="scss" scoped="true">
	.withdrawal{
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
		.recom{
		padding:30rpx;
		margin:30rpx;
		border-radius: 10rpx;
		font-size: 24rpx;
		.icon{
			font-size: 36rpx;
		}
		.labelItem{
			flex: 3;
			text-align: center;
			.lab{
				width: 76rpx;
				height: 76rpx;
				margin: 0 auto;
				line-height: 76rpx;
				text-align: center;
				border-radius: 100%;
				background: $uni-border-color;
				color:#fff;
			}
			.but{
				font-size: 28rpx;
				margin-top: 30rpx;
				padding:10rpx 10rpx;
				color:$uni-text-color-grey;
			}
		}
		.interval{
			flex: 1;
			color:$uni-color-blueb;
			padding-top:24rpx;
		}
		.gray{
			color:$uni-border-color;
		}
		.labStateA{
			.lab{
				background:$uni-color-blueb;
			}
			.but{
				color:$uni-color-blueb;
			}
		}
		.labStateB{
			.lab{
				background:$uni-color-blue;
				position: relative;
			}
			.lab::before{
				content: '';
				position: absolute;
				left: 2rpx;
				top:2rpx;
				width: 64rpx;
				height: 64rpx;
				border-radius: 100%;
				border: solid 4rpx #ffffff;
			}
			.but{
				border:solid 2rpx #ccc;
				color:$uni-color-blue;
				border-radius: 100rpx;
			}
		}
		.topHead{
			display: flex;
			.topInfo{
				flex: 1;
				color:$uni-text-color-grey;
				.param{
					font-size: 64rpx;
					color:$uni-font-org;
				}
			}
			.butItem{
				margin-top: 26rpx;
			}
		}
		.boot{
			display: flex;
			font-size: 32rpx;
			margin-top: 20rpx;
			.item{
				text-align: left;
				flex:1;
				color: $uni-font-main;
			}
		}
	}
	}
</style>
