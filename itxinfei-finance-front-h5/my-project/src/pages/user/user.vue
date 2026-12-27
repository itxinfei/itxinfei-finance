<template>
    <view class="content userCont">
		<!-- 头部信息 -->
        <view class="head">
			<view class="">
				<image src="../../static/img/icon.png" mode="widthFix" class="topImg"></image>
			</view>
			<view class="info">
				<view class="name">下午好 {{userInfo.fullname}}</view>
				<view class="label">心飞金融账户</view>
			</view>
			<!-- <view class="more" @tap="outLogoin"> > </view> -->
		</view>
		<!-- 关联操作列表 -->
		<view class="cardsAction itemsBlock">
			<view>
				<view class="userLog"><image src="../../static/img/userLogA.png" mode="widthFix" class="log userLogA"></image></view>
				<view>银行卡</view>
			</view>
			<view>
				<view class="userLog"><image src="../../static/img/userLogB.png" mode="widthFix" class="log userLogB"></image></view>
				<view>账单</view>
			</view>
			<view>
				<view class="userLog"><image src="../../static/img/userLogC.png" mode="widthFix" class="log userLogC"></image></view>
				<view>卡券</view>
			</view>
			<view @tap="goPath('/pages/user/account')">
				<view class="userLog"><image src="../../static/img/userLogD.png" mode="widthFix" class="log userLogD"></image></view>
				<view>账户余额</view>
			</view>
		</view>
		<view class="itemsBlock clmargin">
			<view class="title">贷款总览</view>
			<ListItem line titleLab :title="lendInfo.repaidAmount" note="30天内待还 (元)" :des="allLend" />
			<ListItem line  title="借款记录" @click="goPath('/pages/borrow/log')" />
		</view>
		<view class="itemsBlock clmargin">
			<view class="title">理财总览</view>
			<ListItem line titleLab :title="borrowInfo.income" note="昨日收益 (元)" :des="totalMoney" />
			<!--<ListItem line title="债权" @click="goPath('/pages/user/claims')" />
			<ListItem line title="收款进度" @click="goPath('/pages/user/progress')" />-->
			<ListItem  title="出借记录" @click="goPath('/pages/user/myLendLog')" />
			<!-- <ListItem  title="出借记录" @click="goPath('/pages/user/lendLog')" /> -->
		</view>
		<view class="itemsBlock clmargin">
			<ListItem line title="风险测评" des="保守型" />
			<ListItem title="退出登录" @click="outLogoin" />
		</view>
		<FooterMark />
    </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'

const userInfo = ref<Record<string, unknown>>({})
const lendInfo = ref<Record<string, unknown>>({})
const borrowInfo = ref<Record<string, unknown>>({})
const allLend = ref('')
const totalMoney = ref('')

onLoad(() => {
  // getlendInfo()
  // getborrowInfo()
})

onShow(() => {
  getUserInfo()
  getlendInfo()
  getborrowInfo()
})

function goPath(url: string) {
  uni.navigateTo({ url })
}

function getUserInfo() {
  request({ url: `consumer/my/consumers` })
    .then((res) => {
      userInfo.value = res.data.result as Record<string, unknown>
      uni.setStorage({ key: 'userInfo', data: res.data.result })
    })
    .catch((err) => {
      uni.showToast({ icon: 'none', title: (err.data as { msg: string }).msg })
    })
}

function outLogoin() {
  // FE-H5-01：登出必须清除令牌与本地凭据（定向清除，避免连带清掉页面缓存）
  uni.removeStorageSync('access_token')
  uni.removeStorageSync('loginData')
  uni.removeStorageSync('userInfo')
  goPath('/pages/user/login')
}

function getlendInfo() {
  request({ url: 'transaction/my/projects/loanOverview' })
    .then((res) => {
      lendInfo.value = res.data.result as Record<string, unknown>
      allLend.value = `总待还 ${(res.data.result as { totalRepaidAmount: string }).totalRepaidAmount} 元`
    })
    .catch((err) => {
      uni.showToast({ icon: 'none', title: (err.data as { msg: string }).msg })
    })
}

function getborrowInfo() {
  request({ url: 'transaction/my/tenders/investOverview' })
    .then((res) => {
      borrowInfo.value = res.data.result as Record<string, unknown>
      totalMoney.value = `总资产 ${(res.data.result as { totalMoney: string }).totalMoney} 元`
    })
    .catch((err) => {
      uni.showToast({ icon: 'none', title: (err.data as { msg: string }).msg })
    })
}
</script>

<style scoped lang="scss">
.userCont{
	.head{
		background: url('~@/static/img/userBan.png') top center no-repeat;
		background-size: contain;
		padding: 60rpx 30rpx 30rpx 30rpx;
		width: calc(100% - 60rpx);
		height: 300rpx;
		display:flex;
		color:#fff;
		justify-content: space-between;
		.info{
			flex: 1;
			text-align: left;
			margin-left: 30rpx;
			.name{
				line-height: 1.8;
			}
			.label{
				display: inline-block;
				padding: 4rpx 20rpx;
				font-size: 28rpx;
				background: #fff;
				border-radius: 100rpx;
				text-align: center;
				color:$uni-color-primary;
		    }
		}
		.more{
			margin-top: 40rpx;
		}
		.topImg{
			width: 128rpx;
			height: 128rpx;
			border-radius: 100%;
		}
	}
	.cardsAction{
		position: absolute;
		width: calc(100% - 120rpx);
		top:180rpx;
		background: #fff;
		display: flex;
		justify-content: space-around;
		text-align: center;
		line-height: 1.5;
		.icon{
			color:$uni-color-primary;
		}
	}
	.clmargin{
		padding: 0 30rpx;
	}
	.title{
		font-size: 28rpx;
		padding-top:30rpx;
	}
	.userLog{
		display: flex;
		justify-content: center;
		align-items: center;
		height: 80rpx;
		text-align: center;
	}
	.userLogA{
		width: 55rpx;
		height: 42rpx;
	}
	.userLogB{
		width: 45rpx;
		height: 46rpx;
	}
	.userLogC{
		width: 55rpx;
		height: 63rpx;
	}
	.userLogD{
		width: 52rpx;
		height: 40rpx;
	}
}
</style>
