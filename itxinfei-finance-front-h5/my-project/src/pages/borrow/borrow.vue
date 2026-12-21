<template>
	<view class="content borrow">
		<topBar title='借钱' />
		<view><image src="../../static/img/borrowBanner.png" mode="aspectFill" class="banner"></image></view>
		<view class="cardsBlock">
			<view class="title"> 申请借款金额(元) </view>
			<view class="price"><input name="money" type="number" v-model="amount" :value="amount" @blur="blurHandle"  @input="setAmount" placeholder="" /> </view>
			<view class="lineNum"><view>{{utils.priceFormat(2000)}}</view><view>{{utils.priceFormat(userInfo.loanAmount)}}</view></view>
			<view class="progBox" id="progBox" @touchstart="touchStateHandle" @touchmove="touchmoveHandle" @touchend="touchendHandle">
				<view class="progressBar">
					<view :class="touch?'progress pos' : 'progress'"  :style="position"></view>
				</view>
			</view>
		</view>
		<view class="itemsBlock clmargin"><ListItem class="selectItems" :des="period + ' 个月'" title="借款期限" @click="showSinglePicker"/></button></view>
		<view class="itemsBlock clmargin"><ListItem class="selectItems" des="个人生活消费" title="借款用途" /></view>
		<view class=""><view class="labTitle" @tap="redioHandle"><label class="radio cl-main"><radio value="r2" class="redioCk" />我已阅读产品详情页面，知悉并接受产品申请条件及费用说
明，并同意《借款相关协议》</label></view></view>
		<view class="but"><ButtonItems :value="start == 1 ? '立即申请' : '审核中'" :type="subState && start == 1 ? 'big-blue' : 'big-gray'" @click="subState && start == 1 ? submitHandle(): ''" /></view>
		<selectItems :themeColor="themeColor" ref="mpvuePicker" :mode="mode" :deepLength="deepLength" :pickerValueDefault="pickerValueDefault"
		 @onConfirm="onConfirm"  :pickerValueArray="pickerValueArray"></selectItems>
	</view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { onShow, onReady } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'

const userInfo = ref<Record<string, unknown>>({})
const statePosition = ref('')
const start = ref(1)
const endPosition = ref('')
const currentPosition = ref('')
const position = ref('width:0px')
const touch = ref(false)
const amount = ref('2000')
const subState = ref(false)
const period = ref('12')
const description = ref('个人生活消费')
const themeColor = ref('#007AFF')
const mode = ref('')
const deepLength = ref(1)
const pickerValueDefault = ref([0])
const pickerValueArray = ref<Array<{ label: string; value: number }>>([])
const pickerSingleArray = ref<Array<{ label: string; value: number }>>([{
						label: '3',
						value: 1
					},
					{
						label: '6',
						value: 2
					},
					{
						label: '12',
						value: 3
					},
					{
						label: '24',
						value: 4
					}
				])
function goPath(url) {

				uni.navigateTo({ url });
			
}
function getQualifications() {

				request({
					url: `transaction/my/qualifications`,
					method: 'GET',
				}).then(res => {
					start.value = res.data.result
				}).catch(err => {
					uni.showToast({
						icon: 'none',
						title: err.data.msg
					});
				})
			
}
function submitHandle() {

				const data = {amount:amount.value, period:period.value*30, description:description.value}
				if (userInfo.isBindCard) {
                    //if (userInfo.isIdCardAuth) {
                        request({
                            url: `transaction/my/projects`,
                            method: 'POST',
                            params: data
                        }).then(res => {
                            goPath('/pages/borrow/audit?title="申请成功"')
                        }).catch(err => {
                            uni.showToast({
                                icon: 'none',
                                title: err.data.msg
                            });
                        })
                    //} else {
                    //    goPath('/pages/user/identityAuth')
                    //}
				} else {
                    goPath('/pages/lend/openStorage')
					uni.setStorage({key: 'openSt', data: 'borrow'})
				}
			
}
function showSinglePicker() {

				pickerValueArray = pickerSingleArray
				mode.value = 'selector'
				deepLength.value = 1
				pickerValueDefault = [0]
				this.$refs.mpvuePicker.show()
			
}
onShow(() => {
  getUserInfo()
  // getQualifications()
  if (userInfo.value.isIdCardAuth === 0) {
    goPath('/pages/user/identityAuth')
  }
})

onReady(() => {
  getElSize().then((res) => {
    endPosition.value = res.width + statePosition.value
  })
})

function goPath(url: string) {
  uni.navigateTo({ url })
}

function getQualifications() {
  request({ url: `transaction/my/qualifications`, method: 'GET' })
    .then((res) => {
      start.value = res.data.result as number
    })
    .catch((err) => {
      uni.showToast({ icon: 'none', title: (err.data as { msg: string }).msg })
    })
}

