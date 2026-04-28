<template>
    <div class="safety-container">
        <!-- 顶部标题栏 -->
        <div class="page-header">
            <div class="header-left">
                <span class="header-icon">🛡</span>
                <span class="header-title">景区安全评分大屏</span>
                <span class="header-sub">综合天气 · 地质灾害 · 气象预警</span>
            </div>
            <div class="header-stats">
                <div class="stat-card" v-for="s in statCards" :key="s.label" :class="s.cls">
                    <div class="stat-val">{{ s.val }}</div>
                    <div class="stat-label">{{ s.label }}</div>
                </div>
            </div>
            <div class="header-time">数据更新：{{ updateTime }}</div>
        </div>

        <!-- 主体区域 -->
        <div class="main-body">
            <!-- 左侧排行榜 -->
            <div class="panel-left">
                <div class="panel-title">综合评分排行</div>
                <div class="rank-list">
                    <div
                        class="rank-item"
                        v-for="(spot, idx) in rankedSpots"
                        :key="spot.dsid"
                        :class="{ active: selectedSpot && selectedSpot.dsid === spot.dsid }"
                        @click="selectSpot(spot)"
                    >
                        <div class="rank-no" :class="idx < 3 ? 'top' + (idx + 1) : ''">{{ idx + 1 }}</div>
                        <div class="rank-info">
                            <div class="rank-name">{{ spot.scenicName }}</div>
                            <div class="rank-county">{{ spot.county }} · {{ spot.scenicClass || '景区' }}</div>
                        </div>
                        <div class="rank-score-wrap">
                            <div class="rank-bar-bg">
                                <div
                                    class="rank-bar-fill"
                                    :style="{ width: spot.scores.total + '%', background: getScoreColor(spot.scores.total) }"
                                ></div>
                            </div>
                            <div class="rank-score" :style="{ color: getScoreColor(spot.scores.total) }">
                                {{ spot.scores.total }}
                            </div>
                        </div>
                        <div class="rank-level" :style="{ background: getScoreColor(spot.scores.total) }">
                            {{ getScoreLabel(spot.scores.total) }}
                        </div>
                    </div>
                </div>
            </div>

            <!-- 中间图表区 -->
            <div class="panel-center">
                <div class="panel-title">各景区综合安全评分</div>
                <div ref="barChart" class="bar-chart"></div>
                <!-- 图例 -->
                <div class="legend-row">
                    <span v-for="l in scoreLegend" :key="l.label" class="legend-item">
                        <i :style="{ background: l.color }"></i>{{ l.label }}
                    </span>
                </div>
            </div>

            <!-- 右侧详情 -->
            <div class="panel-right">
                <div class="panel-title">评分详情</div>
                <div v-if="!selectedSpot" class="detail-empty">← 点击左侧景区查看详情</div>
                <template v-else>
                    <div class="detail-header">
                        <div class="detail-name">{{ selectedSpot.scenicName }}</div>
                        <div class="detail-total" :style="{ color: getScoreColor(selectedSpot.scores.total) }">
                            {{ selectedSpot.scores.total }} <span>分</span>
                        </div>
                        <div class="detail-badge" :style="{ background: getScoreColor(selectedSpot.scores.total) }">
                            {{ getScoreLabel(selectedSpot.scores.total) }}
                        </div>
                    </div>
                    <div ref="radarChart" class="radar-chart"></div>
                    <!-- 三维度明细 -->
                    <div class="dim-cards">
                        <div class="dim-card" v-for="d in dimCards" :key="d.label">
                            <div class="dim-icon">{{ d.icon }}</div>
                            <div class="dim-info">
                                <div class="dim-label">{{ d.label }}</div>
                                <div class="dim-val" :style="{ color: getScoreColor(d.val) }">{{ d.val }}分</div>
                            </div>
                            <div class="dim-bar-bg">
                                <div class="dim-bar-fill" :style="{ width: d.val + '%', background: getScoreColor(d.val) }"></div>
                            </div>
                        </div>
                    </div>
                    <!-- 当前天气实况 -->
                    <div class="weather-info" v-if="selectedSpot.rainLiveWithCoordinate">
                        <div class="weather-title">当前气象实况</div>
                        <div class="weather-row">
                            <span>24h降水</span>
                            <span>{{ selectedSpot.rainLiveWithCoordinate.rain24h || 0 }} mm</span>
                        </div>
                        <div class="weather-row" v-if="selectedSpot.temperatureLiveWithCoordinate">
                            <span>当前气温</span>
                            <span>{{ selectedSpot.temperatureLiveWithCoordinate.dqqw }}°C</span>
                        </div>
                        <div class="weather-row" v-if="tourismIdxLabel">
                            <span>旅游指数</span>
                            <span>{{ tourismIdxLabel }}</span>
                        </div>
                    </div>
                </template>
            </div>
        </div>
    </div>
