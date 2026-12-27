<template>
	<view class="content confirmLend">
		<topBar title="出借确认" name="tit"></topBar>
		<view class="cardsBlock topCards">
			<view class="title">
				{{objName}}
			</view>
			<view class="info">
				<view class="top">
					<view class="tit"> 出借金额 </view>
					<view >￥ <text class="price">{{utils.priceFormat(amount)}}</text></view>
				</view>
				<view><text>账户余额：</text> {{utils.priceFormat(userInfo.balance)}} </view>
			</view>
			<!-- <view class="bot">
				历史参考收益 <text class="pir">222.22</text> 元（不代表未来收益）
			</view> -->
		</view>
		<view class="cardsBlock balance">
			<view class="">
				<radio value="r2" class="redioCk" checked/> 余额支付
			</view>
			<view>
				{{utils.priceFormat(amount)}}元
			</view>
		</view>
		<view class="labTitle"><label class="radio cl-main" @tap="redioHandle"><radio value="r2" class="redioCk"  />我同意《用户服务协议》《风险提示》</label></view>
		<view class="itBut"><ButtonItems :type="submitBut" @click="submitHandle" size="14" value="确认出借"></ButtonItems></view>
	</view>
</template>

<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'
import * as utils from '@/utils/utils'

const submitOpen = ref(false)
const id = ref('')
const amount = ref('')
const objName = ref('')
let userInfo = reactive({})
function getInterface() {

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
function redioHandle() {

				submitOpen.value = true
			
}
function submitHandle() {

				if (userInfo.balance < amount){
					uni.showToast({
						icon: 'none',
						title: '余额不足，请充值后再试！',
					});
				    return false; 
				}
				request({
					url:'transaction/my/tenders',
					method: 'POST',
					loading: true,
					params:{
						id: id.value,
						amount: amount.value
					}
				}).then(res => {
					uni.setStorage({key:'lendDataInfo',data: res.data.result,success() {
						uni.navigateTo({url:'/pages/lend/lendSuccess'})
					}})
				}).catch(err => {
					uni.showToast({
						icon: 'none',
						title: err.data.msg,
					});
				})
				
			
}
onLoad((options) => {
			id.value = options.id ?? ''
			amount.value = options.amount ?? ''
			objName.value = options.objName ?? ''

			getInterface()
		})

</script>

<style lang="scss">
	.confirmLend{
		font-size: 28rpx;
		.topCards{
			margin-top: 40rpx;
			padding: 0;
			.title, .bot{
				padding: 0 30rpx;
				font-size: 28rpx;
				line-height: 3;
				border-bottom: solid 1px $uni-border-color;
			}
			.bot{
				padding: 0 30rpx;
				font-size: 28rpx;
				line-height: 3;
				border:none;
				border-top: solid 1px $uni-border-color;
			}
			.info{
				padding: 30rpx;
				display: flex;
				justify-content: space-between;
				.top{
					.tit{
					  margin-bottom: 20rpx;
					}
				}
				.price{
					font-size: 50rpx;
				}
			}
		}
		.balance{
			display: flex;
			justify-content: space-between;
		}
		.labTitle{
			margin-top: 30rpx;
			font-size: 24rpx;
			margin: 5px 20px 0px 20px;
			color:$uni-text-color-grey;
		}
		.itBut{
			margin:20rpx auto;
			width: 86%;
		}
		.redioCk{
			position: relative;
			top:-4rpx;
			transform:scale(0.6); 
		}
	}
	
</style>