function submitHandle() {
  const data = { amount: amount.value, period: Number(period.value) * 30, description: description.value }
  if (userInfo.value.isBindCard) {
    request({ url: `transaction/my/projects`, method: 'POST', params: data })
      .then(() => {
        goPath('/pages/borrow/audit?title="申请成功"')
      })
      .catch((err) => {
        uni.showToast({ icon: 'none', title: (err.data as { msg: string }).msg })
      })
  } else {
    goPath('/pages/lend/openStorage')
    uni.setStorage({ key: 'openSt', data: 'borrow' })
  }
}

function showSinglePicker() {
  pickerValueArray.value = pickerSingleArray
  mode.value = 'selector'
  deepLength.value = 1
  pickerValueDefault.value = [0]
}

function onConfirm(e: { label: string }) {
  period.value = e.label
}

function blurHandle() {
  if (Number(amount.value) < 2000) {
    amount.value = '2000'
  }
}

function setAmount(event: Event) {
  const target = event.target as { value: string }
  const st = target.value
  amount.value = st
  if (Number(st) > Number(userInfo.value.loanAmount)) {
    uni.showToast({ icon: 'none', title: '申请金额超出上限，请重新输入' })
    amount.value = String(userInfo.value.loanAmount)
  }
  amountToPosition({ st })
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

function touchStateHandle(event: Event) {
  const target = event.currentTarget as { offsetLeft: number }
  statePosition.value = String(target.offsetLeft)
  touch.value = true
  getElSize().then((res) => {
    endPosition.value = String(Number(res.width) + Number(statePosition.value))
    setMovePosition((event as TouchEvent).changedTouches[0].pageX)
  })
}

function touchmoveHandle(event: TouchEvent) {
  setMovePosition(event.changedTouches[0].pageX)
}

function touchendHandle() {
  touch.value = false
}

function setMovePosition(st: number, obj?: boolean) {
  let wd = 0
  const ps = st
  if (ps <= Number(statePosition.value)) {
    wd = 0
  } else if (ps >= Number(endPosition.value)) {
    wd = Number(endPosition.value) - Number(statePosition.value)
  } else {
    wd = st - Number(statePosition.value)
  }
  currentPosition.value = wd
  position.value = `width: ${wd}px`
  if (!obj) {
    amountToPosition({ wd })
  }
}

function amountToPosition(params: { wd?: number; st?: number }) {
  if (params.wd) {
    const perc = params.wd / (Number(endPosition.value) - Number(statePosition.value))
    const num = ((Number(userInfo.value.loanAmount) - 2000) * perc + 2000) / 100
    amount.value = String(Number(num.toFixed(0)) * 100)
  } else if (params.st) {
    const perc = params.st / (Number(userInfo.value.loanAmount) - 2000)
    const num = (Number(endPosition.value) - Number(statePosition.value)) * perc
    setMovePosition(num, true)
  }
}

function getElSize(): Promise<{ width: number; scrollLeft: number }> {
  return new Promise((resolve) => {
    uni.createSelectorQuery().select('#progBox').fields({ size: true, scrollOffset: true }, (data) => {
      resolve(data as { width: number; scrollLeft: number })
    }).exec()
  })
}

function redioHandle() {
  subState.value = true
}
</script>

<style lang="scss" scoped>
	.borrow{
		.banner{
			width: 723rpx;
			height: 164rpx;
			margin-top:20rpx;
			margin-left: 50%;
			transform: translateX(-50%);
		}
		.title{
			text-align: center;
			font-size: 28rpx;
			line-height: 2;
			margin-bottom: 40rpx;
		}
		.price{
			text-align: center;
			font-size: 64rpx;
			margin-bottom:40rpx;
			color:$uni-color-primary;
		}
		.lineNum{
			color: $uni-text-color-grey;
			display: flex;
			justify-content: space-between;
		}
		.but{
			padding: 80rpx;
		}
		.labTitle{
			margin-top: 30rpx;
			font-size: 24rpx;
			margin: 5px 20px 0px 20px;
			color:$uni-text-color-grey;
		}
		.redioCk{
			position: relative;
			top:-4rpx;
			transform:scale(0.6); 
		}
		.clmargin{
			padding: 0 30rpx;
		}
	}
	.progBox{
		padding:10rpx 0rpx;
	}
	.progressBar{
		position: relative;
		background: rgba(79,87,235,0.5);
		height:4rpx;
		width: 100%;
	}
	.progress{
		position: absolute;
		content: '';
		left: 0rpx;
		height:4rpx;
		width: 0;
		background: #4f57eb;
		// transition: 1ms;
	}
	.progress::before{
		position: absolute;
		content: '';
		top:-1px;
		right: 0rpx;
		height:8rpx;
		width: 8rpx;
		border-radius: 100%;
		background: #4f57eb;
	}
	.pos::before{
		position: absolute;
		content: '';
		top:-30rpx;
		right: -30rpx;
		height:60rpx;
		width: 60rpx;
		border-radius: 100%;
		background: #4f57eb;
	}
</style>
