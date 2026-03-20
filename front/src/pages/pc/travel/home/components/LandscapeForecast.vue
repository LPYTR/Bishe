<template>
    <div class="landscapeForecast">
        <div class="title">
            <span>
                <svg t="1724838988690" class="icon" viewBox="0 0 1024 1024" version="1.1"
                    xmlns="http://www.w3.org/2000/svg" p-id="25818" width="30" height="30">
                    <path
                        d="M769 441.8c0 156.2-126.6 282.8-282.8 282.8-156.2 0.1-282.8-126.6-282.8-282.8C203.4 285.6 330 159 486.2 159 642.4 159 769 285.6 769 441.8z"
                        fill="#ffffff" p-id="25819" data-spm-anchor-id="a313x.search_index.0.i46.575d3a81ZcbH2B"
                        class="selected"></path>
                    <path
                        d="M769 450.7c-4.9 0-8.9-4-8.9-8.9 0-91.1-45.2-176.1-120.8-227.2-4.1-2.7-5.1-8.3-2.4-12.3 2.7-4.1 8.2-5.1 12.3-2.4 80.5 54.4 128.6 144.8 128.6 241.9 0.1 4.9-3.9 8.9-8.8 8.9z"
                        fill="#705B57" p-id="25820"></path>
                    <path
                        d="M927.2 545.5H80.8c-21.2 0-38.5 16.5-38.5 37.8 0 21.3 17.2 37.8 38.5 37.8h423.4c6.8 0.1 12.4 5.7 12.4 12.6 0 6.9-5.5 12.4-12.4 12.6H330.9c-21.3 0-38.5 20.7-38.5 42s17.2 42 38.5 42H177c-21.2 0-38.5 20.7-38.5 42s17.2 42 38.5 42h500.1c21.3 0 38.5-20.7 38.5-42s-17.2-42-38.5-42H831c21.2 0 38.5-20.7 38.5-42 0-21.2-17.2-42-38.5-42h-32.8c-7 0-12.6-5.6-12.6-12.6s5.6-12.6 12.6-12.6h129c21.3 0 38.5-16.5 38.5-37.8 0-21.3-17.2-37.8-38.5-37.8z"
                        fill="#ffffff" p-id="25821" data-spm-anchor-id="a313x.search_index.0.i47.575d3a81ZcbH2B"
                        class="selected"></path>
                    <path
                        d="M676.9 823.1c-4.9 0-8.9-4-8.9-8.9s4-8.9 8.9-8.9c15.5 0 29.6-15.8 29.6-33.1s-14.1-33.1-29.6-33.1c-4.9 0-8.9-4-8.9-8.9s4-8.9 8.9-8.9h153.9c15.5 0 29.6-15.8 29.6-33.1s-14.1-33.1-29.6-33.1H798c-11.8 0-21.5-9.6-21.5-21.5s9.6-21.5 21.5-21.5h129c16.6 0 29.6-12.7 29.6-28.9s-13-28.9-29.6-28.9H126.5c-4.9 0-8.9-4-8.9-8.9s4-8.9 8.9-8.9H927c26.5 0 47.3 20.5 47.3 46.7s-20.8 46.7-47.3 46.7H798c-2.1 0-3.7 1.7-3.7 3.7 0 2.1 1.7 3.7 3.7 3.7h32.8c25.2 0 47.3 23.8 47.3 50.9 0 27.1-22.1 50.9-47.3 50.9H712.2c7.4 9 12 20.7 12 33.1 0.1 27.1-22.1 50.9-47.3 50.9zM440.2 823.1H176.8c-25.2 0-47.3-23.8-47.3-50.9 0-4.9 4-8.9 8.9-8.9s8.9 4 8.9 8.9c0 17.3 14.1 33.1 29.6 33.1h263.4c4.9 0 8.9 4 8.9 8.9s-4.1 8.9-9 8.9z"
                        fill="#54686B" p-id="25822"></path>
                </svg>
                &ensp;气象景观预报
            </span>
            <span class="spot_title">{{ select_spot?.scenicName }}</span>
            <div>
                <el-select placeholder="日出" v-model="localLandscape" style="width: 100px;height:40px" size="small"
                    @change="onLandscapeChange">
                    <el-option v-for="item in landscapeOptions" :key="item.value" :label="item.label"
                        :value="item.value">
                    </el-option>
                </el-select>
            </div>
        </div>

        <div class="content">
            <div class="collectTime">
                <span>预报时间:{{ landscape24Data?.forecastTime }}</span>
            </div>
            <div id="landscapeChart"></div>
        </div>
    </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
    name: 'LandscapeForecast',
    props: {
        select_spot: {
            type: Object,
            default: () => ({})
        },
        landscape: {
            type: String,
            default: ''
        },
        landscapeOptions: {
            type: Array,
            default: () => []
        },
        landscape24Data: {
            type: Object,
            default: () => ({})
        }
    },
    data() {
        return {
            localLandscape: this.landscape,
            myChart: null,
            resizeHandler: null
        }
    },
    beforeDestroy() {
        if (this.resizeHandler) {
            window.removeEventListener('resize', this.resizeHandler)
        }
        if (this.myChart) {
            this.myChart.dispose()
            this.myChart = null
        }
    },
    watch: {
        landscape(val) {
            this.localLandscape = val
        },
        landscape24Data: {
            handler(val) {
                if (val) {
                    this.$nextTick(() => {
                        this.initBox3Chart(this.localLandscape || '日出')
                    })
                }
            },
            deep: true
        }
    },
    methods: {
        onLandscapeChange(val) {
            this.$emit('update:landscape', val)
            this.$emit('initBox3Chart', val)
            this.initBox3Chart(val)
        },
        // 气象景观图表
        initBox3Chart(type) {
            if (!this.landscape24Data || !this.landscape24Data.date) return

            let data, date
            // console.log(type)
            date = this.landscape24Data.date
            if (type === '日落') {
                data = this.landscape24Data.sunsetPercent
            } else if (type === '日出') {
                data = this.landscape24Data.sunrisePercent
            } else if (type === '云海') {
                data = this.landscape24Data.seacloudsPercent
            } else if (type === '星空') {
                data = this.landscape24Data.starPercent
            } else if (type === '雪景') {
                data = this.landscape24Data.snowPercent
            }
            let chartDom = document.getElementById('landscapeChart')
            if (!chartDom) return

            // 设置echarts容器大小，否则初次渲染大小不对
            if (!this.myChart) {
                this.myChart = echarts.init(chartDom)
            }
            let option = {
                grid: {
                    // 让图表占满容器
                    top: '30px',
                    left: '40px',
                    right: '20px',
                    bottom: '30px'
                },
                tooltip: {
                    trigger: 'item',
                    formatter: '时间:{b} <br/>出现概率 :{c}%'
                },
                xAxis: {
                    type: 'category',
                    data: date,
                    axisLine: {
                        // y轴线的颜色以及宽度
                        show: true,

                        lineStyle: {
                            color: 'white',
                            type: 'solid'
                        }
                    }
                },
                yAxis: {
                    name: '出现概率%',
                    type: 'value',
                    min: 0, // Y轴最小值
                    max: 100, // Y轴最大值
                    axisLine: {
                        // y轴线的颜色以及宽度
                        show: true,
                        lineStyle: {
                            color: 'white',
                            type: 'solid'
                        }
                    }
                },
                series: [
                    {
                        data: data,
                        label: {
                            show: true,
                            position: 'top', // 设置标签显示在柱子顶部
                            color: 'white'
                        },
                        type: 'bar',
                        itemStyle: {
                            // 定义渐变色
                            color: {
                                type: 'linear',
                                x: 0,
                                y: 0,
                                x2: 0,
                                y2: 1,
                                colorStops: [
                                    { offset: 0, color: '#81C784' }, // 逐渐变色起点（绿色）
                                    { offset: 1, color: '#4CAF50' } // 逐渐变色终点（浅绿色）
                                ],
                                global: false // false: 使用每个图形的局部坐标，否则使用整个画布
                            }
                        }
                    }
                ]
            }
            option && this.myChart.setOption(option)

            // 绑定 resize 事件，保存引用以便销毁时移除
            if (!this.resizeHandler) {
                this.resizeHandler = () => { this.myChart && this.myChart.resize() }
                window.addEventListener('resize', this.resizeHandler)
            }
        }
    }
}
</script>

