<template>
    <view class="mpvue-picker">
        <view :class="{'pickerMask':showPicker}" @click="maskClick" catchtouchmove="true"></view>
        <view class="mpvue-picker-content " :class="{'mpvue-picker-view-show':showPicker}">
            <view class="mpvue-picker__hd" catchtouchmove="true">
                <view class="mpvue-picker__action" @click="pickerCancel">取消</view>
                <view class="mpvue-picker__action" :style="{color:themeColor}" @click="pickerConfirm">确定</view>
            </view>
            <!-- 单列 -->
            <picker-view indicator-style="height: 40px;" class="mpvue-picker-view" :value="pickerValue" @change="pickerChange" v-if="mode==='selector' && pickerValueSingleArray.length > 0">
                <block>
                    <picker-view-column>
                        <view class="picker-item" v-for="(item,index) in pickerValueSingleArray" :key="index">{{item.label}}</view>
                    </picker-view-column>
                </block>
            </picker-view>
            <!-- 时间选择器 -->
            <picker-view indicator-style="height: 40px;" class="mpvue-picker-view" :value="pickerValue" @change="pickerChange" v-if="mode==='timeSelector'">
                <block>
                    <picker-view-column>
                        <view class="picker-item" v-for="(item,index) in pickerValueHour" :key="index">{{item.label}}</view>
                    </picker-view-column>
                    <picker-view-column>
                        <view class="picker-item" v-for="(item,index) in pickerValueMinute" :key="index">{{item.label}}</view>
                    </picker-view-column>
                </block>
            </picker-view>
            <!-- 多列选择 -->
            <picker-view indicator-style="height: 40px;" class="mpvue-picker-view" :value="pickerValue" @change="pickerChange" v-if="mode==='multiSelector'">
                <block v-for="(n,index) in pickerValueMulArray.length" :key="index">
                    <picker-view-column>
                        <view class="picker-item" v-for="(item,index1) in pickerValueMulArray[n]" :key="index1">{{item.label}}</view>
                    </picker-view-column>
                </block>
            </picker-view>
            <!-- 二级联动 -->
            <picker-view indicator-style="height: 40px;" class="mpvue-picker-view" :value="pickerValue" @change="pickerChangeMul" v-if="mode==='multiLinkageSelector' && deepLength===2">
                <block>
                    <picker-view-column>
                        <view class="picker-item" v-for="(item,index) in pickerValueMulTwoOne" :key="index">{{item.label}}</view>
                    </picker-view-column>
                    <picker-view-column>
                        <view class="picker-item" v-for="(item,index) in pickerValueMulTwoTwo" :key="index">{{item.label}}</view>
                    </picker-view-column>
                </block>
            </picker-view>
            <!-- 三级联动 -->
            <picker-view indicator-style="height: 40px;" class="mpvue-picker-view" :value="pickerValue" @change="pickerChangeMul" v-if="mode==='multiLinkageSelector' && deepLength===3">
                <block>
                    <picker-view-column>
                        <view class="picker-item" v-for="(item,index) in pickerValueMulThreeOne" :key="index">{{item.label}}</view>
                    </picker-view-column>
                    <picker-view-column>
                        <view class="picker-item" v-for="(item,index) in pickerValueMulThreeTwo" :key="index">{{item.label}}</view>
                    </picker-view-column>
                    <picker-view-column>
                        <view class="picker-item" v-for="(item,index) in pickerValueMulThreeThree" :key="index">{{item.label}}</view>
                    </picker-view-column>
                </block>
            </picker-view>
        </view>
    </view>
</template>

<script setup lang="ts">

import { ref, reactive, computed, watch } from 'vue'

