<template>
	<view class="borrowCardsCont">
		<view class="cardsBlock finish"  v-if="count">
			<view class="title"> 这里是标题 </view>
			<view class="head">
				<view>
					<view>可借额度（元）</view>
					<view class="price"> 2,0000</view>
					<view class="all"> 总额度 10000（元）</view>
				</view>
				<view class="butItem">
					<ButtonItems type="med-orange" value="去借款" @tap='click()'></ButtonItems>
				</view>
			</view>
			<view class="foot">
				<view>
					<view>本期待还金额 1,900.00 元</view>
					<view class="time">还款日 2019-05-05</view>
				</view>
				<view class="butItem">
					<ButtonItems type="med-blue-empty" value="去还款" @tap='goPath()'></ButtonItems>
				</view>
			</view>
		</view>
		<view class="cardsBlock">
			<view class="title">
				这里是标题
			</view>
			<view class="info">
				<view>
					<view class="price"> 2,0000</view>
					<view> 最高额度（元）</view>
				</view>
				<view class="butItem">
					<ButtonItems type="med-blue" value="立即申请" @tap='click()'></ButtonItems>
				</view>
			</view>
		</view>
		
	</view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'

const data = ref('222')
const count = computed(() => {

				return (type == 0)  
			
})
function click() {

				emit('click')
			
}
function goPath() {

				uni.navigateTo({
                    url: '/pages/borrow/repayment',
                });
			
}
const emit = defineEmits<{ (e: string, ...args: unknown[]): void }>()
const props = defineProps({
			options: Object,
			type: Number
		},
		data() {
			return {
				data: '222'
			};
		},
		,
		components: {
			ButtonItems
		},
		methods:{
			click:function(){
				this.$emit('click')
			},
			goPath:function(){
				uni.navigateTo({
                    url: '/pages/borrow/repayment',
                });
			}
		}
	})
</script>

<style lang="scss">
	.borrowCardsCont{
		.title{
			margin-bottom: 10rpx;
		}
		.info{
			display: flex;
			justify-content: space-between;
			color:$uni-text-color-grey;
			.price{
				font-size: 54rpx;
				color: $uni-color-primary;
			}
			.butItem{
				padding-top:50rpx; 
			}
		}
		.finish{
			margin-bottom: 40rpx;
			padding:0;
			.title{
				border-bottom: solid 2rpx $uni-border-color;
				padding:30rpx;
			}
			.head{
				display: flex;
				justify-content: space-between;
				margin:30rpx 30rpx 0;
				padding-bottom:30rpx;
				border-bottom: solid 2rpx $uni-border-color;
				.price{
					font-size: 54rpx;
					color: $uni-color-primary;
				}
				.all{
					color:$uni-text-color-grey;
				}
			}
			.foot{
				display: flex;
				justify-content: space-between;
				padding:30rpx;
				.time{
					color:$uni-text-color-grey;
					margin-top: 10rpx;
				}
			}
			.butItem{
				display: flex;
				align-items: center;
			}
		}
	}
</style>
