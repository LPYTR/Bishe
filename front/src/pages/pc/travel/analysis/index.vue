<template>
    <div class="analysis-container">
        <!-- 顶部标题 + 筛选 -->
        <div class="page-header">
            <div class="header-left">
                <span class="header-icon">📊</span>
                <span class="header-title">旅游气象数据分析</span>
                <span class="header-sub">客流趋势 · 气象关联 · 多维统计</span>
            </div>
            <div class="filter-bar">
                <span class="filter-label">景区筛选</span>
                <el-select
                    v-model="selectedSpots"
                    multiple
                    collapse-tags
                    placeholder="选择景区（默认全部）"
                    size="small"
                    style="width: 260px"
                    @change="onFilterChange"
                >
                    <el-option v-for="s in spotOptions" :key="s" :label="s" :value="s"></el-option>
                </el-select>
                <span class="filter-label" style="margin-left:14px">年份</span>
                <el-select v-model="year" size="small" style="width: 90px" @change="onFilterChange">
                    <el-option label="2024年" value="2024"></el-option>
                    <el-option label="2023年" value="2023"></el-option>
                </el-select>
            </div>
            <div class="header-summary">
                <span v-for="c in summaryCards" :key="c.label" class="summary-card">
                    <span class="sv">{{ c.val }}</span>
                    <span class="sl">{{ c.label }}</span>
                </span>
            </div>
        </div>

        <!-- 主图表区 2×2 -->
        <div class="chart-grid">
            <!-- TL: 月客流 + 降雨量双轴折线 -->
            <div class="chart-card">
                <div class="chart-card-title">
                    <span class="title-dot"></span>月均客流量与降雨关联
                    <span class="chart-tip">（降雨量越高，客流越低）</span>
                </div>
                <div ref="lineChart" class="chart-body"></div>
            </div>

            <!-- TR: 各景区年客流对比柱图 -->
            <div class="chart-card">
                <div class="chart-card-title">
                    <span class="title-dot" style="background:#5B8FF9"></span>各景区年客流量对比
                    <span class="chart-tip">（单位：百人次）</span>
                </div>
                <div ref="barChart" class="chart-body"></div>
            </div>

            <!-- BL: 散点图（降雨 vs 客流） -->
            <div class="chart-card">
                <div class="chart-card-title">
                    <span class="title-dot" style="background:#F6BD16"></span>降雨量与客流量相关性分析
                    <span class="chart-tip">（散点图，每点代表1个月份）</span>
                </div>
                <div ref="scatterChart" class="chart-body"></div>
            </div>

            <!-- BR: 月份×周几热力图 -->
            <div class="chart-card">
                <div class="chart-card-title">
                    <span class="title-dot" style="background:#9270CA"></span>全年客流量热力分布
                    <span class="chart-tip">（月份 × 星期）</span>
                </div>
                <div ref="heatmapChart" class="chart-body"></div>
            </div>
        </div>
    </div>
</template>

<script>
import * as echarts from 'echarts'
import analyticsSample from '@/mock/visitorAnalyticsSample.json'

