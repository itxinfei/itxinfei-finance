<template>
	<view class="content borrwDet">
		<topBar title='还款详情'/>
		<view class="head">
			<view class="">01月01日借款( 元)</view>
			<view class="row"><text class="price">1989.00</text></view>
		</view>
		<view class="cardsBlock items">
			<view class="titItems clborder"> 
				<view class="item">
					<view>本金</view>
					<view class="icon"> 17200.00 </view>
				</view>
			</view>
			<view class="titItems"> 
				<view class="item">
					<view>息费</view>
					<view class="icon"> 18.00 </view>
				</view>
			</view>
			<view class="titItems"> 
				<view class="item">
					<view>罚息</view>
					<view class="icon"> 0.00 </view>
				</view>
			</view>
			<view class="titItems"> 
				<view class="item">
					<view>违约金</view>
					<view class="icon"> 0.00 </view>
				</view>
			</view>
			<view class="titItems"> 
				<view class="item">
					<view>还款期数</view>
					<view class="icon"> 3/12 期 </view>
				</view>
			</view>
			<view class="titItems"> 
				<view class="item">
					<view>借款详情</view>
					<view class="icon cl-blue"> 查看 </view>
				</view>
			</view>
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
	.borrwDet{
		font-size: 28rpx;
		padding-bottom: 120rpx;
		.head{
			background: $uni-color-primary;
			color:#fff;
			padding:40rpx;
			.row{
				margin: 40rpx 10rpx 0 0;
				.price{
					font-size: 100rpx;
				}
			}
		}
		.items{
			margin:30rpx 0 0;
			font-size: 28rpx;
			color:$uni-text-color-grey;
			border-radius: 0;
			padding:0 30rpx;
			.titItems{
				line-height: 60rpx;
				padding:20rpx 0;
				border-top:solid 1px $uni-border-color;
				.item{
					display: flex;
					justify-content: space-between;
				}
				.tit{
					color:$uni-text-color-greyb;
				}
				.des{
					color:$uni-text-color-grey;
				}
				.icon{
					font-size: 26rpx;
				}
			}
		}
	}
</style>

