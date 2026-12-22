<template>
    <view class="content">
		<view class="banner">
			<image src="../../static/img/logoBanner.png" mode="aspectFill" class="bannerImg"></image>		
		</view>
        <view class="input-group">
            <view class="input-row ">
                <text class="icon">&#xe621;</text>
                <m-input class="m-input" type="text" focus @input='setmobile' id="mobile" placeholder="请输入手机号"></m-input>
            </view>
            <view class="input-row">
                <text class="icon">&#xe620;</text>
                <m-input type="text" @input="setPassword" id="password" v-model="password" placeholder="请输入验证码"> </m-input>
                <view class="getCode" v-show="start" @tap="getCode">点击发送</view>
                <view class="getCode" v-show="!start" >&nbsp;&nbsp;{{timeNum}}秒</view>
                <!--<ButtonItems id="codeKey" class="getCode" @tap="getCode" value="点击发送" size="14"></ButtonItems>-->
            </view>
        </view>
        <view class="btn-row">
            <ButtonItems type="big-blue" value="登录" @tap="login" size="16"></ButtonItems>
        </view>
		<view class="botLogBox">
			<image src="../../static/img/log2.png" class="botLog"></image>
		</view>

    </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { requestFn as request } from '@/utils/request'

const providerList = reactive([])
const hasProvider = ref(false)
const start = ref(true)
const timeNum = ref(60)
const mobile = ref('')
const password = ref('')
const codeKey = ref('')
const positionTop = ref(0)
const loginData = reactive({
					grant_type: 'password',
					client_id: 'itxinfei-finance-web-h5',
					// 后端 RegisteredClients 已改为 itxinfei-finance-web-h5；secret 禁止写死，
					// 本机联调用构建注入 VITE_UAA_CLIENT_SECRET，生产由 Apollo/网关注入
					client_secret: import.meta.env.VITE_UAA_CLIENT_SECRET || '',
					domain: 'c',
					authenticationType: 'password'
				})
function setmobile(event) {

				mobile.value = event
			
}
function setPassword(event) {

				password.value = event
			
}
function login() {

                if (mobile.value.length != 11) {
                    uni.showToast({
                        icon: 'none',
                        title: '请输入正确的手机号！'
                    });
                    return;
                }
                if (password.value.length < 6) {
                    uni.showToast({
                        icon: 'none',
                        title: '最短为 6 个字符'
                    });
                    return;
                }
                const data = {
                    username:mobile.value,
                    password: password.value,
					mobile:mobile.value,
                    key: codeKey.value,
					...loginData
                };
                if (!codeKey.value) {
                    codeKey.value = 'codeKey'
                }
				request({
					url: `account/mobiles/${mobile.value}/key/${codeKey.value}/code/${password.value}`
				}).then(res => {
					if(res.data.result == 1){
						log(data)
					} else {
						reg(data)
					}
				}).catch(err => {
					uni.showToast({
						icon: 'none',
						title: err.data.msg,
					});
				})
            
}
function reg(data) {

                const _this = this;
				request({
						url: 'consumer/consumers',
						params: {...data, role: ''},
						method: 'POST'
					}).then(res => {
					    setTimeout(function () {
                            _this.log(data)
                        }, 1000)
					}).catch(err => {
						uni.showToast({
							icon: 'none',
							title: err.data.msg,
						});
					})
			
}
function log(data) {

				request({
					url: 'uaa/oauth2/token',
					params: data,
					method: 'POST'
				}).then(res => {
					uni.setStorage({key:'loginData', data: data})
					uni.setStorage({key:'access_token', data: res.data.access_token})
					uni.switchTab({url: '/pages/main/main'});
				}).catch(err => {
					uni.showToast({
						icon: 'none',
						title: err.data.msg
					});
				})
			
}
function setTime() {

                let _this = this
                let tm = setInterval(function(){
                    if (_this.timeNum == 1){
                        _this.start = true
                        clearInterval(tm)
                        _this.timeNum = 60
                    }else{
                        _this.timeNum--
                    }

                }, 1000)
            
}
function getCode() {

				if(mobile.value.length == 11){
                    start.value = false
                    setTime()
                    request({
                        url: `account/sms/${mobile.value}`,
                        method: 'GET',
                    }).then(res => {
                        if (res.data.code == 0) {
                            if (res.data.result) {
                                codeKey.value = res.data.result.key
                            }
                            uni.showToast({
                                icon: 'none',
                                title: '验证码获取成功'
                            });
                        } else {
                            uni.showToast({
                                icon: 'none',
                                title: '验证码获取失败，请稍后重试'
                            });
                        }
                    }).catch(err => {
                        uni.showToast({
                            icon: 'none',
                            title: err.data.msg
                        });
                    })
				}else{
					uni.showToast({
                        icon: 'none',
                        title: '请输入正确的手机号！'
                    });
                    return;
				}
			
}
</script>

<style lang="scss">
	.bannerImg{
		width: 100%;
	}
	.botLog{
		width: 286rpx;
		height: 60rpx;
		margin: 0 auto;
	}
	.input-group{
		margin: 30rpx;
		border:none;
	}
	.input-group::before,.input-group::after{
		background-color:#fff;
	}
	.input-row{
		background: #f4f4f4;
		border-radius: 10rpx;
		margin: 20rpx;
		padding: 20rpx;
		.icon{
			font-size: 40rpx;
			color:#4f57eb;
		}
	}
	.getCode{
		font-size: 28rpx;
		color:#4f57eb;padding-left: 50rpx;
		border-left: solid 2rpx $uni-border-color;
		height: 40rpx;
		line-height: 40rpx;
		min-width: 145rpx;
		margin-top: 10rpx; 
	}
    .getCode-gray {
        background: #dbdee7;
        font-size: 28rpx;
        color:#4f57eb;padding-left: 50rpx;
        border-left: solid 2rpx $uni-border-color;
        height: 40rpx;
        line-height: 40rpx;
        min-width: 145rpx;
        margin-top: 10rpx;
    }
	.botLogBox{
		text-align: center;
		margin-top: 80rpx;
	}
	.btn-row{
		padding: 0 80rpx;
	}
    
</style>