<style lang="scss" scoped>
// 气象景观预报
.landscapeForecast {
    width: 100%;
    height: 32%;
    background: #0F1A1D;
    border: 1px solid #1A3A3F;
    border-radius: 8px;
    box-sizing: border-box;
    overflow: hidden;
    transition: border-color 0.3s;

    &:hover {
        border-color: rgba(0, 200, 150, 0.4);
    }

    .title {
        width: 100%;
        height: 15%;
        min-height: 32px;
        display: flex;
        justify-content: space-between;
        align-items: center;
        border-left: 3px solid #00C896;
        background: rgba(0, 200, 150, 0.06);
        padding: 0 10px;
        box-sizing: border-box;

        span {
            font-size: 14px;
            color: #FFFFFF;
            letter-spacing: 1px;
            font-weight: bold;
            display: flex;
            align-items: center;
            gap: 6px;
        }

        .spot_title {
            font-size: 12px;
            color: #00C896;
            font-weight: normal;
        }
    }

    .content {
        width: 100%;
        height: 85%;
        display: flex;
        flex-wrap: wrap;

        .collectTime {
            width: 100%;
            height: 10%;
            display: flex;
            justify-content: center;
            align-items: center;

            span {
                color: white;
                font-size: 14px;
            }
        }

        #landscapeChart {
            width: 100%;
            height: 90%;
        }
    }
}
</style>
