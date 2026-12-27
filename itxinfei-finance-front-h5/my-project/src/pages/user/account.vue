<template>
	<view class="content account">
		<view class="topHead">
			<topBar title="账户余额" type="blue"></topBar>
			<view class="acc">账户余额(元)</view>
			<view class="pir">{{utils.priceFormat(userInfo.balance)}}</view>
		</view>
		<view class="frozenPirce">
			<view>冻结金额：{{utils.priceFormat(userInfo.freezeAmount)}}</view>
			<view class="icon">&#xe61b;</view>
		</view>
		<view class="action">
			<view class="add" @tap="goPath(`/pages/user/pay?balance=${userInfo.balance}`)">
				<text class="icon" >&#xe614;</text>充值
			</view>
			<view class="res" @tap="goPath(`/pages/user/withdrawal?balance=${userInfo.balance}`)">
				<text class="icon">&#xe615;</text>提现
			</view>
		</view>
	</view>
</template>

<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'
import * as utils from '@/utils/utils'

let userInfo = reactive({})
function goPath(url) {

				uni.getStorage({key:'userInfo',success(res) {
					if (res.data.isBindCard){
						uni.navigateTo({url})
					} else {
						uni.navigateTo({url: '/pages/lend/openStorage'})
					}
				}})
				
			
}
function getData() {

				request({
					url:'consumer/my/balances',
				}).then(res => {
					Object.assign(userInfo, res.data.result)
				}).catch(err => {
					uni.showToast({
						icon: 'none',
						title: err.data.msg
					});
				})
			
}
onLoad(() => {

			getData()
		})

</script>

<style lang="scss">
	.account{
		color:#fff;
		font-size: 24rpx;
		.topHead{
			padding:0rpx 30rpx 30rpx 0rpx;
			background: $uni-color-primary;
			.acc{
				padding:30rpx 30rpx 0 30rpx;
			}
			.pir{
				font-size: 70rpx;
				padding:30rpx;
			}
			
		}
		.frozenPirce{
			background: #4f69eb;
			padding:0 30rpx;
			line-height: 100rpx;
			display: flex;
			justify-content: space-between;
			.icon{
				font-size: 24rpx;
			}
		}
		.action{
			box-shadow: 0 4rpx 4rpx 0rpx  $uni-border-color;
			padding: 30rpx;
			line-height: 40rpx;
			display: flex;
			color:#5b63f1;
			text-align: center;
			.add,.res{
				flex:1;
			}
			.add{
				border-right: solid 1px $uni-border-color;
			}
			.icon{
				font-size: 24rpx;
				margin-right: 6rpx;
			}
		}
	}
</style>
