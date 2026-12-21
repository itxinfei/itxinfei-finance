<template>
	<view class="content lendDetails">
		<topBar title="借款"></topBar>
		<view class="topHead">
			<view class="lendInfo">
			<view class="box">
				<view><text class="num">{{details.annualRate * 100}}</text> %</view>
				<view class="des">约定借款年华利率</view>
				<view class="items">
					<view>期限{{details.period/30}}个月</view>
					<view> 风险等级B </view>
				</view>
				<view class="items">
					<view class="progressBar"><view class="progress" :style="proWid" ></view></view>
				</view>
				<view class="items">
					<view>总额：{{utils.priceFormat(details.amount)}}</view>
					<view> 剩余总额： {{utils.priceFormat(details.remainingAmount)}}</view>
				</view>
			</view>
			<view class="bot" @tap="goPath">
				<view>{{details.tenderCount}}人出借</view>
				<view> > </view>
			</view>
			</view>
			<view class="cardsBlock infoCont">  
			<view class="tit">
				债券满30天可申请转让
			</view>
			<view class="progressBarX"><view class="progressX" style="width: 80%;"></view></view>
			<view class="info">
				<view class="it">满标计息</view>
				<view class="it">每月收款</view>
				<view class="it">每月收款...</view>
				<view class="it">每月收款</view>
			</view>
		</view>
		
		</view>
		
		<view class="uni-tab-bar">
			<view id="tab-bar" class="uni-swiper-tab box-dis-flex">
				<view class="swiper-tab-list" :class="tabIndex==0 ? 'active' : ''" @click="tapTab(0)">原始借款人信息</view>
				<view class="swiper-tab-list" :class="tabIndex==1 ? 'active' : ''" @click="tapTab(1)">信用与认证</view>
				<view class="swiper-tab-list" :class="tabIndex==2 ? 'active' : ''" @click="tapTab(2)">收款计划</view>
			</view>
			<swiper :current="tabIndex" class="swiper-box" :duration="300" @change="changeTab">
				<swiper-item >
					<scroll-view class="cont" scroll-y>
						<view class="block">
							<view class="items"><view>姓名</view> <view>{{userInfo.fullname}}</view></view>
							<view class="items"><view>年龄</view> <view>{{userInfo.age}}</view></view>
							<view class="items"><view>性别</view> <view>{{userInfo.gender}}</view></view>
							<view class="items"><view>出生年月</view> <view>{{userInfo.birthday}}</view></view>
							<view class="items"><view>手机号</view> <view>{{utils.numReplaceStar(userInfo.mobile,3,7)}}</view></view>
							<view class="items"><view>身份证</view> <view>{{utils.numReplaceStar(userInfo.idNumber,4,14)}}</view></view>
							<image src="../../static/img/ov.png" mode="" class="waterMark"></image>
						</view>
					</scroll-view>
				</swiper-item>
				<swiper-item >
					<scroll-view class="cont" scroll-y >
						<view class="block">
							<view class="noData">
								暂无数据！
							</view>
						</view>
						<view class="block" v-if= "creditData.data">
							<view class="items"><view>姓名</view> <view>张三</view></view>
							<view class="items"><view>年龄</view> <view>12</view></view>
							<view class="items"><view>性别</view> <view>男</view></view>
							<view class="items"><view>出生年月</view> <view>89-7-12</view></view>
							<image src="../../static/img/ov.png" mode="" class="waterMark"></image>
						</view>
						<view class="block" v-if="creditData.data">
							<view class="title">
								工作信息
							</view>
							<view class="items"><view>姓名</view> <view>张三</view></view>
							<view class="items"><view>年龄</view> <view>12</view></view>
							<view class="items"><view>性别</view> <view>男</view></view>
							<view class="items"><view>出生年月</view> <view>89-7-12</view></view>
						</view>
					</scroll-view>
				</swiper-item>
				<swiper-item >
					<scroll-view class="cont" scroll-y>
						<view class="block">
							<view class="items"><view>期次</view> <view>本金(元)</view><view>利息(元)</view> <view>状态</view></view>
							<view class="items" v-for="(item, index) in planData" :key="index" >
								<view>{{item.planItem}}期</view><view>{{item.amount.toFixed(2)}}</view> <view>{{item.interest.toFixed(2)}}</view> <view>{{item.st}}</view>
							</view>
						</view>
					</scroll-view>
				</swiper-item>
			</swiper>
		</view>
		<view class="ButList" v-if="details.remainingAmount > 0">
			<view class="inpbox"><input type="number" class="inpMonay" v-model="money" :placeholder="`金额不得高于${details.remainingAmount}`"> <text>元</text></view>
			<view class="but" @tap="submitHandle">授权出借</view>
		</view>
		<view class="ButList" v-if="details.remainingAmount <= 0">
			<view class="gray">已售完</view>
		</view>
	</view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'

