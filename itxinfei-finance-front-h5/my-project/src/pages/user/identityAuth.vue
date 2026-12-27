<template>
	<scroll-view scroll-y class="uni-padding-wrap uni-common-mt">
		<topBar title='身份认证' />
		<view class="uni-flex uni-column imgBox">
			<view class="imgIcon">
				<view class="flex-item flex-item-V" style="line-height: 200rpx; width:100%; height:200rpx;">
                    <image :style="frontImgSizeStyle" :mode="imgModel" :src="frontImgPath" @click="chooseImgAndRecognition('front')"></image>
                </view>
                <view class="flex-item flex-item-V desc">点击验证身份证 <text class="lab"> 照片面</text></view>
			</view>
			<view class="imgIcon">
				<view class="flex-item flex-item-V" style="line-height: 200rpx; width:100%; height:200rpx;">
					<image :style="backImgSizeStyle" :mode="imgModel" :src="backImgPath" @click="chooseImgAndRecognition('back')"></image>
				</view>
				<view class="flex-item flex-item-V desc">点击验证身份证 <text class="lab"> 国徽面</text></view>
			</view>
        </view>
		<view class="text">请核对自动识别结果，如有误请点击 <text style="color:#666;">更正或重新上传</text> </view>
		<view class="content">
			<view class="input-row topRow">
			    <view class="title" style="width: 730rpx;"><text>姓名：</text><text>{{consumerDetails.fullname}}</text></view>
			    <m-input style="display: none;" type="text" clearable v-model="consumerDetails.fullname"></m-input>
			</view>
			<view class="input-row ">
			    <view class="title" style="width: 730rpx;"><text>身份证号：</text><text>{{utils.numReplaceStar(consumerDetails.idNumber,4,14)}}</text></view>
			    <m-input style="display: none;" type="text" clearable v-model="consumerDetails.idNumber"></m-input>
			</view>

		</view>
		<view class="btn-row">
		    <button type="primary" class="primary buttonItem" @tap="saveDetails">确认提交</button>
		</view>
		<view class="footBox">
			<view class="topTie"><text class="tit">拍照注意事项</text></view>
			<view class="listes">
				<view class="items">
					<image src="../../static/img/identityBotAIcon.png" class="iconPng"></image>
					<view>标准</view>
				</view>
				<view class="items">
					<image src="../../static/img/identityBotBIcon.png" class="iconPng"></image>
					<view>相似背景</view>
				</view>
				<view class="items">
					<image src="../../static/img/identityBotCIcon.png" class="iconPng"></image>
					<view>反光强烈</view>
				</view>
			</view>
		</view>
	</scroll-view>
</template>

<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'
import { onReady } from '@dcloudio/uni-app'
import { requestFn as request } from '@/utils/request'
import * as utils from '@/utils/utils'

const frontImgSizeStyle = ref("width:56rpx;height:47rpx;")
const backImgSizeStyle = ref("width:56rpx;height:47rpx;")
const imgModel = ref("aspectFit")
const frontImgPath = ref("../../static/img/identityIcon.png")
const backImgPath = ref("../../static/img/identityIcon.png")
const consumerDetails = reactive({
					uploadToken:"",
					fileName: "",
					resourceKey: "",
					origin: "qiniu",
					idCardPhoto: "",
					idCardEmblem: "",
					flag: "",
					uploadDate: "",
					protect: "",
					fullname: "",
					idNumber: "",
                    fullname: ""
				})
