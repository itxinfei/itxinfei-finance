<template>
    <view class="content">
		<!-- logo - top -->
		<TopHeader></TopHeader>
		<!-- banner -->
		<view class="banner">
			<view class="page-section swiper">
				<view class="page-section-spacing">
					<swiper class="swiper" :indicator-dots="indicatorDots" circular="true" :autoplay="autoplay" :previous-margin="marginwt" :next-margin="marginwt" :interval="interval" :duration="duration">
						<swiper-item>
							<view class="swiper-item uni-bg-red"><image src="../../static/img/banner1.png" mode="widthFix" class="bannerImg"></image></view>
						</swiper-item>
						<swiper-item>
							<view class="swiper-item uni-bg-green"><image src="../../static/img/banner2.png" mode="widthFix" class="bannerImg"></image></view>
						</swiper-item>
						<swiper-item>
							<view class="swiper-item uni-bg-blue"><image src="../../static/img/banner3.png" mode="widthFix" class="bannerImg"></image></view>
						</swiper-item>
					</swiper>
				</view>
			</view>
        </view>
		<!-- 公告 -->
		<view class="notice">
			<view class="title cl-org"><text class="icon">&#xe604;</text> <text class="tit">公告</text> </view>
			<view class="cont">公告内容</view>
		</view>
		<!-- 页面快捷按钮 -->
		<view class="linkList">
			<view class="items"><view class="icon butItemA">&#xe602;</view><view>交流社区</view></view>
			<view class="items"><view class="icon butItemB">&#xe605;</view><view>任务中心</view></view>
			<view class="items"><view class="icon butItemC">&#xe606;</view><view>推荐有奖</view></view>
			<view class="items"><view class="icon butItemD">&#xe607;</view><view>积分商城</view></view>
		</view>
		<!-- 借款 info -->
		<view class="loanInfo">
			<view class="topBox">
				<view>
					<view>可借额度（元）</view>
					<view class="pirce">{{utils.priceFormat(userInfo.loanAmount)}}</view>
				</view>
				<view>
					<view class="text-algin-rt">产品详情 </view>
					<view class="but"><ButtonItems value="领取额度" type="med-blue" @tap="goTab('/pages/borrow/borrow')"></ButtonItems></view>
				</view>
			</view>
			<view class="footerBox">
				<view class="firstInfo">
					<view class="cl-main">12个月</view>
					<view class="pirce">借款期限</view>
				</view>
				<view class="lastInfo">
					<view class="cl-main">个人生活消费 </view>
					<view class="icons">借款用途</view>
				</view>
			</view>
		</view>
		<!-- 标题 -->
		<view class="labTitle">心飞推荐</view>
		<!-- 推荐 -->
		<!-- 已登录 -->
		<view class="recom" v-if="loginState && userInfo.isBindCard">
			<view class="topHead">
				<view class="topInfo">
					<view class="param">
						<text>{{utils.ratePercent(recommendData.annualRate)}}</text> %
					</view>
					<view class="">
						历史参考扣费后年化率
					</view>
				</view>
				<view class="butItem">
					<ButtonItems  value="授权出租" type="med-orange" @tap="goTab('/pages/lend/main')"></ButtonItems>
				</view>
			</view>
			<view class="boot">
				<view class="item">30天后可转</view>
				<view class="item">90天起出借</view>
			</view>
		</view>
		<!-- 未登录 -->
		<view class="recom box-dis-flex" v-if="!loginState || !userInfo.isBindCard">
			<view class="labelItem labStateA">
				<view class="lab"><text class="icon">&#xe613;</text></view>
				<view class="but">注册账号</view>
			</view>
			<view class="labelItem interval">  • • • </view>
			<view class="labelItem labStateB">
				<view class="lab"><text class="icon">&#xe611;</text></view>
				<view class="but" @click="openStorage('open')">开通存管</view>
			</view>
			<view class="labelItem interval">  • • • </view>
			<view class="labelItem labStateC">
				<view class="lab" ><text class="icon">&#xe612;</text></view>
				<view class="but">授权出借</view>
			</view>
		</view>
		<!-- 运行时间 -->
		<view class="timeCont">
			<view class="year">
				<text class="cardBox">
					<text class="cards"> 1 </text>
				</text> 
				<text class="lab">年</text>
			</view>
			<view class="month">
				<text class="cardBox">
					<text class="cards"> 0 </text> <text class="cards"> 3 </text> 
				</text>	
				<text class="lab">月</text></view>
			<view class="day">
				<text class="cardBox">
					<text class="cards"> 1 </text> <text class="cards"> 5 </text> <text class="cards"> 9 </text>
				</text>
				<text class="lab">日</text></view>
		</view>
		<view class="timeLable"><text class="title">平台稳定运行时间</text></view>
		<view class="totalData">
			<view class="firstInfo">
				<view class="cl-main">121亿834万元</view>
				<view class="tit">累计交易金额</view>
			</view>
			<view class="lastInfo">
				<view class="cl-main">12亿834万元 </view>
				<view class="tit">出借人累计收益</view>
			</view>
		</view>
		<FooterMark></FooterMark>
    </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'