const pickerChangeValue = reactive([])
let pickerValue = reactive([])
const pickerValueArrayChange = ref(true)
const modeChange = ref(false)
let pickerValueSingleArray = reactive([])
let pickerValueHour = reactive([])
let pickerValueMinute = reactive([])
let pickerValueMulArray = reactive([])
let pickerValueMulTwoOne = reactive([])
let pickerValueMulTwoTwo = reactive([])
let pickerValueMulThreeOne = reactive([])
let pickerValueMulThreeTwo = reactive([])
let pickerValueMulThreeThree = reactive([])
watch(pickerValueArray, () => {

                pickerValueArrayChange.value = true;
            
})
watch(mode, () => {

                modeChange.value = true;
            
})
watch(pickerValueArray, () => {

				initPicker(val);
			
})
function initPicker(valueArray) {

                let pickerValueArray = valueArray;
                pickerValue = pickerValueDefault;
                // 初始化多级联动
                if (mode === 'selector') {
                    pickerValueSingleArray = valueArray;
                } else if (mode === 'timeSelector') {
                    modeChange.value = false;
                    let hourArray = [];
                    let minuteArray = [];
                    for (let i = 0; i < 24; i++) {
                        hourArray.push({
                            value: i,
                            label: i > 9 ? `${i} 时` : `0${i} 时`
                        });
                    }
                    for (let i = 0; i < 60; i++) {
                        minuteArray.push({
                            value: i,
                            label: i > 9 ? `${i} 分` : `0${i} 分`
                        });
                    }
                    pickerValueHour = hourArray;
                    pickerValueMinute = minuteArray;
                } else if (mode === 'multiSelector') {
                    pickerValueMulArray = valueArray;
                } else if (mode === 'multiLinkageSelector' && deepLength === 2) {
                    // 两级联动
                    let pickerValueMulTwoOne = [];
                    let pickerValueMulTwoTwo = [];
                    // 第一列
                    for (let i = 0, length = pickerValueArray.length; i < length; i++) {
                        pickerValueMulTwoOne.push(pickerValueArray[i]);
                    }
                    // 渲染第二列
                    // 如果有设定的默认值
                    if (pickerValueDefault.length === 2) {
                        let num = pickerValueDefault[0];
                        for (
                            let i = 0, length = pickerValueArray[num].children.length; i < length; i++
                        ) {
                            pickerValueMulTwoTwo.push(pickerValueArray[num].children[i]);
                        }
                    } else {
                        for (
                            let i = 0, length = pickerValueArray[0].children.length; i < length; i++
                        ) {
                            pickerValueMulTwoTwo.push(pickerValueArray[0].children[i]);
                        }
                    }
                    pickerValueMulTwoOne = pickerValueMulTwoOne;
                    pickerValueMulTwoTwo = pickerValueMulTwoTwo;
                } else if (
                    mode === 'multiLinkageSelector' &&
                    deepLength === 3
                ) {
                    let pickerValueMulThreeOne = [];
                    let pickerValueMulThreeTwo = [];
                    let pickerValueMulThreeThree = [];
                    // 第一列
                    for (let i = 0, length = pickerValueArray.length; i < length; i++) {
                        pickerValueMulThreeOne.push(pickerValueArray[i]);
                    }
                    // 渲染第二列
                    pickerValueDefault =
                        pickerValueDefault.length === 3 ?
                        pickerValueDefault :
                        [0, 0, 0];
                    if (pickerValueDefault.length === 3) {
                        let num = pickerValueDefault[0];
                        for (
                            let i = 0, length = pickerValueArray[num].children.length; i < length; i++
                        ) {
                            pickerValueMulThreeTwo.push(pickerValueArray[num].children[i]);
                        }
                        // 第三列
                        let numSecond = pickerValueDefault[1];
                        for (let i = 0, length = pickerValueArray[num].children[numSecond].children.length; i < length; i++) {
                            pickerValueMulThreeThree.push(
                                pickerValueArray[num].children[numSecond].children[i]
                            );
                        }
                    }
                    pickerValueMulThreeOne = pickerValueMulThreeOne;
                    pickerValueMulThreeTwo = pickerValueMulThreeTwo;
                    pickerValueMulThreeThree = pickerValueMulThreeThree;
                }
            
}
function show() {

                setTimeout(() => {
                    if (pickerValueArrayChange.value || modeChange.value) {
                        initPicker(pickerValueArray);
                        showPicker = true;
                        pickerValueArrayChange.value = false;
                        modeChange.value = false;
                    } else {
                        showPicker = true;
                    }
                }, 0);
            
}
function maskClick() {

                pickerCancel();
            
}
function pickerCancel() {

                showPicker = false;
                _initPickerVale();
                let pickObj = {
                    index: pickerValue,
                    value: _getPickerLabelAndValue(pickerValue, mode).value,
                    label: _getPickerLabelAndValue(pickerValue, mode).label
                };
                emit('onCancel', pickObj);
            
}
function pickerConfirm(e) {

                showPicker = false;
                _initPickerVale();
                let pickObj = {
                    index: pickerValue,
                    value: _getPickerLabelAndValue(pickerValue, mode).value,
                    label: _getPickerLabelAndValue(pickerValue, mode).label
                };
                emit('onConfirm', pickObj);
            
}
function showPickerView() {

                showPicker = true;
            
}
function pickerChange(e) {

                pickerValue = e.mp.detail.value;
                let pickObj = {
                    index: pickerValue,
                    value: _getPickerLabelAndValue(pickerValue, mode).value,
                    label: _getPickerLabelAndValue(pickerValue, mode).label
                };
                emit('onChange', pickObj);
            
}
function pickerChangeMul(e) {

                if (deepLength === 2) {
                    let pickerValueArray = pickerValueArray;
                    let changeValue = e.mp.detail.value;
                    // 处理第一列滚动
                    if (changeValue[0] !== pickerValue[0]) {
                        let pickerValueMulTwoTwo = [];
                        // 第一列滚动第二列数据更新
                        for (let i = 0, length = pickerValueArray[changeValue[0]].children.length; i < length; i++) {
                            pickerValueMulTwoTwo.push(pickerValueArray[changeValue[0]].children[i]);
                        }
                        pickerValueMulTwoTwo = pickerValueMulTwoTwo;
                        // 第二列初始化为 0
                        changeValue[1] = 0;
                    }
                    pickerValue = changeValue;
                } else if (deepLength === 3) {
                    let pickerValueArray = pickerValueArray;
                    let changeValue = e.mp.detail.value;
                    let pickerValueMulThreeTwo = [];
                    let pickerValueMulThreeThree = [];
                    // 重新渲染第二列
                    // 如果是第一列滚动
                    if (changeValue[0] !== pickerValue[0]) {
                        pickerValueMulThreeTwo = [];
                        for (let i = 0, length = pickerValueArray[changeValue[0]].children.length; i < length; i++) {
                            pickerValueMulThreeTwo.push(pickerValueArray[changeValue[0]].children[i]);
                        }
                        // 重新渲染第三列
                        for (let i = 0, length = pickerValueArray[changeValue[0]].children[0].children.length; i <
                            length; i++) {
                            pickerValueMulThreeThree.push(pickerValueArray[changeValue[0]].children[0].children[i]);
                        }
                        changeValue[1] = 0;
                        changeValue[2] = 0;
                        pickerValueMulThreeTwo = pickerValueMulThreeTwo;
                        pickerValueMulThreeThree = pickerValueMulThreeThree;
                    } else if (changeValue[1] !== pickerValue[1]) {
                        // 第二列滚动
                        // 重新渲染第三列
                        pickerValueMulThreeThree = [];
                        pickerValueMulThreeTwo = pickerValueMulThreeTwo;
                        for (let i = 0, length = pickerValueArray[changeValue[0]].children[changeValue[1]].children.length; i <
                            length; i++) {
                            pickerValueMulThreeThree.push(pickerValueArray[changeValue[0]].children[changeValue[1]].children[
                                i]);
                        }
                        changeValue[2] = 0;
                        pickerValueMulThreeThree = pickerValueMulThreeThree;
                    }
                    pickerValue = changeValue;
                }
                let pickObj = {
                    index: pickerValue,
                    value: _getPickerLabelAndValue(pickerValue, mode).value,
                    label: _getPickerLabelAndValue(pickerValue, mode).label
                };
                emit('onChange', pickObj);
            
}
const emit = defineEmits<{ (e: string, ...args: unknown[]): void }>()
const props = defineProps({
            /* mode */
            mode: {
                type: String,
                default: 'selector'
            },
            /* picker 数值 */
            pickerValueArray: {
                type: Array,
                default(){
					return []
				}
            },
            /* 默认值 */
            pickerValueDefault: {
                type: Array,
                default(){
                	return []
                }
            },
            /* 几级联动 */
            deepLength: {
                type: Number,
                default: 2
            },
            /* 主题色 */
            themeColor: String
        })