</template>

<script>
import * as echarts from 'echarts'
import { reqAllSpots } from '@/api/travel/home'
import mockDisasterPoints from '@/mock/disasterPoints.json'

// 当前活跃预警区域（与 plan 模块保持一致）
const ALARM_ZONES = [
    { county: '雨城', label: '暴雨黄色' },
    { county: '天全', label: '大风蓝色' },
    { county: '荥经', label: '地灾橙色' }
]

export default {
    name: 'SafetyScore',
    data() {
        return {
            allSpots: [],
            disasterPoints: [],
            rankedSpots: [],
            selectedSpot: null,
            barChartInst: null,
            radarChartInst: null,
            updateTime: new Date().toLocaleString('zh-CN'),
            scoreLegend: [
                { color: '#00C896', label: '安全(≥80)' },
                { color: '#A0D080', label: '良好(65-79)' },
                { color: '#F6BD16', label: '注意(50-64)' },
                { color: '#E8684A', label: '警告(35-49)' },
                { color: '#FF5252', label: '危险(<35)' }
            ]
        }
    },
    computed: {
        statCards() {
            const total = this.rankedSpots.length
            const safe = this.rankedSpots.filter(s => s.scores.total >= 75).length
            const caution = this.rankedSpots.filter(s => s.scores.total >= 50 && s.scores.total < 75).length
            const danger = this.rankedSpots.filter(s => s.scores.total < 50).length
            const avg = total ? Math.round(this.rankedSpots.reduce((s, r) => s + r.scores.total, 0) / total) : 0
            return [
                { label: '参评景区', val: total, cls: 'stat-total' },
                { label: '安全景区', val: safe, cls: 'stat-safe' },
                { label: '需关注', val: caution, cls: 'stat-caution' },
                { label: '高风险', val: danger, cls: 'stat-danger' },
                { label: '平均评分', val: avg, cls: 'stat-avg' }
            ]
        },
        dimCards() {
            if (!this.selectedSpot) return []
            const s = this.selectedSpot.scores
            return [
                { icon: '🌧', label: '天气安全', val: s.weatherScore },
                { icon: '⛰', label: '地质风险', val: s.disasterScore },
                { icon: '⚠', label: '预警状态', val: s.alarmScore }
            ]
        },
        tourismIdxLabel() {
            if (!this.selectedSpot) return ''
            const idx = this.selectedSpot.travelIndexList?.find(t => t.name === '旅游指数')
            if (!idx) return ''
            return idx.content || `等级${idx.level}`
        }
    },
    mounted() {
        this.disasterPoints = mockDisasterPoints?.data?.list || []
        this.loadSpots()
        window.addEventListener('resize', this.onResize)
    },
    beforeDestroy() {
        window.removeEventListener('resize', this.onResize)
        this.barChartInst?.dispose()
        this.radarChartInst?.dispose()
    },
    methods: {
        async loadSpots() {
            try {
                const res = await reqAllSpots()
                this.allSpots = (res?.data || []).filter(s => s.lon && s.lat)
            } catch {
                // 降级：使用 mock 数据不可用时给空数组
                this.allSpots = []
            }
            this.calcAllScores()
        },
        calcAllScores() {
            const scored = this.allSpots.map(spot => ({
                ...spot,
                scores: this.calcScore(spot)
            }))
            // 按综合分从高到低排序
            this.rankedSpots = scored.sort((a, b) => b.scores.total - a.scores.total)
            // 默认选中第一名
            if (this.rankedSpots.length) this.selectedSpot = this.rankedSpots[0]
            this.$nextTick(() => { this.initBarChart(); this.initRadarChart() })
        },
        calcScore(spot) {
            // ── 天气安全分（0-100）──────────────────────────────
            const rain = spot.rainLiveWithCoordinate?.rain24h || 0
            const rainScore = rain > 100 ? 10 : rain > 50 ? 30 : rain > 25 ? 55 : rain > 10 ? 75 : rain > 5 ? 88 : 100
            const tIdx = spot.travelIndexList?.find(t => t.name === '旅游指数')
            const idxScore = tIdx ? ([100, 82, 62, 35, 15][Math.min((tIdx.level || 1) - 1, 4)]) : 72
            const comfortIdx = spot.travelIndexList?.find(t => t.name === '人体舒适度指数')
            const comfortScore = comfortIdx ? (comfortIdx.level <= 3 ? 100 : comfortIdx.level <= 5 ? 72 : 45) : 72
            const weatherScore = Math.round(rainScore * 0.5 + idxScore * 0.3 + comfortScore * 0.2)

            // ── 地质灾害分（0-100）──────────────────────────────
            const countyDisasters = this.disasterPoints.filter(d => d.county === spot.county)
            let disasterScore = 100
            if (countyDisasters.length) {
                const lvlMap = { '高': 15, '较高': 38, '中': 62, '低': 82 }
                disasterScore = countyDisasters.reduce((min, d) => Math.min(min, lvlMap[d.level] ?? 82), 100)
            }

            // ── 预警状态分（0-100）──────────────────────────────
            const alarm = ALARM_ZONES.find(a => a.county === spot.county)
            let alarmScore = 100
            if (alarm) {
                if (alarm.label.includes('红')) alarmScore = 5
                else if (alarm.label.includes('橙')) alarmScore = 25
                else if (alarm.label.includes('黄')) alarmScore = 60
                else alarmScore = 80
            }

            // 综合安全分（0-100）：天气 40%、地质隐患 35%、预警状态 25%。论文与界面说明与设计一致。
            const total = Math.round(weatherScore * 0.4 + disasterScore * 0.35 + alarmScore * 0.25)
            return { weatherScore, disasterScore, alarmScore, total }
        },
        getScoreColor(score) {
            if (score >= 80) return '#00C896'
            if (score >= 65) return '#A0D080'
            if (score >= 50) return '#F6BD16'
            if (score >= 35) return '#E8684A'
            return '#FF5252'
        },
        getScoreLabel(score) {
            if (score >= 80) return '安全'
            if (score >= 65) return '良好'
            if (score >= 50) return '注意'
            if (score >= 35) return '警告'
            return '危险'
        },
        selectSpot(spot) {
            this.selectedSpot = spot
            this.$nextTick(() => this.initRadarChart())
        },
        initBarChart() {
            if (!this.$refs.barChart) return
            if (this.barChartInst) this.barChartInst.dispose()
            this.barChartInst = echarts.init(this.$refs.barChart)
            const names = this.rankedSpots.map(s => s.scenicName)
            const scores = this.rankedSpots.map(s => s.scores.total)
            const colors = scores.map(s => this.getScoreColor(s))
            this.barChartInst.setOption({
                backgroundColor: 'transparent',
                tooltip: {
                    trigger: 'axis',
                    backgroundColor: 'rgba(15,26,29,0.95)',
                    borderColor: '#1A3A3F',
                    textStyle: { color: '#B8C5C7', fontSize: 12 },
                    formatter: (params) => {
                        const s = this.rankedSpots[params[0].dataIndex]
                        return `<b style="color:#fff">${s.scenicName}</b><br/>
                            综合评分：<b style="color:${this.getScoreColor(s.scores.total)}">${s.scores.total}</b><br/>
                            天气安全：${s.scores.weatherScore} &nbsp; 地质：${s.scores.disasterScore} &nbsp; 预警：${s.scores.alarmScore}`
                    }
                },
                grid: { left: 120, right: 60, top: 16, bottom: 30 },
                xAxis: {
                    type: 'value',
                    max: 100,
                    axisLabel: { color: '#869698', fontSize: 10 },
                    splitLine: { lineStyle: { color: '#1A3A3F' } }
                },
                yAxis: {
                    type: 'category',
                    data: names,
                    inverse: true,
                    axisLabel: {
                        color: '#B8C5C7',
                        fontSize: 11,
                        interval: 0,
                        formatter: (val) => val.length > 5 ? val.substring(0, 5) + '…' : val
                    },
                    axisTick: { show: false },
                    axisLine: { lineStyle: { color: '#1A3A3F' } }
                },
                series: [{
                    type: 'bar',
                    data: scores.map((v, i) => ({ value: v, itemStyle: { color: colors[i], borderRadius: [0, 3, 3, 0] } })),
                    barMaxWidth: 18,
                    label: { show: true, position: 'right', color: '#B8C5C7', fontSize: 11, formatter: '{c}分' }
                }]
            })
            this.barChartInst.on('click', (params) => {
                this.selectSpot(this.rankedSpots[params.dataIndex])
            })
        },
        initRadarChart() {
            if (!this.$refs.radarChart || !this.selectedSpot) return
            if (this.radarChartInst) this.radarChartInst.dispose()
            this.radarChartInst = echarts.init(this.$refs.radarChart)
            const s = this.selectedSpot.scores
            this.radarChartInst.setOption({
                backgroundColor: 'transparent',
                tooltip: { backgroundColor: 'rgba(15,26,29,0.95)', borderColor: '#1A3A3F', textStyle: { color: '#B8C5C7' } },
                radar: {
                    indicator: [
                        { name: '天气安全', max: 100 },
                        { name: '地质风险', max: 100 },
                        { name: '预警状态', max: 100 }
                    ],
                    center: ['50%', '54%'],
                    radius: '58%',
                    shape: 'polygon',
                    splitNumber: 4,
                    axisName: {
                        color: '#B8C5C7',
                        fontSize: 12,
                        padding: [4, 8]
                    },
                    splitLine: { lineStyle: { color: '#1A3A3F' } },
                    splitArea: { areaStyle: { color: ['rgba(26,58,63,0.2)', 'rgba(26,58,63,0.1)'] } },
                    axisLine: { lineStyle: { color: '#1A3A3F' } }
                },
                series: [{
                    type: 'radar',
                    data: [{
                        value: [s.weatherScore, s.disasterScore, s.alarmScore],
                        name: this.selectedSpot.scenicName,
                        lineStyle: { color: this.getScoreColor(s.total), width: 2 },
                        areaStyle: { color: this.getScoreColor(s.total) + '33' },
                        itemStyle: { color: this.getScoreColor(s.total) }
                    }]
                }]
            })
        },
        onResize() {
            this.barChartInst?.resize()
            this.radarChartInst?.resize()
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

.safety-container {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    background: linear-gradient(135deg, $bg 0%, #102023 100%);
    padding: 10px;
    box-sizing: border-box;
    gap: 10px;
}

// ── 顶部标题 ────────────────────────────────────────
.page-header {
    display: flex;
    align-items: center;
    gap: 20px;
    background: $bg-panel;
    border: 1px solid $border;
    border-radius: 10px;
    padding: 10px 18px;
    flex-shrink: 0;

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

    .header-stats {
        display: flex;
        gap: 10px;
        flex: 1;
        justify-content: center;
    }

    .header-time {
        font-size: 11px;
        color: $text-weak;
        flex-shrink: 0;
    }
}

.stat-card {
    background: rgba(26,58,63,0.4);
    border: 1px solid $border;
    border-radius: 8px;
    padding: 6px 16px;
    text-align: center;
    min-width: 72px;

    .stat-val {
        font-size: 22px;
        font-weight: bold;
        color: $text-main;
        line-height: 1.2;
    }

    .stat-label {
        font-size: 10px;
        color: $text-weak;
        margin-top: 2px;
    }

    &.stat-safe  .stat-val { color: #00C896; }
    &.stat-caution .stat-val { color: #F6BD16; }
    &.stat-danger  .stat-val { color: #FF5252; }
    &.stat-avg .stat-val { color: #5B8FF9; }
}

// ── 主体 ────────────────────────────────────────────
.main-body {
    flex: 1;
    display: flex;
    gap: 10px;
    min-height: 0;
}

// ── 公共面板 ─────────────────────────────────────────
.panel-left, .panel-center, .panel-right {
    background: $bg-panel;
    border: 1px solid $border;
    border-radius: 10px;
    display: flex;
    flex-direction: column;
    overflow: hidden;
}

.panel-title {
    font-size: 13px;
    color: $text-sub;
    letter-spacing: 1px;
    padding: 10px 14px 8px;
    border-bottom: 1px solid $border;
    flex-shrink: 0;
}

// ── 左侧排行 ─────────────────────────────────────────
.panel-left {
    width: 26%;
    min-width: 220px;
}

.rank-list {
    flex: 1;
    overflow-y: auto;
    padding: 6px 8px;
    scrollbar-width: thin;
    scrollbar-color: $border transparent;
}

.rank-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 7px 8px;
    border-radius: 6px;
    cursor: pointer;
    transition: background 0.2s;
    margin-bottom: 3px;

    &:hover { background: rgba(0,200,150,0.07); }
    &.active { background: rgba(0,200,150,0.12); border: 1px solid rgba(0,200,150,0.3); }
}

.rank-no {
    width: 22px;
    height: 22px;
    border-radius: 50%;
    background: rgba(134,150,152,0.2);
    color: $text-weak;
    font-size: 11px;
    font-weight: bold;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;

    &.top1 { background: rgba(255,215,0,0.2); color: #FFD700; }
    &.top2 { background: rgba(192,192,192,0.2); color: #C0C0C0; }
    &.top3 { background: rgba(205,127,50,0.2); color: #CD7F32; }
}

.rank-info { flex: 1; min-width: 0; }
.rank-name { font-size: 12px; color: $text-main; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.rank-county { font-size: 10px; color: $text-weak; margin-top: 1px; }

.rank-score-wrap {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 3px;
    width: 60px;
    flex-shrink: 0;
}

.rank-bar-bg {
    width: 100%;
    height: 3px;
    background: $border;
    border-radius: 2px;
    overflow: hidden;
}

.rank-bar-fill {
    height: 100%;
    border-radius: 2px;
    transition: width 0.5s ease;
}

.rank-score { font-size: 13px; font-weight: bold; }

.rank-level {
    font-size: 9px;
    color: $bg;
    padding: 1px 5px;
    border-radius: 8px;
    font-weight: bold;
    flex-shrink: 0;
}

// ── 中间图表 ─────────────────────────────────────────
.panel-center {
    flex: 1;
}

.bar-chart {
    flex: 1;
    min-height: 0;
}

.legend-row {
    display: flex;
    gap: 14px;
    padding: 8px 14px;
    flex-shrink: 0;
    flex-wrap: wrap;
    border-top: 1px solid $border;
}

.legend-item {
    display: flex;
    align-items: center;
    gap: 5px;
    font-size: 11px;
    color: $text-weak;

    i {
        width: 10px;
        height: 10px;
        border-radius: 2px;
        display: inline-block;
        flex-shrink: 0;
    }
}

// ── 右侧详情 ─────────────────────────────────────────
.panel-right {
    width: 26%;
    min-width: 220px;
}

.detail-empty {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    color: $text-weak;
    font-size: 12px;
}

.detail-header {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 12px 14px 8px;
    border-bottom: 1px solid $border;
    flex-shrink: 0;
}

.detail-name { font-size: 14px; color: $text-main; font-weight: bold; flex: 1; }

.detail-total {
    font-size: 28px;
    font-weight: bold;
    line-height: 1;

    span { font-size: 12px; color: $text-weak; }
}

.detail-badge {
    font-size: 11px;
    color: $bg;
    padding: 2px 8px;
    border-radius: 10px;
    font-weight: bold;
}

.radar-chart {
    height: 220px;
    flex-shrink: 0;
}

.dim-cards {
    padding: 8px 12px;
    display: flex;
    flex-direction: column;
    gap: 8px;
    flex-shrink: 0;
}

.dim-card {
    display: flex;
    align-items: center;
    gap: 8px;

    .dim-icon { font-size: 16px; width: 20px; text-align: center; }

    .dim-info { width: 70px; flex-shrink: 0; }
    .dim-label { font-size: 11px; color: $text-weak; }
    .dim-val { font-size: 14px; font-weight: bold; }

    .dim-bar-bg {
        flex: 1;
        height: 5px;
        background: $border;
        border-radius: 3px;
        overflow: hidden;
    }

    .dim-bar-fill {
        height: 100%;
        border-radius: 3px;
        transition: width 0.5s ease;
    }
}

.weather-info {
    margin: 8px 12px;
    background: rgba(26,58,63,0.4);
    border: 1px solid $border;
    border-radius: 8px;
    padding: 10px 12px;
    flex-shrink: 0;

    .weather-title {
        font-size: 11px;
        color: $text-weak;
        margin-bottom: 8px;
        letter-spacing: 1px;
    }

    .weather-row {
        display: flex;
        justify-content: space-between;
        font-size: 12px;
        color: $text-sub;
        padding: 3px 0;
        border-bottom: 1px solid rgba(26,58,63,0.8);

        &:last-child { border-bottom: none; }

        span:last-child { color: $primary; font-weight: bold; }
    }
}
</style>