import * as utils from '@/utils/utils'
import TopHeader from '@/components/TopHead.vue'
import ButtonItems from '@/components/ButtonItems.vue'
import FooterMark from '@/components/FooterMark.vue'

const background = ref(['color1', 'color2', 'color3'])
const indicatorDots = ref(false)
const autoplay = ref(false)
const interval = ref(2000)
const duration = ref(500)
const marginwt = ref('0rpx')
const userInfo = ref<Record<string, unknown>>({})
const loginState = ref(false)
const recommendData = ref<Record<string, unknown>>({})

onShow(() => {
  getUserInfo()
  getRecommendData()
})

function openStorage(st: string) {
  switch (st) {
    case 'reg':
      uni.navigateTo({ url: '/pages/user/login' })
      break
    case 'open':
      uni.navigateTo({ url: '/pages/lend/openStorage' })
      break
    default:
      uni.navigateTo({ url: '/pages/user/login' })
  }
}

function goTab(tabUrl: string) {
  uni.switchTab({ url: tabUrl })
}

function getUserInfo() {
  const cached = uni.getStorageSync('userInfo')
  if (cached) {
    userInfo.value = cached as Record<string, unknown>
    loginState.value = true
    return
  }
  request({ url: 'consumer/my/consumers' })
    .then((res) => {
      userInfo.value = res.data.result as Record<string, unknown>
      loginState.value = true
      uni.setStorage({ key: 'userInfo', data: res.data.result })
    })
    .catch((err) => {
      uni.showToast({
        icon: 'none',
        title: (err.data as { msg: string }).msg
      })
    })
}

function getRecommendData() {
  request({ url: 'transaction/projects/q?up=1', params: { up: 1 }, method: 'POST' })
    .then((res) => {
      recommendData.value = (res.data.result as { content: Array<Record<string, unknown>> }).content[0]
    })
    .catch((err) => {
      uni.showToast({
        icon: 'none',
        title: (err.data as { msg: string }).msg
      })
    })
}
</script>

