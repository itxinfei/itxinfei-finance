<template>
	<view class="content repayment">
		<topBar title='还款' sub='借还记录' @click="goPath('/pages/borrow/log')"/>
		<view class="head">
			<view class="">未还本金（元）</view>
			<view class="price">1989.00</view>
		</view>
		<view class="headFoot">
			共有一笔 未结清
		</view>
		<view class="cardsBlock items" v-for="(it, index) in num" >
			<view class="top">
				<view class="check"><checkbox value="cb" checked="true" /></view>
				<view class="info">
					<view><text class="pirce">6.00</text>元</view>
					<view>01月02日应还</view>
				</view>
				<view class="start">
					<view> 1/12期 <text class="icon">&#xe61b;</text></view>
					<view class="st cl-blue"> 正常 </view> <!-- <view class="cl-red"> 逾期 </view> -->
				</view>
			</view>
			<view class="foot">2019年01月01日借款1000.00元</view>
			<view class="footer">
				<view class="lt">
					<view>
						<text class="tit">合计（元）：</text>0.00
					</view>
					<view>元</view>
				</view>
				<view class="rt" @tap="goPath('/pages/borrow/confirmRepay')">确认还款</view>
			</view>
		</view>
	</view>
</template>
<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'

const num = reactive([1,2,3,4,5,6])
function goPath(url) {

				uni.navigateTo({url});
			
}
</script>

<style scoped lang="scss">
	.repayment{
		font-size: 28rpx;
		padding-bottom: 120rpx;
		.head{
			background: $uni-color-primary;
			color:#fff;
			padding:40rpx;
			.price{
				font-size: 100rpx;
				margin: 40rpx 0 0rpx;
			}
		}
		.headFoot{
			line-height: 100rpx;
			padding:0 40rpx;
			box-shadow: 0 4rpx 4rpx 0rpx $uni-border-color;
			color:$uni-text-color-greyb;
		}
		.items{
			margin:30rpx 0rpx 0 0;
			font-size: 28rpx;
			color:$uni-text-color-grey;
			border-radius: 0;
			.top{
				padding:0 30rpx 30rpx;
				display: flex;
				width: calc(100% - 30rpx);
				border-bottom: solid 1px $uni-border-color; 
				line-height: 60rpx;
				.check{
					width: 100rpx;
					display: flex;
					align-items: center;
					transform: scale(0.8);
				}
				.info{
					flex:1;
					.pirce{
						font-size: 40rpx;
						color: $uni-text-color-greyb;
					}
				}
				.start{
					width: 200rpx;
					text-align: right;
					.icon{
						font-size: 32rpx;
						margin-left: 20rpx;
					}
					.st{
						font-size: 24rpx;
					}
				}
			}
			.foot{
				color:$uni-text-color-greyb;
				padding-top:30rpx;
			}
		}
	}
</style>

