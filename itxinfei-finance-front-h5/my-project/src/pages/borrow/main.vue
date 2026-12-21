<template>
    <view class="content borrowCont">
        <view class="contTop">
			<image src="../../static/img/borrowTopIco.png" mode="widthFix" class="topImg"></image>
		</view>
		<block v-for="(newsitem,index) in newsitems" :key="index">
			<borrow-cards :options="newsitem" :type="index" @click="goDetail(newsitem)"></borrow-cards>
		</block>
		<FooterMark></FooterMark>
    </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'

const scrollLeft = ref(0)
const isClickChange = ref(false)
const tabIndex = ref(0)
const newsitems = reactive([])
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
function randomfn() {

				let ary = [];
				for (let i = 0, length = 10; i < length; i++) {
					let aryItem = {
						loadingText: '加载更多...',
						data: []
					};
					if (i < 1) {
						for (let j = 1; j <= 10; j++) {
							aryItem.data.push(tpl['data' + Math.floor(Math.random() * 5)]);
						}
					}
					ary.push(aryItem);
				}
				return ary;
			
}
function goDetail() {

				uni.navigateTo({
                    url: '/pages/borrow/borrow',
                });
			
}
onLoad(() => {

			newsitems = randomfn()
		},
		components: {
			FooterMark,
			BorrowCards
		},
		
    
})
</script>

<style lang="scss" scoped>
    .borrowCont {
		margin-top: 30rpx;
		overflow: hidden;
		.topImg{
			margin-left: 50%;
			transform: translateX(-50%);
			width: 688rpx;
		}
	}
</style>