<style scoped lang="scss">
    .banner{
		margin-top: 20rpx;
		.swiper{
			height:340rpx;
		}
		.bannerImg{
		   width: 720rpx;
		   margin:0 15rpx;
		   border-radius: 40rpx;
		}
	}
	.notice{
		display: flex;
		margin:40rpx 30rpx;;
		padding:14rpx 20rpx;
		border-radius: 10rpx;
		box-shadow: 0 0 10rpx $uni-border-color;
		font-size: 14px;
		.title{
			color:$uni-font-org;
			border-right: solid 1px $uni-border-color;
			padding-right: 20rpx;
			height: 40rpx;
			display: flex;
			.icon{
			    position: relative;
				 top:-2px;
				color: $uni-font-org;
			}
		}
		.cont{
			padding-left: 20rpx;
		}
	}
	.linkList{
		display: flex;
		text-align: center;
		line-height: 80rpx;
		justify-content: space-between;
		padding: 0 80rpx;
		font-size: 14px;
		.butItemA,.butItemB,.butItemC,.butItemD{
			color:#fff;
			width: 80rpx;
			height: 80rpx;
			border-radius: 20rpx;
			font-size: 32rpx;
			background: $uni-color-com;
		}
		.butItemB{
			background: $uni-color-task;
		}
		.butItemC{
			background: $uni-color-rec;
		}
		.butItemD{
			background: $uni-color-int;
		}
		.items{
			display: flex;
			flex-direction: column;
			align-items: center;
		}
	}
	.loanInfo{
		padding:30rpx;
		margin:30rpx;
		border-radius: 10rpx;
		font-size: 24rpx;
		box-shadow: 0 0 10rpx $uni-border-color;
		.topBox{
			display: flex;
			justify-content: space-between;
			border-bottom: solid 1px $uni-border-color;
			padding-bottom:20rpx;
			color:$uni-text-color-grey;
			.pirce{
				color: $uni-color-primary;
				font-size: 64rpx;
				margin-top:20rpx; 
			}
			.but{
				margin-top:36rpx; 
			}
		}
		.footerBox{
			display: flex;
			text-align: center;
			padding-top:20rpx;
			font-size: 28rpx;
			color:$uni-text-color-grey;
			line-height: 1.5;
			.firstInfo{
				flex: 1;
				border-right: solid 1px $uni-border-color;
			}
			.lastInfo{
				flex: 1;
			}
		}
	}
	.recom{
		padding:30rpx;
		margin:30rpx;
		border-radius: 10rpx;
		font-size: 24rpx;
		box-shadow: 0 0 10rpx $uni-border-color;
		.labelItem{
			flex: 3;
			text-align: center;
			.lab{
				width: 76rpx;
				height: 76rpx;
				margin: 0 auto;
				line-height: 76rpx;
				text-align: center;
				border-radius: 100%;
				background: $uni-border-color;
				color:#fff;
			}
			.but{
				font-size: 28rpx;
				margin-top: 30rpx;
				padding:10rpx 10rpx;
				color:$uni-text-color-grey;
			}
		}
		.interval{
			flex: 1;
			color:$uni-color-blueb;
			padding-top:24rpx;
		}
		.labStateA{
			.lab{
				background:$uni-color-blueb;
			}
			.but{
				color:$uni-color-blueb;
			}
		}
		.labStateB{
			.lab{
				background:$uni-color-blue;
				position: relative;
			}
			.lab::before{
				content: '';
				position: absolute;
				left: 2rpx;
				top:2rpx;
				width: 64rpx;
				height: 64rpx;
				border-radius: 100%;
				border: solid 4rpx #ffffff;
			}
			.but{
				border:solid 2rpx #ccc;
				color:$uni-color-blue;
				border-radius: 100rpx;
			}
		}
		.topHead{
			display: flex;
			.topInfo{
				flex: 1;
				color:$uni-text-color-grey;
				.param{
					font-size: 64rpx;
					color:$uni-font-org;
				}
			}
			.butItem{
				margin-top: 26rpx;
			}
		}
		.boot{
			display: flex;
			font-size: 32rpx;
			margin-top: 20rpx;
			.item{
				text-align: left;
				flex:1;
				color: $uni-font-main;
			}
		}
	}
	.timeCont{
		text-align: center;
		margin: 0 0 20rpx 0;
		.year,.month,.day{
			position: relative;
			display: inline-block;
			font-size: 28rpx;
			.lab{
				position: relative;
				bottom: -18rpx;
				padding-right:10rpx;
			}
		}
		.cards{
			font-size: 38rpx;
			display: inline-block;
			color:$uni-font-main;
			text-align: center;
			margin: 8rpx;
			width: 40rpx;
			line-height: 60rpx;
			border:solid 1px $uni-border-color;
			position: relative;
		}
		.cards::before{
			    content: ' ';
				position: absolute;
				width: 40rpx;
				height: 2rpx;
				left: 0rpx;
				top: calc(50%);
				border-top:solid 2rpx $uni-border-color;
			}
		.cardBox{
			position: relative;
		}
		.cardBox::before{
			content: ' ';
			position: absolute;
			display: inline-block;
			width: calc(100% - 18rpx);
			height: 18rpx;
			top: calc(50% - 10rpx);
			left:4rpx;
			z-index: 1;
			border-left:solid 6rpx $uni-text-color-placeholder;
			border-right:solid 6rpx $uni-text-color-placeholder;
		}
	}
	.timeLable{
		color: $uni-text-color-grey;
		text-align: center;
		position: relative;
		border-top:solid 1px $uni-border-color;
		margin: 30rpx 60rpx;
		.title{
			font-size: 28rpx;
			position: relative;
			top: -30rpx;
			display: inline-block;
			padding: 0 20rpx;
			background: #fff;
		}
	}
	.totalData{
		display: flex;
		text-align: center;
		font-size: 28rpx;
		color:$uni-text-color-grey;
		line-height: 1.8;
		.firstInfo{
			flex: 1;
			border-right: solid 1px $uni-border-color;
		}
		.lastInfo{
			flex: 1;
		}
		.tit{
			font-size: 24rpx;
		}
	}
</style>
