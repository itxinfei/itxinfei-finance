<template>
    <view class="lendCards">
        <view class="itemsBlock box-dis-flex">
            <view class="leftBox">
				<view class="title">{{options.name}}</view>
				<view class="infoBox">
					<view class="">
						<view class="cl-red"><text class="num">{{utils.ratePercent(options.annualRate)}}</text> %</view>
						<view class="">约定借款年华利息</view>
					</view>
					<view class="time">
						<view class="">{{options.period}} 天</view>
						<view>期限</view>
					</view>
				</view>
			</view>
			<view class="ritBox">
				<view> 剩余 {{utils.priceFormat(options.remainingAmount)}} 元</view>
				<view class="butItem"><ButtonItems type="med-blue-empty" value="出借" @click="bindClick"></ButtonItems></view>
				<view> 持满30天可转让</view>
			</view>
        </view>
    </view>
</template>

<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'
import * as utils from '@/utils/utils'

function close(e) {

                emit('close');
                e.stopPropagation();
            
}
function bindClick() {

                emit('click');
            
}
const emit = defineEmits<{ (e: string, ...args: unknown[]): void }>()
const props = defineProps({
            data: {
                type: Object,
                default: function(e) {
                    return {}
                }
            },
			options: {
				type: Object,
				default: {}
			}
        })

</script>

<style scoped lang="scss">
    .lendCards {
		color:$uni-text-color-grey;
       .leftBox{
		   flex: 1;
		   .title{
			   color:$uni-text-color-greyb;
		   }
		   .infoBox{
			   display: flex;
			   justify-content: space-between;
			   .num{
				   font-size: 64rpx;
				   line-height: 94rpx;
			   }
			   .time{
				   line-height: 3;
				   width: 180rpx;
				   text-align: center;
			   }
		   }
	   }
	   .ritBox{
		   text-align: right;
		   .butItem{
			   margin: 20rpx;
		   }
	   }
    }

</style>