function applyUploadCertificate() {

				request({
					url: `consumer/my/applyUploadCertificate`,
				}).then(res => {
					consumerDetails.uploadToken = res.data.result;
				}).catch(err => {
					uni.showToast({
			            icon: 'none',
			            title: '系统错误，暂时不能进行身份认证，请稍后再试！'
			        });
				})
			
}
function chooseImgAndRecognition(flag) {

				consumerDetails.flag=flag;
				uni.chooseImage({
					count:1,
					success: (res) => {
						const tempFilePaths = res.tempFilePaths;
						if(flag=="front"){
							frontImgSizeStyle.value="width:100%;height:100%;";
							frontImgPath.value=tempFilePaths[0];
						}
						if(flag=="back"){
							backImgSizeStyle.value="width:100%;height:100%;";
							backImgPath.value=tempFilePaths[0];
						}
						let uploadTask = uni.uploadFile({
							// TODO 后端未提供该端点（全仓检索无 imageRecognition）：证件识别功能当前不可用，待接口就位后恢复
							url: baseUrl + `zuul/consumer/my/imageRecognition`,
							filePath: tempFilePaths[0],
							name: 'file',
							formData: {
								'flag': flag,
							},
							header: {
								'Authorization': `Bearer ${token}`
							},
							success: (uploadFileRes) => {
								let resData=JSON.parse(uploadFileRes.data);
								uni.showToast({
									icon: 'none',
									title: resData.msg
								});
								if(resData.code==0){
									uploadImg(tempFilePaths[0]);
									if(flag=="front"){
										consumerDetails.fullname=resData.result.idName;
										consumerDetails.idNumber=resData.result.idCard;
									}
								}
								else{
									if(flag=="front"){
										frontImgPath.value="../../static/img/identityIcon.png";
										frontImgSizeStyle.value="width:56rpx;height:47rpx;";
										consumerDetails.fullname="";
										consumerDetails.idNumber="";
									}
									if(flag=="back"){
										frontImgPath.value="../../static/img/identityIcon.png";
										frontImgSizeStyle.value="width:56rpx;height:47rpx;";
									}
								}
							},
							fail:(res)=>{
								if(flag=="front"){
									frontImgPath.value="../../static/img/identityIcon.png";
									frontImgSizeStyle.value="width:56rpx;height:47rpx;";
								}
								if(flag=="back"){
									frontImgPath.value="../../static/img/identityIcon.png";
									frontImgSizeStyle.value="width:56rpx;height:47rpx;";
								}
								uni.showToast({
									icon: 'none',
									title: '系统错误'
								});
							}
						});
						uploadTask.onProgressUpdate((res) => {
							uni.showLoading({
								title: '识别中...'+res.progress+'%',
								mask: true
							});
						});
					}
				});
			
}
function uploadImg(path) {

				let uploadTask = uni.uploadFile({
					url: fileServiceUrl, // POST /l/files（fileServiceUrl 即完整端点）
					filePath: path,
					name: 'file',
					formData: {
						'flag': consumerDetails.flag,
						'origin':consumerDetails.origin,
						'uploadToken':consumerDetails.uploadToken,
						'resourceKey':consumerDetails.resourceKey
					},
					success: (res) => {
						let resData=JSON.parse(res.data);
						uni.showToast({
							icon: 'none',
							title: resData.msg
						});
						if(resData.code==0){
							consumerDetails.uploadDate=resData.result.uploadDate;
							if(consumerDetails.flag=="front"){
								consumerDetails.idCardPhoto=resData.result.resourceKey;
							}
							if(consumerDetails.flag=="back"){
								consumerDetails.idCardEmblem=resData.result.resourceKey;
							}
						}
						else{
							if(consumerDetails.flag=="front"){
								frontImgPath.value="../../static/img/identityIcon.png";
							frontImgSizeStyle.value="width:56rpx;height:47rpx;";
							}
							if(consumerDetails.flag=="back"){
								frontImgPath.value="../../static/img/identityIcon.png";
							frontImgSizeStyle.value="width:56rpx;height:47rpx;";
							}
						}
					},
					fail: (res) => {
						uni.showToast({
							icon: 'none',
							title: '系统错误'
						});
						if(consumerDetails.flag=="front"){
							frontImgPath.value="../../static/img/identityIcon.png";
							frontImgSizeStyle.value="width:56rpx;height:47rpx;";
						}
						if(consumerDetails.flag=="back"){
							backImgPath.value="../../static/img/identityIcon.png";
							backImgSizeStyle.value="width:56rpx;height:47rpx;";
						}
					}
				});
				
				uploadTask.onProgressUpdate((res) => {
					uni.showLoading({
						title: '上传中...'+res.progress+'%',
						mask: true
					});
				});
			
}
function saveDetails() {

				if(consumerDetails.idCardPhoto=="" || consumerDetails.idCardEmblem==""){
					uni.showToast({
						icon: 'none',
						title: '请先上传两张身份证照片！'
					});
					return;
				}
				request({
					url: `consumer/my/saveConsumerDetails`,
					params: consumerDetails,
					method:'post',
					loading: true
				}).then(res => {
					uni.showToast({
					    icon: 'none',
					    title: res.data.result
					});
					setTimeout(()=>{
						uni.setStorage({key: 'openSt', data: 'borrow'});
                        uni.switchTab({url: '/pages/borrow/borrow'});
					},2000);
					
				}).catch(err => {
					uni.showToast({
				        icon: 'none',
				        title: err.data.msg
				    });
				})
			
}
onReady(() => {

			applyUploadCertificate();
		})

</script>

<style lang="scss" scoped>
	
	.imgBox{
		display: flex;
		margin: 0 14rpx;
		.imgIcon{
			flex: 1;
			text-align: center;
			margin: 40rpx 16rpx;
			padding:60rpx 0 40rpx 0;
			border-radius: 10rpx;
			box-shadow: 0 0 20rpx 8rpx #F4F4F4;
			.desc{
				text-align: center;
				font-size: 24rpx;
				color: #999;
				.lab{
					margin-left: 4rpx;
					color: #6971f9;
				}
			}
		}
	}
	.text{
		color: #999;
		font-size: 28rpx;
		padding: 0 30rpx;
	}
	.content{
		box-shadow: 0 0 20rpx 8rpx #F4F4F4;
		border-radius: 10rpx;
		margin: 40rpx 30rpx;
		padding: 10px 30rpx;
		font-size: 30rpx;
		color:#999;
		.topRow{
			border-bottom: solid 1px #f4f4f4;
		}
		.title{
			padding: 12rpx 0;
			display: flex;
			justify-content: space-between;
		}
	}
	.buttonItem{
		background: linear-gradient(130deg, #8a8fef, #4f57eb);
		border-radius: 100rpx;
		height: 80rpx;
		margin: 0 40rpx;
		line-height: 80rpx;
		font-size: 32rpx;
	}
	.footBox{
		position: fixed;
		width: 100%;
		bottom: 60rpx;
		padding: 30rpx 0;
		.topTie{
			position: relative;
			margin: 30rpx 30rpx 100rpx 30rpx;
			border-bottom: solid 1px #f4f4f4;
			text-align: center;
			.tit{
				bottom:-26rpx;
				font-size: 32rpx;
				background: #fff;
				padding: 0 20rpx;
				position: relative;
				color: #999;
			}
		}
		.listes{
			display: flex;
			.items{
				flex: 1;
				text-align: center;
				font-size: 28rpx;
				color:#999;
				.iconPng{
					width: 57rpx;
					height: 51rpx;
				}
			}
		}
	}
</style>
