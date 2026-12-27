<template>
	<view class="content lendLog">
		<topBar title="出借记录" name="tit"></topBar>
		<scroll-view class="lendLogRoll" scroll-y @scrolltolower="loadMore()">
			<view class="title">
				<view>出借人/出借时间</view>
				<view>出借金额/出借方式</view>
			</view>
			<view class="cont">
				<view class="items" v-for="(item, ind) in listDatas" :key="ind">
					<view class="item">
						<view>{{item.consumerUsername}}</view>
						<view>{{utils.dateFormat({date:item.createDate, rule:'y-m-d h:m:s'})}}</view>
					</view>
					<view class="item">
						<view>{{utils.priceFormat(item.amount)}}</view>
						<view>{{item.tenderWay}}</view>
					</view>
				</view>
			</view>
			<view class="load" v-if="loading">
				{{loadingText}}
			</view>
		</scroll-view>
		<!-- <view class="footerBut" @tap="submitData">授权出借</view> -->
	</view>
</template>

<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'
import * as utils from '@/utils/utils'

let dataInfo = reactive({})
let pageNo = ref(1)
let pageSize = ref(10)
let sortBy = ref('')
const id = ref('')
const loadingText = ref('')
let listDatas = reactive([])
const loading = ref(false)
function getDataInfo() {

				request({
					url: `transaction/tenders/projects/${id.value}?pageNo=${pageNo.value}&pageSize=${pageSize.value}&sortBy=${sortBy.value}`,
					params: {
						pageNo:pageNo.value,
						pageSize:pageSize.value,
						sortBy:sortBy.value
					}
				}).then(res => {
					listDatas.splice(listDatas.length, 0, ...res.data.result)
					Object.assign(dataInfo, res.data.result)
					loadingText.value= ''
				    loading.value = false
				}).catch(err => {
					uni.showToast({
						icon: 'none',
						title: err.data.msg
					});
				})
			
}
function dataAdd() {

				if (pageNo.value == dataInfo.totalPage){
					loadingText.value= '没有更多了'
					loading.value = true
				}else{
					pageNo.value++
					getDataInfo()
				}
			
}
function loadMore(e) {

				loadingText.value= '数据加载中...'
				loading.value = true
				dataAdd()
			
}
onLoad((options) => {
			id.value = options.id ?? ''

			getDataInfo()
		})

</script>

<style scoped lang='scss'>
	.lendLog{
		.lendLogRoll{
			height: calc(100vh - 100rpx);
		}
		.load{
			line-height: 100rpx;
			text-align: center;
			color: $uni-text-color-grey;
		}
		.title{
			line-height: 80rpx;
			font-size: 28rpx;
			color:$uni-text-color-grey;
			padding:0 30rpx;
			display: flex;
			justify-content: space-between;
			border-bottom: solid 1px $uni-border-color;
		}
		.cont{
			.items{
				border-bottom: solid 1px $uni-border-color;
				font-size: 28rpx;
				line-height: 60rpx;
				padding:10rpx 0; 
				.item{
					display: flex;
					justify-content: space-between;
					padding:0 30rpx;

				}
			}
		}
		.footerBut{
			background: #4f57eb;
			color:#fff;
			font-size: 32rpx;
			line-height: 90rpx;
			position: fixed;
			left: 0 ;
			bottom:0;
			width: 100%;
			text-align: center;
		}
	}
</style>
