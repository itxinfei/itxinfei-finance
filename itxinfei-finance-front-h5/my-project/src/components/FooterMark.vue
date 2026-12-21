<template>
	<view class="footerMark">
		<!-- #ifdef MP-WEIXIN -->
		<image src="../static/img/footerMark.png" mode="aspectFill" class="mark"></image>
		<!-- #endif -->
		<!-- #ifndef MP-WEIXIN -->
		<image src="../../static/img/footerMark.png" mode="aspectFill" class="mark"></image>
		<!-- #endif -->
	</view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'


</script>
<style scoped lang="scss">
.footerMark{
	.mark{
		margin: 50rpx 0;
		margin-left: 50%;
		transform: translateX(-50%);
		width: 291rpx;
		height: 93rpx;
	}
}
</style>