const scrollLeft = ref(0)
const isClickChange = ref(false)
const tabIndex = ref(0)
const ids = ref(this.$route.query.ids)
const details = reactive({})
const userInfo = reactive({})
const creditData = reactive({})
const newsitems = reactive([])
const planData = reactive([])
const objName = reactive([])
const money = ref('')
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
const proWid = computed(() => {

			return `width:${(details.amount - details.remainingAmount)/details.amount*100}%`
		
})
watch(money, () => {

			computPlanData(details, stVal)
		
})
function submitHandle() {

			if (money.value && 0 < money.value &&  money.value <= Number(details.remainingAmount)){
				uni.navigateTo({url:`/pages/lend/confirmLend?id=${ids.value}&amount=${money.value}&objName=${objName}`})
			}else{
				uni.showToast({
					icon: 'none',
					title: '请输入正确的出借额！',
				});
			}
			
		
}
function goPath() {

			uni.navigateTo({
				url: `/pages/lend/lendLog?id=${this.$route.query.ids}`
			});
		
}
function getDetils() {

			request({
				url: `transaction/projects/${ids.value}`,
			}).then(res => {
				const dat = res.data.result[0]
				details = dat
				computPlanData(dat, dat.amount)
				objName = details.name
				store.commit('setLendInfo', res.data.result[0])
				getUserInfo(details.consumerId)
			}).catch(err => {
				uni.showToast({
					icon: 'none',
					title: err.data.msg
				});
			})
		
}
function computPlanData(dat, amount) {

			let planData = []
			for (let i=1; i <= dat.period/30; i++ ){
				let arr = {planItem: i, amount: amount/(dat.period/30), interest:amount*dat.annualRate/(dat.period/30), st:'待还'}
				planData.push(arr)
			}
			planData = planData
		
}
function getUserInfo(id) {

			request({
				url: `consumer/my/borrowers/${id}`,
			}).then(res => {
				userInfo = res.data.result
			}).catch(err => {
				uni.showToast({
					icon: 'none',
					title: err.data.msg
				});
			})
		
}
onLoad(() => {

		getDetils()
	},
    methods: {
        submitHandle: function () {
			if (money.value && 0 < money.value &&  money.value <= Number(details.remainingAmount)){
				uni.navigateTo({url:`/pages/lend/confirmLend?id=${ids.value}&amount=${money.value}&objName=${objName}`})
			}else{
				uni.showToast({
					icon: 'none',
					title: '请输入正确的出借额！',
				});
			}
			
		},
		goPath(){
			uni.navigateTo({
				url: `/pages/lend/lendLog?id=${this.$route.query.ids}`
			});
		},
		getDetils(){
			request({
				url: `transaction/projects/${ids.value}`,
			}).then(res => {
				const dat = res.data.result[0]
				details = dat
				computPlanData(dat, dat.amount)
				objName = details.name
				store.commit('setLendInfo', res.data.result[0])
				getUserInfo(details.consumerId)
			}).catch(err => {
				uni.showToast({
					icon: 'none',
					title: err.data.msg
				});
			})
		},
		computPlanData(dat, amount){
			let planData = []
			for (let i=1; i <= dat.period/30; i++ ){
				let arr = {planItem: i, amount: amount/(dat.period/30), interest:amount*dat.annualRate/(dat.period/30), st:'待还'}
				planData.push(arr)
			}
			planData = planData
		},
		getUserInfo(id){
			request({
				url: `consumer/my/borrowers/${id}`,
			}).then(res => {
				userInfo = res.data.result
			}).catch(err => {
				uni.showToast({
					icon: 'none',
					title: err.data.msg
				});
			})
		},
		async changeTab(e) {
			let index = e.target.current;
			if (isClickChange.value) {
				tabIndex.value = index;
				isClickChange.value = false;
				return;
			}
			isClickChange.value = false;
			tabIndex.value = index;
		},
		getElSize(id) { //得到元素的size
			return new Promise((res, rej) => {
				uni.createSelectorQuery().select("#" + id).fields({
					size: true,
					scrollOffset: true
				}, (data) => {
					res(data);
				}).exec();
			})
		},
		async tapTab(int) { //点击tab-bar
			let tabIndex = int;
			if (tabIndex.value === tabIndex) {
				return false;
			} else {
				let tabBar = await getElSize("tab-bar"),
					tabBarScrollLeft = tabBar.scrollLeft; //点击的时候记录并设置scrollLeft
				scrollLeft.value = tabBarScrollLeft;
				isClickChange.value = true;
				tabIndex.value = tabIndex;
			}
		}
    },
	

})
</script>
<style lang="scss" scoped>
	.uni-tab-bar{
		 height: calc(100vh - 100rpx);
		 margin-bottom: 100rpx;
	}
	.swiper-tab-list{
		flex: 1;
	}
	.uni-swiper-tab{
		border-bottom: solid 1px $uni-border-color;
	}
	.uni-tab-bar-loading {
		text-align: center;
		font-size: 28rpx;
		color: #999;
	}
	.uni-scroll-view{
		height: 100vh;
	}