let _initPickerVale: ReturnType<typeof setTimeout> | null = null
let _getPickerLabelAndValue: ReturnType<typeof setTimeout> | null = null

</script>

<style>
    .pickerMask {
        position: fixed;
        z-index: 1000;
        top: 0;
        right: 0;
        left: 0;
        bottom: 0;
        background: rgba(0, 0, 0, 0.6);
    }

    .mpvue-picker-content {
        position: fixed;
        bottom: 0;
        left: 0;
        width: 100%;
        transition: all 0.3s ease;
        transform: translateY(100%);
        z-index: 3000;
    }

    .mpvue-picker-view-show {
        transform: translateY(0);
    }

    .mpvue-picker__hd {
        display: flex;
        padding: 9px 15px;
        background-color: #fff;
        position: relative;
        text-align: center;
        font-size: 17px;
    }

    .mpvue-picker__hd:after {
        content: ' ';
        position: absolute;
        left: 0;
        bottom: 0;
        right: 0;
        height: 1px;
        border-bottom: 1px solid #e5e5e5;
        color: #e5e5e5;
        transform-origin: 0 100%;
        transform: scaleY(0.5);
    }

    .mpvue-picker__action {
        display: block;
        flex: 1;
        color: #1aad19;
    }

    .mpvue-picker__action:first-child {
        text-align: left;
        color: #888;
    }

    .mpvue-picker__action:last-child {
        text-align: right;
    }

    .picker-item {
        text-align: center;
        line-height: 40px;
        font-size: 16px;
    }

    .mpvue-picker-view {
        position: relative;
        bottom: 0;
        left: 0;
        width: 100%;
        height: 238px;
        background-color: rgba(255, 255, 255, 1);
    }
</style>
