<template>
	<view class="content mylendLog">
		<topBar title="出借记录" name="tit"></topBar>
		<scroll-view class="lendLogRoll" scroll-y @scrolltolower="loadMore()">
			<view class="cont">
				<view class="items" v-for="(item, ind) in listDatas" :key="ind">
					<view class="item">
						<view>{{item.projectName}}</view>
						<view>{{utils.priceFormat(item.amount)}} 元</view>
					</view>
					<view class="item">
						<view class="lab">{{item.createDate}}</view>
						<view class="lab">{{item.tenderStatus ? '投标成功': '投标失败' }}</view>
					</view>
				</view>
			</view>
			<view class="load" v-if="loading">
				{{loadingText}}
			</view>
		</scroll-view>
	</view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'

const dataInfo = reactive({})
const pageNo = ref(1)
const pageSize = ref(10)
const sortBy = ref('')
const loadingText = ref('')
const listDatas = reactive([])
const loading = ref(false)
function getDataInfo() {

				request({
					url: `transaction/my/tenders/q?pageNo=${pageNo.value}&pageSize=${pageSize.value}&sortBy=${sortBy.value}`,
					method: 'POST',
					params: {
						pageNo:pageNo.value,
						pageSize:pageSize.value,
						sortBy:sortBy.value
					}
				}).then(res => {
					let listDatas = listDatas
					listDatas = listDatas.concat(res.data.result.content)
					dataInfo = res.data.result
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
onLoad(() => {

			getDataInfo()
		},
        
	
})
</script>

<style scoped lang='scss'>
	.mylendLog{
		.lendLogRoll{
			height: calc(100vh - 100rpx);
		}
		.load{
			line-height: 100rpx;
			text-align: center;
			color: $uni-text-color-grey;
			font-size: 28rpx;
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
					.lab{
						color:$uni-text-color-grey;
					}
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
