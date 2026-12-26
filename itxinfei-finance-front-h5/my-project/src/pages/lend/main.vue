<template>
	<view class="uni-tab-bar">
		<view id="tab-bar" class="uni-swiper-tab box-dis-flex">
			<view v-for="(tab,index) in tabBars" :key="tab.id" class="swiper-tab-list" :class="tabIndex==index ? 'active' : ''"
			 :id="tab.id" :data-current="index" @click="tapTab">{{tab.name}}</view>
		</view>
		<swiper :current="tabIndex" class="swiper-box" :duration="300" @change="changeTab">
			<swiper-item v-for="(tab,index) in tabBars" :key="index">
				<scroll-view class="list" scroll-y @scrolltolower="loadMore(index)">
					<view class="contTop" v-if="index == 1">
						<image src="../../static/img/newHeadTop.png" mode="widthFix" class="topImg"></image>
					</view>
                    <view class="searchView" id="searchView" v-if="index == 1">
                        <view class="searchLab">
                            <view :class="{lab:true, act:mt == 0}" @tap="searchList('0')">全部</view>
                            <view :class="{lab:true, act:mt == 1}" @tap="searchList('1')">0-6个月</view>
                            <view :class="{lab:true, act:mt == 2}" @tap="searchList('2')">6-12个月</view>
                            <view :class="{lab:true, act:mt == 3}" @tap="searchList('3')">12个月以上</view>
                        </view>
                    </view>
					<block v-for="(newsitem,ind) in listData" v-if="listData.length > 0" :key="ind">
						<lend-cards :options="newsitem" @click="goDetail(`/pages/lend/details?ids=${String(newsitem.id)}`)"></lend-cards>
					</block>
					<view v-show="listData.length <= 0" class="noData">
						本区暂无数据
					</view>
					<view class="uni-tab-bar-loading" v-if="listData.length > 0">
						{{loadingText}}
					</view>
					<FooterMark></FooterMark>
				</scroll-view>
			</swiper-item>
		</swiper>
	</view>
</template>
<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'

const mt = ref(0)
let userInfo = reactive({})
const scrollLeft = ref(0)
const isClickChange = ref(false)
const tabIndex = ref(1)
const newsitems = reactive([])
let listData = reactive([])
let newlistData = reactive([])
const financeListData = reactive([])
const transferListData = reactive([])
let pageNo = ref('1')
let pageSize = ref('10')
const totalPage = ref(1)
const loadingText = ref('')
const searchData = reactive({
                    name: '',
                    description: '',
                    startPeriod: undefined,
                    endPeriod: undefined
                })
const useSearch = ref(false)
const tabBars = reactive([{
					name: '金融智投',
					id: 'guanzhu'
				}, {
					name: '新标专区',
					id: 'tuijian'
				}, {
					name: '转让专区',
					id: 'tiyu'
				}])
function inputHandle(event) {

                searchData[event.target.id] = event.target.value
            
}
function goDetail(url) {

				// 是否开户
				if (userInfo.isBindCard) {
					uni.navigateTo({url});
				}else{
					uni.navigateTo({url:'/pages/lend/openStorage'});
					uni.setStorage({key: 'openSt', data: 'lend'})
				}
			
}
function getListData() {

				const curPageNo = pageNo.value
				const curPageSize = pageSize.value
				request({
					url: `transaction/projects/indexes/q?pageNo=${curPageNo}&pageSize=${curPageSize}`,
					method: 'POST',
					params:{
						pageNo: curPageNo, pageSize: curPageSize,
						//status:1,
                        //projectStatus:'COLLECTING',
                        startPeriod: searchData.startPeriod ? searchData.startPeriod*30 : undefined,
                        endPeriod: searchData.endPeriod ? searchData.endPeriod*30 : undefined
					}
				}).then(res =>{
					if (res.data.code == 0) {
					    if (res.data.result) {
                            newlistData.splice(newlistData.length, 0, ...res.data.result.content);
                            totalPage.value = res.data.result.totalPage;
                        } else {
                            newlistData.splice(0, newlistData.length);
                        }
                        listData.splice(0, listData.length, ...newlistData)
                        loadingText.value= ''
                    }
				}).catch(err => {
					uni.showToast({
						icon: 'none',
						title: err.data.msg
					});
				})
			
}
function searchList(mt) {

                pageNo.value = 1;
                mt.value = mt
                newlistData.splice(0, newlistData.length);
                if (mt == 1){
                    searchData.startPeriod = 0
                    searchData.endPeriod = 6
                } else if (mt == 2){
                    searchData.startPeriod = 6
                    searchData.endPeriod = 12
                }else if (mt == 3){
                    searchData.startPeriod = 13
                    searchData.endPeriod = ''
                } else if (mt == 0){
                    searchData.startPeriod = ''
                    searchData.endPeriod = ''
                }

                getListData();
            
}
function getUserInfo() {

				request({
					url: `consumer/my/consumers`,
				}).then(res => {
					Object.assign(userInfo, res.data.result)
					uni.setStorage({key:'userInfo', data: res.data.result})
				}).catch(err => {
					uni.showToast({
                        icon: 'none',
                        title: err.data.msg
                    });
				})
			
}
function loadMore(e) {

				setTimeout(() => {
					addData(e);
				}, 1200);
			
}
function addData(e) {

				if (listData.length > 30) {
					loadingText.value = '没有更多了';
					return;
				}
                pageNo.value ++
				loadingText.value = '加载中...'
				getListData()
			
}
onShow(() => {

		    newlistData.splice(0, newlistData.length);
		    pageNo.value = 1;
			getListData()
			getUserInfo()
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
    .searchView{
        margin: 50rpx;
    }
	.noData{
		text-align: center;
		line-height: 200rpx;
		color:$uni-text-color-grey;
	}
    .input-row{
        background: #f4f4f4;
        border-radius: 10rpx;
        margin: 20rpx;
        padding: 20rpx;
    }
    .item{
        display: flex;
        border: solid 1px $uni-border-color;
        line-height: 58rpx;
        font-size: 28rpx;
        padding: 20rpx 0rpx;
        margin: 20rpx 5rpx;
    .uni-input{
        flex: 2;
    }
    }
    .submitBut {
        background: linear-gradient(130deg, #8a8fef, #4f57eb);
        padding: 5px 0px;
        margin: 0 30px;
        line-height: 2;
        border-radius: 50px;
        width: 80%;
        -webkit-box-flex: 1;
        -webkit-flex: 1;
        -ms-flex: 1;
        flex: 1;
        text-align: center;
        color: #fff;
    }
    .searchLab{
        display: flex;
        padding: 0px;
    .lab{
    // border:solid 1px #fff;
        flex: 1px;
        margin: 0 5px;
        font-size: 12px;
        border-radius: 4px;
        text-align: center;
        padding: 4px 0;
        color: #666;
    }
    .act{
        color:#fff;
        background:#cdd0ff;
    // border-color:#4f57eb
    }
    }
</style>
