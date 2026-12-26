<template>
	<view class="content success">
		<image class="icon" v-if="isOk" src="../../static/img/ok.png" ></image>
		<image class="icon" v-if="!isOk" src="../../static/img/error.png" ></image>
		<view class="title cl-blue">{{title}}</view>
		<view class="but"><ButtonItems type="big-blue" :value="but" size="14" @click="successHandle"></ButtonItems></view>
	</view>
</template>

<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'

const title = ref('操作成功')
const but = ref('完成')
const st = ref('')
const code = ref('')
const isOk = ref(true)
function successHandle() {

				if (Number(code.value) === 0){
					if(st.value == 2){
						title.value = '充值成功'
						uni.switchTab({url:'/pages/user/user'})
					}else if(st.value == 3) {
						title.value = '提现成功'
						uni.switchTab({url:'/pages/user/user'})
					}else if(st.value == 1){
						title.value = '开户成功'
						if (uni.getStorageInfoSync('openSt') == 'lend'){
							uni.switchTab({url:'/pages/lend/main'})
						}else if(uni.getStorageInfoSync('openSt') == 'borrow'){
							uni.switchTab({url:'/pages/borrow/borrow'})
						}else{
							uni.switchTab({url:'/pages/user/user'})
						}
					}else{
						uni.switchTab({url:'/'})
					}
					uni.setStorage({key: 'openSt', data: ''})
				}else{
					if(st.value == 1){
						uni.navigateTo({url: '/pages/lend/openStorage'})
					}else{
						uni.switchTab({url:'/pages/user/user'})
					}
				}
			
}
onLoad((options) => {
			st.value = options.st ?? ''
			code.value = options.code ?? ''

			if (Number(code.value) === 0){
				if(st.value == 2){
					title.value = '充值成功'
				}else if(st.value == 3) {
					title.value = '提现成功'
				}else if(st.value == 1) {
					title.value = '开户成功'
				}
			}else{
				title.value = '操作失败'
				but.value = '返回重试'
			    isOk.value = false
			}
		})

</script>

<style scoped lang="scss">
	.success{
		padding: 200rpx;
		text-align:  center;
		.icon{
			width: 139rpx;
			height: 139rpx;
			margin: 0 auto;
			line-height: 100rpx;
		}
		.title{
			text-align: center;
			margin: 40rpx 0;
		}
		.but{
			margin:20rpx auto;
			width: 86%;
		}
	}
</style>