export default {
    name: 'DataAnalysis',
    data() {
        return {
            selectedSpots: [],
            year: '2024',
            charts: { line: null, bar: null, scatter: null, heatmap: null }
        }
    },
    computed: {
        spotOptions() {
            return analyticsSample.spots.map(s => s.name)
        },
        activeSpots() {
            if (!this.selectedSpots.length) return analyticsSample.spots
            return analyticsSample.spots.filter(s => this.selectedSpots.includes(s.name))
        },
        summaryCards() {
            const spots = this.activeSpots
            const total = spots.reduce((s, sp) => s + sp.annual, 0)
            const peak = analyticsSample.months[
                analyticsSample.spots[0].monthly.indexOf(Math.max(...analyticsSample.spots[0].monthly))
            ]
            const lowRainMonth = analyticsSample.rainfall.indexOf(Math.min(...analyticsSample.rainfall))
            return [
                { val: spots.length + '个', label: '参与分析景区' },
                { val: (total / 100).toFixed(0) + '万', label: '年度总客流' },
                { val: peak, label: '客流高峰月' },
                { val: analyticsSample.months[lowRainMonth], label: '最少降雨月' }
            ]
        }
    },
    mounted() {
        this.$nextTick(() => {
            this.initAll()
            window.addEventListener('resize', this.onResize)
        })
    },
    beforeDestroy() {
        window.removeEventListener('resize', this.onResize)
        Object.values(this.charts).forEach(c => c?.dispose())
    },
    methods: {
        initAll() {
            this.initLineChart()
            this.initBarChart()
            this.initScatterChart()
            this.initHeatmapChart()
        },
        onFilterChange() {
            this.$nextTick(() => this.initAll())
        },
        initLineChart() {
            if (!this.$refs.lineChart) return
            this.charts.line?.dispose()
            this.charts.line = echarts.init(this.$refs.lineChart)
            const months = analyticsSample.months
            const rainfall = analyticsSample.rainfall
            // 合计或均值客流
            const visitorArr = months.map((_, mi) =>
                this.activeSpots.reduce((s, sp) => s + sp.monthly[mi], 0)
            )
            const maxV = Math.max(...visitorArr)

            this.charts.line.setOption({
                backgroundColor: 'transparent',
                tooltip: {
                    trigger: 'axis',
                    backgroundColor: 'rgba(15,26,29,0.95)',
                    borderColor: '#1A3A3F',
                    textStyle: { color: '#B8C5C7', fontSize: 12 },
                    axisPointer: { lineStyle: { color: '#1A3A3F' } }
                },
                legend: {
                    data: ['月客流量（百人）', '月降雨量（mm）'],
                    textStyle: { color: '#B8C5C7', fontSize: 11 },
                    top: 4, right: 10
                },
                grid: { left: 60, right: 70, top: 44, bottom: 42 },
                xAxis: {
                    type: 'category',
                    data: months,
                    axisLabel: { color: '#869698', fontSize: 11, interval: 0 },
                    axisLine: { lineStyle: { color: '#1A3A3F' } },
                    axisTick: { show: false }
                },
                yAxis: [
                    {
                        type: 'value',
                        name: '客流（百人）',
                        nameLocation: 'end',
                        nameGap: 8,
                        nameTextStyle: { color: '#869698', fontSize: 10, align: 'left' },
                        axisLabel: { color: '#869698', fontSize: 10 },
                        splitLine: { lineStyle: { color: '#1A3A3F' } }
                    },
                    {
                        type: 'value',
                        name: '降雨（mm）',
                        nameLocation: 'end',
                        nameGap: 8,
                        nameTextStyle: { color: '#5B8FF9', fontSize: 10, align: 'right' },
                        axisLabel: { color: '#5B8FF9', fontSize: 10 },
                        splitLine: { show: false }
                    }
                ],
                series: [
                    {
                        name: '月客流量（百人）',
                        type: 'line',
                        yAxisIndex: 0,
                        data: visitorArr,
                        smooth: true,
                        lineStyle: { color: '#00C896', width: 2.5 },
                        itemStyle: { color: '#00C896' },
                        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                            { offset: 0, color: 'rgba(0,200,150,0.3)' },
                            { offset: 1, color: 'rgba(0,200,150,0.02)' }
                        ])},
                        symbol: 'circle',
                        symbolSize: 5
                    },
                    {
                        name: '月降雨量（mm）',
                        type: 'bar',
                        yAxisIndex: 1,
                        data: rainfall,
                        barMaxWidth: 14,
                        itemStyle: {
                            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                                { offset: 0, color: 'rgba(91,143,249,0.8)' },
                                { offset: 1, color: 'rgba(91,143,249,0.2)' }
                            ]),
                            borderRadius: [3, 3, 0, 0]
                        }
                    }
                ]
            })
        },
        initBarChart() {
            if (!this.$refs.barChart) return
            this.charts.bar?.dispose()
            this.charts.bar = echarts.init(this.$refs.barChart)
            const spots = this.activeSpots
            const PALETTE = ['#00C896', '#5B8FF9', '#F6BD16', '#E8684A', '#9270CA', '#6DC8EC', '#FF85C0', '#A0D080']

            this.charts.bar.setOption({
                backgroundColor: 'transparent',
                tooltip: {
                    trigger: 'axis',
                    backgroundColor: 'rgba(15,26,29,0.95)',
                    borderColor: '#1A3A3F',
                    textStyle: { color: '#B8C5C7', fontSize: 12 }
                },
                grid: { left: 50, right: 20, top: 36, bottom: spots.length > 5 ? 65 : 36 },
                xAxis: {
                    type: 'category',
                    data: spots.map(s => s.name),
                    axisLabel: {
                        color: '#869698',
                        fontSize: 11,
                        rotate: spots.length > 5 ? 35 : 0,
                        interval: 0
                    },
                    axisLine: { lineStyle: { color: '#1A3A3F' } },
                    axisTick: { show: false }
                },
                yAxis: {
                    type: 'value',
                    name: '百人次',
                    nameTextStyle: { color: '#869698', fontSize: 10 },
                    axisLabel: { color: '#869698', fontSize: 10 },
                    splitLine: { lineStyle: { color: '#1A3A3F' } }
                },
                series: [{
                    type: 'bar',
                    data: spots.map((s, i) => ({
                        value: Math.round(s.annual / 100),
                        itemStyle: {
                            color: PALETTE[i % PALETTE.length],
                            borderRadius: [4, 4, 0, 0]
                        }
                    })),
                    barMaxWidth: 36,
                    label: {
                        show: true,
                        position: 'top',
                        color: '#B8C5C7',
                        fontSize: 11,
                        formatter: '{c}'
                    }
                }]
            })
        },
        initScatterChart() {
            if (!this.$refs.scatterChart) return
            this.charts.scatter?.dispose()
            this.charts.scatter = echarts.init(this.$refs.scatterChart)
            const rainfall = analyticsSample.rainfall
            const months = analyticsSample.months
            const PALETTE = ['#00C896', '#5B8FF9', '#F6BD16', '#E8684A', '#9270CA', '#6DC8EC', '#FF85C0', '#A0D080']

            const series = this.activeSpots.map((spot, si) => ({
                name: spot.name,
                type: 'scatter',
                data: spot.monthly.map((v, mi) => [rainfall[mi], v, months[mi]]),
                symbolSize: 10,
                itemStyle: { color: PALETTE[si % PALETTE.length], opacity: 0.85 },
                emphasis: { scale: 1.4 }
            }))

            this.charts.scatter.setOption({
                backgroundColor: 'transparent',
                tooltip: {
                    trigger: 'item',
                    backgroundColor: 'rgba(15,26,29,0.95)',
                    borderColor: '#1A3A3F',
                    textStyle: { color: '#B8C5C7', fontSize: 12 },
                    formatter: (p) => `<b>${p.seriesName}</b><br/>月份：${p.data[2]}<br/>降雨：${p.data[0]}mm<br/>客流：${p.data[1]}百人次`
                },
                legend: {
                    type: 'scroll',
                    data: this.activeSpots.map(s => s.name),
                    textStyle: { color: '#B8C5C7', fontSize: 10 },
                    top: 4, right: 6, itemWidth: 10, itemHeight: 10
                },
                grid: { left: 58, right: 20, top: 36, bottom: 52 },
                xAxis: {
                    name: '月降雨量(mm)',
                    nameLocation: 'middle',
                    nameGap: 30,
                    nameTextStyle: { color: '#869698', fontSize: 10 },
                    axisLabel: { color: '#869698', fontSize: 10 },
                    splitLine: { lineStyle: { color: '#1A3A3F' } }
                },
                yAxis: {
                    name: '客流量(百人)',
                    nameLocation: 'middle',
                    nameGap: 42,
                    nameTextStyle: { color: '#869698', fontSize: 10 },
                    axisLabel: { color: '#869698', fontSize: 10 },
                    splitLine: { lineStyle: { color: '#1A3A3F' } }
                },
                series
            })
        },
        initHeatmapChart() {
            if (!this.$refs.heatmapChart) return
            this.charts.heatmap?.dispose()
            this.charts.heatmap = echarts.init(this.$refs.heatmapChart)
            const heatData = analyticsSample.weekdayHeatmap
            const months = analyticsSample.months
            const weekdays = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

            const data = []
            heatData.forEach((row, mi) => {
                row.forEach((val, wi) => {
                    data.push([wi, mi, val])
                })
            })

            this.charts.heatmap.setOption({
                backgroundColor: 'transparent',
                tooltip: {
                    position: 'top',
                    backgroundColor: 'rgba(15,26,29,0.95)',
                    borderColor: '#1A3A3F',
                    textStyle: { color: '#B8C5C7', fontSize: 12 },
                    formatter: (p) => `${months[p.data[1]]} ${weekdays[p.data[0]]}<br/>客流指数：<b style="color:#00C896">${p.data[2]}</b>`
                },
                grid: { left: 48, right: 80, top: 16, bottom: 36 },
                xAxis: {
                    type: 'category',
                    data: weekdays,
                    splitArea: { show: true, areaStyle: { color: ['rgba(26,58,63,0.15)', 'transparent'] } },
                    axisLabel: { color: '#B8C5C7', fontSize: 11, interval: 0 },
                    axisTick: { show: false },
                    axisLine: { show: false }
                },
                yAxis: {
                    type: 'category',
                    data: months,
                    splitArea: { show: true, areaStyle: { color: ['rgba(26,58,63,0.15)', 'transparent'] } },
                    axisLabel: { color: '#B8C5C7', fontSize: 11, interval: 0 },
                    axisTick: { show: false },
                    axisLine: { show: false }
                },
                visualMap: {
                    min: 10, max: 100,
                    calculable: true,
                    orient: 'vertical',
                    right: 6, top: 'center',
                    inRange: { color: ['#0A1214', '#1A3A3F', '#00A87F', '#00C896', '#69F0AE'] },
                    textStyle: { color: '#869698', fontSize: 10 }
                },
                series: [{
                    type: 'heatmap',
                    data,
                    label: { show: false },
                    emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,200,150,0.5)' } }
                }]
            })
        },
        onResize() {
            Object.values(this.charts).forEach(c => c?.resize())
        }
    }
}
</script>

