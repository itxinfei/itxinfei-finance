<template>
	<view class="uni-tab-bar claims">
		<topBar title='借还记录' />
		<view id="tab-bar" class="uni-swiper-tab box-dis-flex">
			<view v-for="(tab,index) in tabBars" :key="tab.id" class="swiper-tab-list" :class="tabIndex==index ? 'active' : ''"
			 :id="tab.id" :data-current="index" @click="tapTab">{{tab.name}}</view>
		</view>
		<swiper :current="tabIndex" class="swiper-box" :duration="300" @change="changeTab">
			<swiper-item v-for="(tab,index) in tabBars" :key="index">
				<scroll-view class="list" scroll-y @scrolltolower="loadMore(index)">
					<view class="cards" v-for="(tab,ind) in showData" :key="ind">
						<view class="cont">
							<view class="row" @tap="goPath('/')">
								<view class="col">
									<view><text class="price">{{utils.priceFormat(tab.amount)}}</text> 元</view>
									<view class="gray"> {{tabIndex == 0 ? utils.dateFormat({date:tab.createDate, rule:'y年m月d日'}) : utils.dateFormat({date:tab.repaymentDate, rule:'y年m月d日'})}} {{tabIndex == 0 ? '借款' : '还款'}} </view>
								</view>
								<view class="date"> {{tabIndex == 0 ? `共 ${tab.period / 30} 期` : ``}} </view>
								<view class="act" v-show="tabIndex == 0">
									<ButtonItems type="med-gray-empty" value="待审核" v-if="tab.status == 0" />
									<ButtonItems type="med-gray-empty" @click="goPath('/pages/borrow/borrowDet')" value="募集中" v-if="tab.status == 1 && tab.projectStatus == 'COLLECTING'" />
									<ButtonItems type="med-blue-empty" @click="goPath('/pages/borrow/borrowDet')" value="还款中" v-if="tab.status == 1 && tab.projectStatus == 'REPAYING'" />
									<ButtonItems type="med-blue-empty" @click="goPath('/pages/borrow/borrowDet')" value="已完成" v-if="tab.status == 1 && tab.projectStatus == 'FINISH' " />
								</view>
								<view class="act" v-show="tabIndex != 0"> 
									<text @click="goPath('/pages/borrow/borrowDet')" >{{tab.withholdWay}} > </text>
								</view>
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
import { requestFn as request } from '@/utils/request'
import * as utils from '@/utils/utils'

const scrollLeft = ref(0)
const isClickChange = ref(false)
const tabIndex = ref(0)
const newsitems = reactive([])
const pageNo = ref(1)
const pageSize = ref(10)
const order = ref('asc')
const sortBy = ref('')
const pageNoB = ref(1)
const pageSizeB = ref(10)
const orderB = ref('asc')
const sortByB = ref('')
const loanData = reactive([])
const borrowData = reactive([])
const showData = reactive([])
const tabBars = reactive([{
					name: '借款记录',
					id: 'guanzhu'
				}, {
					name: '还款记录',
					id: 'tuijian'
				}])
function goPath(url) {

				uni.navigateTo({url})
			
}
function getData() {

				if (tabIndex.value == 0) {
					getLoanData()
				} else {
					getBorrowData()
				}
			
}
onLoad(() => {

			getData()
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
	.claims{
		.cards{
			padding: 10rpx 0;
			font-size: 28rpx;
			border-bottom: solid 2rpx $uni-border-color;
			.cont{
				padding: 0 30rpx;
				.row{
					line-height: 60rpx;
					padding:20rpx 0;
					display: flex;
					.col{
						flex:1;
						.price{
							font-size: 40rpx;
						}
					}
					.date,.act{
						display: flex;
						align-items: center;
						text-align: center;
						line-height: 30rpx;
					}
					.date{
						padding-right: 40rpx;
						color: $uni-text-color-greyb;
					}
				}
				.gray{
					color:$uni-text-color-grey;
				}
			}
		}
	}
</style>