.lendDetails{
	background: #fff;
	.topHead{
		font-size: 28rpx;
		background: #f4f4f4;
		line-height: 70rpx;
		.lendInfo{
		margin: 32rpx;
		box-shadow: 0 0 4rpx 4rpx  $uni-border-color;
		border-radius: 10rpx;
		.num{
			font-size: 64rpx;
		}
		.des{
			margin-bottom: 30rpx;
			line-height: 40rpx;
		}
		.box{
			position: relative;
			color:#fff;
			padding:30rpx;
			border-radius: 10rpx 10rpx 0rpx 0rpx;
			background: linear-gradient(0deg, #8a8fef, #4f57eb);
			.items{
				display: flex;
				justify-content: space-between;
			}
		}
		.bot{
			border-radius: 0rpx 0rpx 10rpx 10rpx;
			padding: 10rpx 30rpx;
			color:$uni-text-color-greyb;
			background: #fff;
			display: flex;
			justify-content: space-between;
		}
	}
	}
	.infoCont{
		color:$uni-text-color-grey;
		background: #fff;
		.tit{
			margin-left: 30%;
			padding-bottom: 14rpx;
			padding-left: 4rpx;
			border-left: solid 2rpx $uni-border-color;
		}
		.info{
			display: flex;
			.it{
				flex:1;
				padding-top: 14rpx;
				padding-left: 4rpx;
				border-left: solid 2rpx $uni-border-color;
			}
		}
	}
	.cont{
		 background: #f4f4f4;
		 height: calc(100vh - 200rpx);
		.block{
			position: relative;
			background: #fff;
			margin-bottom: 30rpx;
			color: $uni-text-color-grey;
			font-size: 28rpx;
			line-height: 2;
			padding: 20rpx 0;
			.title{
				padding:0 30rpx;
				border-bottom: solid 2rpx $uni-border-color;
				line-height: 2.2;
				color:$uni-text-color-greyb;
			}
			.waterMark{
				position: absolute;
				width: 157rpx;
				height: 157rpx;
				right: 100rpx;
				bottom:40rpx;
			}
			.items{
				padding:0 30rpx;
				display: flex;
				justify-content: space-between;
			}
			.tit{
				display: flex;
			}
		}
	}
	.progressBar{
		position: relative;
		background: rgba(255,255,255,0.3);
		height:4rpx;
		width: 100%;
	}
	.progress{
		position: absolute;
		content: '';
		left: 0rpx;
		height:4rpx;
		width: 0;
		background: #fff;
		transition: 1s;
	}
	.progress::before{
		position: absolute;
		content: '';
		top:-1px;
		right: 0rpx;
		height:8rpx;
		width: 8rpx;
		border-radius: 100%;
		background: #fff;
	}
	.progressBarX{
		position: relative;
		background:$uni-border-color;
		height:12rpx;
		width: 100%;
		border-radius: 12rpx;
	}
	.progressX{
		position: absolute;
		content: '';
		left: 0rpx;
		height:12rpx;
		width: 0;
		background: linear-gradient(180deg, #ffffff, #4f57eb);
		border-radius: 12rpx;
		transition: 1s;
	}
	.ButList{
		position: fixed;
		z-index: 99;
		width: 100%;
		bottom:0;
		left:0;
		border-top:solid 2rpx $uni-border-color;
		line-height: 100rpx;
		background: #fff;
		display: flex;
		font-size: 28rpx;
		.inpbox{
			padding: 0 30rpx;
			flex:1;
			display: flex;
			.inpMonay{
				flex: 1;
				margin-top: 24rpx;
			}
		}
		.but{
			background: $uni-color-primary;
			padding:0 60rpx;
			color:#fff;
		}
		.gray{
			background: #dbdee7;
			color:#fff;
			width: 100%;
			text-align: center;
		}
	}
	.noData{text-align: center}
}
</style>
