<template>
	<view class="topHead">
		<view class="log"> 
			<!-- #ifdef MP-WEIXIN -->
			<image src="../static/img/logo.png" mode="aspectFit" class="imgLogo"></image> 
			<!-- #endif -->
			<!-- #ifndef MP-WEIXIN -->
			<image src="../../static/img/logo.png" mode="aspectFit" class="imgLogo"></image> 
			<!-- #endif -->
		</view>
		<view class=""> <text class="icon">&#xe603;</text> </view>
	</view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'


</script>
<style lang="scss">
.topHead{
	background: $uni-color-primary;
	height: 100rpx;
	line-height: 100rpx;
	padding:0 30rpx;
	display: flex;
	.log{
		flex: 1;
		padding-top: 10rpx;
	}
	.imgLogo{
		width: 226rpx; 
		height: 48rpx;
	}
	.icon{
		color:#fff;
		font-size: 36rpx;
	}
}
</style>
