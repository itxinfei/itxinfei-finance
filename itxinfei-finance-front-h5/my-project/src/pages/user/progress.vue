<template>
	<view class="uni-tab-bar progress">
		<topBar title='收款进度' />
		<view id="tab-bar" class="uni-swiper-tab box-dis-flex">
			<view v-for="(tab,index) in tabBars" :key="tab.id" class="swiper-tab-list" :class="tabIndex==index ? 'active' : ''"
			 :id="tab.id" :data-current="index" @click="tapTab">{{tab.name}}</view>
		</view>
		<swiper :current="tabIndex" class="swiper-box" :duration="300" @change="changeTab">
			<swiper-item v-for="(tab,index1) in newsitems" :key="index1">
				<scroll-view class="list" scroll-y @scrolltolower="loadMore(index1)">
					<view class="title">
						<view>待收本金5,858.86元</view>
						<view>待收利息58.86元</view>
					</view>
					<view class="cardsBlock cards">
						<view class="tit">
							<view>1期</view>
							<view>应收日：19-3-23</view>
						</view>
						<view class="cont">
							<view class="row">
								<view class="col">8.23元</view>
								<view class="col text-algin-cn">57566元</view>
								<view class="col text-algin-rt">4.23元</view>
							</view>
							<view class="row gray">
								<view class="col">收款金额</view>
								<view class="col text-algin-cn">本金</view>
								<view class="col text-algin-rt">利息</view>
							</view>
						</view>
					</view>
				</scroll-view>
			</swiper-item>
		</swiper>
	</view>
</template>
<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'

const scrollLeft = ref(0)
const isClickChange = ref(false)
const tabIndex = ref(0)
let newsitems = reactive([])
const tabBars = reactive([{
					name: '已收期次（4）',
					id: 'guanzhu'
				}, {
					name: '待收期次（8）',
					id: 'tuijian'
				}])
function goDetail(e) {

				uni.navigateTo({
					url: '/pages/lend/details'
				});
			
}
function close(index1, index2) {

				uni.showModal({
					content: '是否删除本条信息？',
					success: (res) => {
						if (res.confirm) {
							newsitems[index1].data.splice(index2, 1);
						}
					}
				})
			
}
function loadMore(e) {

				setTimeout(() => {
					addData(e);
				}, 1200);
			
}
function addData(e) {

				if (newsitems[e].data.length > 30) {
					newsitems[e].loadingText = '没有更多了';
					return;
				}
				for (let i = 1; i <= 10; i++) {
					newsitems[e].data.push(tpl['data' + Math.floor(Math.random() * 5)]);
				}
			
}
onLoad(() => {

			newsitems.splice(0, newsitems.length, ...randomfn())
		})

</script>

<style scoped lang="scss">
	.swiper-tab-list{
		flex: 1;
	}
	.topImg{
		width: 700rpx;
		margin-left: 50%;
		transform: translateX(-50%);
	}
	.uni-tab-bar-loading {
		text-align: center;
		font-size: 28rpx;
		color: #999;
	}
	.uni-swiper-tab{
		border-bottom: solid 2rpx $uni-border-color;
	}
	.progress{
		.title{
			display: flex;
			justify-content: space-between;
			padding: 30rpx 34rpx 0;
			font-size:24rpx;
			color:$uni-text-color-grey;
		}
		.cards{
			padding-top: 10rpx;
			font-size: 28rpx;
			.tit{
				display: flex;
				justify-content: space-between;
				border-bottom: solid 2rpx $uni-border-color;
				line-height: 60rpx;	
			}
			.cont{
				padding-top: 20rpx;
				.row{
					line-height: 40rpx;
					display: flex;
					.col{
						flex:1;
					}
				}
				.gray{
					color:$uni-text-color-grey;
				}
			}
		}
	}
</style>

