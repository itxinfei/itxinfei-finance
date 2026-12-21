<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'

onLaunch(() => {

		
})
onShow(() => {

		
})
onHide(() => {

		
})
</script>

<style>
	@import './utils/common.css'
</style>
<style>
	/*每个页面公共css */
	body,page {
		min-height: 100%;
		max-width: 750px;
		display: flex;
		margin: 0 auto;
		background: $uni-bg-color;
	}
    
	/* #ifdef MP-BAIDU */
	page {
		width: 100%;
		max-width: 750px;
		height: 100%;
		display: block;
		background: $uni-bg-color;
	}

	swan-template {
		width: 100%;
		max-width: 750px;
		min-height: 100%;
		display: flex;
	}

	/* #endif */

	/* 原生组件模式下需要注意组件外部样式 */
	m-input {
		width: 100%;
		max-width: 750px;
		min-height: 100%;
		display: flex;
	}

	.content {
		display: flex;
		flex: 1;
		flex-direction: column;
		background-color: $uni-bg-color;;
	}

	.input-group {
		background-color: #ffffff;
		margin-top: 40rpx;
		position: relative;
	}

	.input-group::before {
		position: absolute;
		right: 0;
		top: 0;
		left: 0;
		height: 1rpx;
		content: '';
		-webkit-transform: scaleY(.5);
		transform: scaleY(.5);
		background-color: #c8c7cc;
	}

	.input-group::after {
		position: absolute;
		right: 0;
		bottom: 0;
		left: 0;
		height: 1rpx;
		content: '';
		-webkit-transform: scaleY(.5);
		transform: scaleY(.5);
		background-color: #c8c7cc;
	}

	.input-row {
		display: flex;
		flex-direction: row;
		position: relative;
	}

	.input-row .title {
		width: 20%;
		height: 50rpx;
		min-height: 50rpx;
		padding: 15rpx 0;
		padding-left: 30rpx;
		line-height: 50rpx;
	}

	.input-row.border::after {
		position: absolute;
		right: 0;
		bottom: 0;
		left: 15rpx;
		height: 1rpx;
		content: '';
		-webkit-transform: scaleY(.5);
		transform: scaleY(.5);
		background-color: #c8c7cc;
	}

	.btn-row {
		margin-top: 50rpx;
		padding: 20rpx;
	}

	button.primary {
		background-color: #0faeff;
	}
	
</style>