<style lang="scss" scoped>
$bg: #0A1214;
$bg-panel: #0F1A1D;
$border: #1A3A3F;
$primary: #00C896;
$text-main: #FFFFFF;
$text-sub: #B8C5C7;
$text-weak: #869698;

.analysis-container {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    background: linear-gradient(135deg, $bg 0%, #102023 100%);
    padding: 10px;
    box-sizing: border-box;
    gap: 10px;
}

// ── 顶部 ──────────────────────────────────────────────
.page-header {
    display: flex;
    align-items: center;
    gap: 16px;
    background: $bg-panel;
    border: 1px solid $border;
    border-radius: 10px;
    padding: 10px 18px;
    flex-shrink: 0;
    flex-wrap: wrap;
}

.header-left {
    display: flex;
    align-items: center;
    gap: 10px;
    flex-shrink: 0;

    .header-icon { font-size: 20px; }

    .header-title {
        font-size: 18px;
        font-weight: bold;
        color: $text-main;
        letter-spacing: 2px;
        white-space: nowrap;
    }

    .header-sub {
        font-size: 11px;
        color: $text-weak;
        letter-spacing: 1px;
        border-left: 1px solid $border;
        padding-left: 10px;
    }
}

.filter-bar {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-shrink: 0;

    ::v-deep .el-input__inner {
        background: rgba(10,18,20,0.8) !important;
        border-color: $border !important;
        color: $text-sub !important;
        height: 30px;
        line-height: 30px;
    }
    ::v-deep .el-select .el-tag { background: rgba(0,200,150,0.15); border-color: $primary; color: $primary; }
}

.filter-label { font-size: 12px; color: $text-weak; flex-shrink: 0; }

.header-summary {
    display: flex;
    gap: 10px;
    margin-left: auto;
}

.summary-card {
    display: flex;
    flex-direction: column;
    align-items: center;
    background: rgba(26,58,63,0.4);
    border: 1px solid $border;
    border-radius: 8px;
    padding: 5px 14px;
    min-width: 72px;

    .sv { font-size: 18px; font-weight: bold; color: $primary; line-height: 1.3; }
    .sl { font-size: 10px; color: $text-weak; }
}

// ── 图表网格 ─────────────────────────────────────────
.chart-grid {
    flex: 1;
    display: grid;
    grid-template-columns: 1fr 1fr;
    grid-template-rows: 1fr 1fr;
    gap: 10px;
    min-height: 0;
}

.chart-card {
    background: $bg-panel;
    border: 1px solid $border;
    border-radius: 10px;
    display: flex;
    flex-direction: column;
    overflow: hidden;
}

.chart-card-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    color: $text-sub;
    letter-spacing: 1px;
    padding: 10px 14px 8px;
    border-bottom: 1px solid $border;
    flex-shrink: 0;

    .title-dot {
        width: 8px;
        height: 8px;
        border-radius: 50%;
        background: $primary;
        flex-shrink: 0;
    }

    .chart-tip {
        font-size: 10px;
        color: $text-weak;
    }
}

.chart-body {
    flex: 1;
    min-height: 0;
}
</style>
