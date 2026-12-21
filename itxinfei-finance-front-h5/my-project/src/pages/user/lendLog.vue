<template>
	<view class="content">
		<topBar title='出借记录' />
		<scroll-view class="lendLog" scroll-y @scrolltolower="loadMore()">
			<view class="cardsBlock" v-for="(item, index) in listDatas" :key="index">
				<view class="title">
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
					url: `transaction/my/tenders/q`,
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

<style lang="scss" scoped>
	.lendLog{
		padding-top: 10rpx;
		font-size: 28rpx;
		height: calc(100vh - 100rpx);
		.title{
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
		.load{
			line-height: 100rpx;
			text-align: center;
			color: $uni-text-color-grey;
		}
	}
</style>
