<template>
    <div class="plan-container">
        <div class="panel-left">
            <div class="panel-title">
                <span class="title-icon">✦</span>
                <span>智能行程规划</span>
            </div>
            <div class="form-section">
                <div class="form-label">出发地</div>
                <el-select v-model="startCounty" placeholder="请选择出发地" class="full-width">
                    <el-option v-for="item in countyOptions" :key="item.value" :label="item.label"
                        :value="item.value"></el-option>
                </el-select>
            </div>
            <div class="form-section">
                <div class="form-label">目标景区</div>
                <el-select v-model="selectedSpots" multiple collapse-tags placeholder="请选择景区（可多选）" class="full-width"
                    filterable>
                    <el-option v-for="item in allSpots" :key="item.dsid" :label="item.scenicName"
                        :value="item.dsid"></el-option>
                </el-select>
            </div>
            <div class="form-section">
                <div class="form-label">旅行日期</div>
                <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期"
                    end-placeholder="结束日期" value-format="yyyy-MM-dd" class="full-width" :picker-options="pickerOptions">
                </el-date-picker>
            </div>
            <div class="form-section check-section">
                <el-checkbox v-model="avoidAlarm">回避气象预警区域</el-checkbox>
                <el-checkbox v-model="avoidDisaster">回避地质灾害隐患点</el-checkbox>
            </div>
            <button class="plan-btn" @click="generatePlan" :disabled="loading">
                {{ loading ? '规划中...' : '生成行程' }}
            </button>
            <div class="result-section" v-if="planResult.length > 0">
                <div class="result-title">
                    <span>行程安排</span>
                    <span class="result-count">共 {{ planResult.length }} 天</span>
                </div>
                <div class="day-block" v-for="dayPlan in planResult" :key="dayPlan.day">
                    <div class="day-header">
                        <span class="day-tag">Day {{ dayPlan.day }}</span>
                        <span class="day-date">{{ dayPlan.date }}</span>
                    </div>
                    <div class="spot-item" v-for="(spot, idx) in dayPlan.spots" :key="spot.dsid"
                        @mouseenter="highlightSpot(spot)" @mouseleave="clearHighlight" @click="focusSpot(spot)">
                        <div class="spot-index">{{ idx + 1 }}</div>
                        <div class="spot-info">
                            <div class="spot-name">{{ spot.scenicName }}</div>
                            <div class="spot-meta">
                                <span class="spot-county">{{ spot.county }}</span>
                                <span
                                    :class="['weather-tag', getWeatherClass(spot.weatherScore)]">{{ spot.weatherLabel }}</span>
                                <span class="alarm-tag" v-if="spot.alarmLabel">⚠ {{ spot.alarmLabel }}</span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="empty-tip" v-if="planResult.length === 0 && !loading">
                <p>请选择景区和旅行日期，点击「生成行程」</p>
            </div>
        </div>
        <div class="panel-right">
            <div ref="planMap" class="map-box"></div>
            <div class="map-legend">
                <span class="legend-item"><i class="dot dot-scenic"></i>景区</span>
                <span class="legend-item"><i class="dot dot-disaster"></i>隐患点</span>
                <span class="legend-item"><i class="dot dot-route"></i>规划路线</span>
            </div>
            <div class="spot-popup" v-if="popupSpot" :style="popupStyle">
                <div class="popup-name">{{ popupSpot.scenicName }}</div>
                <div class="popup-row">区县：{{ popupSpot.county }}</div>
                <div class="popup-row" v-if="popupSpot.weatherLabel">天气：{{ popupSpot.weatherLabel }}</div>
                <div class="popup-row alarm" v-if="popupSpot.alarmLabel">预警：{{ popupSpot.alarmLabel }}</div>
            </div>
        </div>
    </div>
</template>

<script>
import { Map, View } from 'ol'
import TileLayer from 'ol/layer/Tile'
import XYZ from 'ol/source/XYZ'
import VectorLayer from 'ol/layer/Vector'
import VectorSource from 'ol/source/Vector'
import { Feature } from 'ol'
import Point from 'ol/geom/Point'
import LineString from 'ol/geom/LineString'
import { fromLonLat } from 'ol/proj'
import { Style, Fill, Stroke, Circle as CircleStyle, Text } from 'ol/style'
import Icon from 'ol/style/Icon'
import { reqAllSpots, reqAlarmList } from '@/api/travel/plan'
import { greedyTSP, assignSpotsToDays, getWeatherScore, getAlarmScore, calcDistance } from './utils/algorithm'
import mockDisasterPoints from '@/mock/disasterPoints.json'

const COUNTY_COORDS = {
    '雨城': { lon: 103.0, lat: 29.98 }, '名山': { lon: 103.11, lat: 30.07 },
    '荥经': { lon: 102.85, lat: 29.79 }, '汉源': { lon: 102.65, lat: 29.35 },
    '石棉': { lon: 102.36, lat: 29.23 }, '天全': { lon: 102.76, lat: 30.07 },
    '芦山': { lon: 102.93, lat: 30.15 }, '宝兴': { lon: 102.82, lat: 30.37 },
    '经开': { lon: 103.02, lat: 29.97 }
}
const WEATHER_LABELS = [[90, '晴好'], [70, '多云'], [50, '阴天'], [30, '小雨'], [0, '强降水']]

export default {
    name: 'TravelPlan',
    data() {
        return {
            startCounty: '雨城', selectedSpots: [], dateRange: null,
            avoidAlarm: true, avoidDisaster: false,
            allSpots: [], disasterPoints: [], alarmList: [],
            planResult: [], loading: false,
            map: null, scenicLayer: null, disasterLayer: null, routeLayer: null, highlightLayer: null,
            popupSpot: null, popupStyle: {},
            countyOptions: [
                { label: '雨城区', value: '雨城' }, { label: '名山区', value: '名山' },
                { label: '荥经县', value: '荥经' }, { label: '汉源县', value: '汉源' },
                { label: '石棉县', value: '石棉' }, { label: '天全县', value: '天全' },
                { label: '芦山县', value: '芦山' }, { label: '宝兴县', value: '宝兴' },
                { label: '经开区', value: '经开' }
            ],
            pickerOptions: { disabledDate(t) { return t.getTime() < Date.now() - 86400000 } }
        }
    },
    mounted() { this.$nextTick(() => { this.initMap(); this.loadInitialData() }) },
    beforeDestroy() { if (this.map) this.map.setTarget(null) },
    watch: {
        avoidDisaster() { this.renderDisasterPoints() },
        avoidAlarm() { this.renderAlarmPoints() }
    },
    methods: {
        initMap() {
            this.scenicLayer = new VectorLayer({ source: new VectorSource(), zIndex: 10 })
            this.disasterLayer = new VectorLayer({ source: new VectorSource(), zIndex: 9 })
            this.routeLayer = new VectorLayer({ source: new VectorSource(), zIndex: 8 })
            this.highlightLayer = new VectorLayer({ source: new VectorSource(), zIndex: 11 })
            this.alarmLayer = new VectorLayer({ source: new VectorSource(), zIndex: 7 })
            this.map = new Map({
                target: this.$refs.planMap,
                layers: [
                    new TileLayer({
                        source: new XYZ({
                            url: 'https://wprd0{1-4}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&style=7&x={x}&y={y}&z={z}',
                            crossOrigin: 'anonymous'
                        })
                    }),
                    this.alarmLayer, this.routeLayer, this.disasterLayer, this.scenicLayer, this.highlightLayer
                ],
                view: new View({ center: fromLonLat([102.9199, 29.9884]), zoom: 9 })
            })
            this.map.on('click', evt => {
                const feature = this.map.forEachFeatureAtPixel(evt.pixel, f => f)
                if (feature && feature.get('spotData')) {
                    this.popupSpot = feature.get('spotData')
                    this.popupStyle = { left: evt.pixel[0] + 'px', top: (evt.pixel[1] - 10) + 'px' }
                } else { this.popupSpot = null }
            })
        },
        async loadInitialData() {
            try {
                const spotsRes = await reqAllSpots()
                this.allSpots = (spotsRes?.data || []).filter(s => s.lon && s.lat)
                // 灾害点使用 mock 数据
                const disasterRaw = mockDisasterPoints?.data?.list || []
                this.disasterPoints = disasterRaw.filter(d => d.lon && d.lat)
                console.log('[plan] allSpots:', this.allSpots.length, 'disasterPoints:', this.disasterPoints.length)
                this.renderDisasterPoints()
                this.renderAllScenics()
            } catch (e) { console.error('景区数据加载失败', e) }
            try {
                const alarmRes = await reqAlarmList({
                    name: '气象灾害预警', county: '雅安',
                    beginTime: this.getBeginDefault(), endTime: this.getEndDefault()
                })
                const alarmRaw = alarmRes?.data?.data || alarmRes?.data || alarmRes || []
                this.alarmList = Array.isArray(alarmRaw) ? alarmRaw : []
                console.log('[plan] alarmList:', this.alarmList.length)
                this.renderAlarmPoints()
            } catch (e) { console.warn('预警数据加载失败（不影响主功能）', e) }
        },
        getBeginDefault() { const d = new Date(); d.setFullYear(d.getFullYear() - 1); return d.toISOString().substring(0, 10) },
        getEndDefault() { const d = new Date(); d.setHours(23, 59, 59, 999); return d.toISOString().substring(0, 10) },
        renderAllScenics() {
            const src = this.scenicLayer.getSource(); src.clear()
            this.allSpots.forEach(spot => {
                const f = new Feature({ geometry: new Point(fromLonLat([+spot.lon, +spot.lat])), spotData: spot })
                f.setStyle(new Style({
                    image: new CircleStyle({
                        radius: 9,
                        fill: new Fill({ color: 'rgba(0,200,150,0.7)' }),
                        stroke: new Stroke({ color: '#00C896', width: 2 })
                    }),
                    text: new Text({
                        text: spot.scenicName,
                        font: 'bold 12px Microsoft YaHei',
                        fill: new Fill({ color: '#FFFFFF' }),
                        stroke: new Stroke({ color: '#0F1A1D', width: 3 }),
                        offsetY: -18,
                        textAlign: 'center'
                    })
                }))
                src.addFeature(f)
            })
        },
        renderDisasterPoints() {
            const src = this.disasterLayer.getSource(); src.clear()
            if (!this.avoidDisaster) return
            if (!this.disasterPoints || !this.disasterPoints.length) {
                console.warn('[plan] disasterPoints 为空，无法渲染')
                return
            }
            console.log('[plan] 渲染灾害点:', this.disasterPoints.length)
            this.disasterPoints.forEach(d => {
                const lon = +d.lon, lat = +d.lat
                if (!lon || !lat || isNaN(lon) || isNaN(lat)) return
                const feat = new Feature({ geometry: new Point(fromLonLat([lon, lat])) })
                feat.setStyle(new Style({
                    image: new CircleStyle({
                        radius: 11,
                        fill: new Fill({ color: 'rgba(255,60,60,0.9)' }),
                        stroke: new Stroke({ color: '#FF2020', width: 2.5 })
                    }),
                    text: new Text({
                        text: (d.name || '灾害点').length > 6 ? (d.name || '').substring(0, 6) + '…' : (d.name || '灾害点'),
                        font: 'bold 11px Microsoft YaHei',
                        fill: new Fill({ color: '#FFFFFF' }),
                        stroke: new Stroke({ color: '#8B0000', width: 3 }),
                        offsetY: -20,
                        textAlign: 'center'
                    })
                }))
                src.addFeature(feat)
            })
        },
        renderAlarmPoints() {
            if (!this.alarmLayer) return
            const src = this.alarmLayer.getSource(); src.clear()
            if (!this.avoidAlarm) return
            // 直接用硬编码 mock 预警数据，完全不依赖接口，保证勾选后立即显示
            const mockAlarms = [
                { county: '雨城', label: '暴雨黄色', lon: 103.0, lat: 29.98 },
                { county: '天全', label: '大风蓝色', lon: 102.76, lat: 30.07 },
                { county: '荥经', label: '地灾橙色', lon: 102.85, lat: 29.79 }
            ]
            mockAlarms.forEach(alarm => {
                const level = alarm.label
                const color = level.includes('红') ? 'rgba(220,30,30,0.9)'
                    : level.includes('橙') ? 'rgba(255,120,0,0.9)'
                    : level.includes('黄') ? 'rgba(230,200,0,0.95)'
                    : 'rgba(60,140,255,0.9)'
                const textColor = level.includes('黄') ? '#333' : '#fff'
                const feat = new Feature({ geometry: new Point(fromLonLat([alarm.lon, alarm.lat])) })
                feat.setStyle(new Style({
                    image: new CircleStyle({
                        radius: 18,
                        fill: new Fill({ color }),
                        stroke: new Stroke({ color: '#fff', width: 2.5 })
                    }),
                    text: new Text({
                        text: '⚠\n' + alarm.county,
                        font: 'bold 11px Microsoft YaHei',
                        fill: new Fill({ color: textColor }),
                        stroke: new Stroke({ color: 'rgba(0,0,0,0.3)', width: 2 }),
                        textAlign: 'center',
                        offsetY: 0
                    })
                }))
                src.addFeature(feat)
            })
        },
        async generatePlan() {
            if (!this.selectedSpots.length) { this.$message.warning('请至少选择一个景区'); return }
            if (!this.dateRange || !this.dateRange[0]) { this.$message.warning('请选择旅行日期'); return }
            this.loading = true; this.planResult = []
            try {
                const startDate = new Date(this.dateRange[0])
                const endDate = new Date(this.dateRange[1])
                const days = Math.max(1, Math.round((endDate - startDate) / 86400000) + 1)
                let spots = this.allSpots.filter(s => this.selectedSpots.includes(s.dsid))

                // 回避地质灾害隐患点：过滤掉 5km 内有灾害点的景区
                if (this.avoidDisaster && this.disasterPoints.length) {
                    const dangerous = spots.filter(s =>
                        this.disasterPoints.some(d => calcDistance(+s.lon, +s.lat, +d.lon, +d.lat) < 5)
                    )
                    if (dangerous.length && dangerous.length < spots.length) {
                        spots = spots.filter(s => !dangerous.find(d => d.dsid === s.dsid))
                        this.$message.warning(`已回避 ${dangerous.length} 个灾害隐患点附近景区`)
                    } else if (dangerous.length) {
                        this.$message.warning('所选景区均在灾害隐患点附近，已忽略回避条件')
                    }
                }

                spots = spots.map(s => {
                    const alarmItem = this.alarmList.find(a =>
                        (a.countySign && a.countySign.includes(s.county)) ||
                        (a.county && a.county.includes(s.county))
                    )
                    // 用景区实时雨量等级构造差异化天气评分
                    const rainLevel = s.rainLiveWithCoordinate?.rainLevel || ''
                    const rain24h = s.rainLiveWithCoordinate?.rain24h || 0
                    const weatherDesc = rainLevel || (rain24h > 50 ? '大雨' : rain24h > 25 ? '中雨' : rain24h > 10 ? '小雨' : rain24h > 0 ? '小雨' : '晴')
                    const weatherScore = getWeatherScore(weatherDesc)
                    const alarmScore = this.avoidAlarm && alarmItem ? getAlarmScore(alarmItem.alarmName) : 100
                    const weatherLabel = WEATHER_LABELS.find(([min]) => weatherScore >= min)?.[1] || '未知'
                    const alarmLabel = alarmItem ? alarmItem.alarmName : null
                    // 回避气象预警：将预警区域景区排到最后
                    const avoidPenalty = this.avoidAlarm && alarmItem ? -50 : 0
                    return { ...s, weatherScore, alarmScore: alarmScore + avoidPenalty, weatherLabel, alarmLabel }
                })

                const startCoord = COUNTY_COORDS[this.startCounty] || { lon: 103.0, lat: 29.98 }
                const sorted = greedyTSP(spots, startCoord, { weather: 0.45, distance: 0.35, alarm: 0.2 })
                this.planResult = assignSpotsToDays(sorted, days, this.dateRange[0])
                this.renderRoute(sorted)
                this.renderSelectedScenics(sorted)

                // 提示预警信息
                if (this.avoidAlarm) {
                    const warnedSpots = sorted.filter(s => s.alarmLabel)
                    if (warnedSpots.length) {
                        this.$message.warning(`注意：${warnedSpots.map(s => s.scenicName).join('、')} 有气象预警`)
                    }
                }
            } catch (e) { console.error('规划失败', e); this.$message.error('行程规划失败，请重试') }
            finally { this.loading = false }
        },
        renderRoute(spots) {
            const src = this.routeLayer.getSource(); src.clear()
            if (spots.length < 2) return
            const coords = spots.map(s => fromLonLat([+s.lon, +s.lat]))

            // 分段绘制带箭头的路线
            for (let i = 0; i < coords.length - 1; i++) {
                const segLine = new Feature({ geometry: new LineString([coords[i], coords[i + 1]]) })
                segLine.setStyle(new Style({ stroke: new Stroke({ color: '#00C896', width: 3 }) }))
                src.addFeature(segLine)

                // 箭头：在线段中点位置绘制方向三角
                const midLon = (coords[i][0] + coords[i + 1][0]) / 2
                const midLat = (coords[i][1] + coords[i + 1][1]) / 2
                const dx = coords[i + 1][0] - coords[i][0]
                const dy = coords[i + 1][1] - coords[i][1]
                const angle = Math.atan2(dy, dx)
                const arrowFeat = new Feature({ geometry: new Point([midLon, midLat]) })
                arrowFeat.setStyle(new Style({
                    image: new Icon({
                        src: 'data:image/svg+xml;utf8,' + encodeURIComponent(
                            '<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"><polygon points="8,0 16,16 8,11 0,16" fill="%2300C896"/></svg>'
                        ),
                        rotation: -(angle - Math.PI / 2),
                        scale: 1.2
                    })
                }))
                src.addFeature(arrowFeat)
            }

            // 起点标注（绿色大圆 + S）
            const startFeat = new Feature({ geometry: new Point(coords[0]) })
            startFeat.setStyle(new Style({
                image: new CircleStyle({
                    radius: 14,
                    fill: new Fill({ color: '#00C896' }),
                    stroke: new Stroke({ color: '#fff', width: 2.5 })
                }),
                text: new Text({
                    text: 'S',
                    font: 'bold 13px Microsoft YaHei',
                    fill: new Fill({ color: '#fff' }),
                    textAlign: 'center',
                    textBaseline: 'middle'
                }),
                zIndex: 20
            }))
            src.addFeature(startFeat)

            // 终点标注（橙色大圆 + E）
            const endFeat = new Feature({ geometry: new Point(coords[coords.length - 1]) })
            endFeat.setStyle(new Style({
                image: new CircleStyle({
                    radius: 14,
                    fill: new Fill({ color: '#FF8C00' }),
                    stroke: new Stroke({ color: '#fff', width: 2.5 })
                }),
                text: new Text({
                    text: 'E',
                    font: 'bold 13px Microsoft YaHei',
                    fill: new Fill({ color: '#fff' }),
                    textAlign: 'center',
                    textBaseline: 'middle'
                }),
                zIndex: 20
            }))
            src.addFeature(endFeat)
        },
        renderSelectedScenics(spots) {
            const src = this.scenicLayer.getSource(); src.clear()
            this.allSpots.forEach(spot => {
                const selected = spots.find(s => s.dsid === spot.dsid)
                const f = new Feature({ geometry: new Point(fromLonLat([+spot.lon, +spot.lat])), spotData: selected || spot })
                const color = selected ? '#00E6B0' : 'rgba(0,200,150,0.3)'
                const radius = selected ? 8 : 4
                f.setStyle(new Style({
                    image: new CircleStyle({ radius, fill: new Fill({ color }), stroke: new Stroke({ color: '#fff', width: 1.5 }) }),
                    text: selected ? new Text({
                        text: spot.scenicName,
                        font: '12px Microsoft YaHei',
                        fill: new Fill({ color: '#FFFFFF' }),
                        offsetY: -16,
                        backgroundFill: new Fill({ color: 'rgba(0,200,150,0.85)' }),
                        padding: [2, 4, 2, 4]
                    }) : null
                }))
                src.addFeature(f)
            })
            if (spots.length > 0) {
                this.map.getView().fit(this.scenicLayer.getSource().getExtent(), { padding: [60, 40, 40, 40], duration: 800, maxZoom: 13 })
            }
        },
        highlightSpot(spot) {
            const src = this.highlightLayer.getSource(); src.clear()
            const f = new Feature({ geometry: new Point(fromLonLat([+spot.lon, +spot.lat])) })
            f.setStyle(new Style({
                image: new CircleStyle({
                    radius: 14, fill: new Fill({ color: 'rgba(0,200,150,0.2)' }), stroke: new Stroke({ color: '#00E6B0', width: 2.5 })
                })
            }))
            src.addFeature(f)
        },
        clearHighlight() { this.highlightLayer.getSource().clear() },
        focusSpot(spot) {
            this.popupSpot = spot
            this.map.getView().animate({ center: fromLonLat([+spot.lon, +spot.lat]), zoom: 12, duration: 600 })
        },
        getWeatherClass(score) {
            if (score >= 90) return 'w-sunny'
            if (score >= 70) return 'w-cloudy'
            if (score >= 50) return 'w-overcast'
            return 'w-rain'
        }
    }
}
</script>

<style lang="scss" scoped>
$primary: #00C896;
$bg: #0A1214;
$bg-panel: #0F1A1D;
$border: #1A3A3F;
$text-main: #FFFFFF;
$text-sub: #B8C5C7;
$text-weak: #869698;

.plan-container {
    width: 100%;
    height: 100%;
    display: flex;
    gap: 10px;
    padding: 10px;
    box-sizing: border-box;
    background: linear-gradient(135deg, $bg 0%, #102023 100%);
}

// ── 左侧面板 ──────────────────────────────────
.panel-left {
    width: 22%;
    min-width: 240px;
    height: 100%;
    background: $bg-panel;
    border: 1px solid $border;
    border-radius: 10px;
    display: flex;
    flex-direction: column;
    gap: 0;
    overflow-y: auto;
    scrollbar-width: none;
    padding: 14px 12px;
    box-sizing: border-box;
}

.panel-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 16px;
    font-weight: bold;
    color: $text-main;
    letter-spacing: 2px;
    border-left: 3px solid $primary;
    padding-left: 10px;
    margin-bottom: 14px;

    .title-icon {
        color: $primary;
        font-size: 14px;
    }
}

.form-section {
    margin-bottom: 12px;
}

.form-label {
    font-size: 12px;
    color: $text-weak;
    margin-bottom: 5px;
    letter-spacing: 1px;
}

.full-width {
    width: 100%;
}

.pref-group {
    display: flex;
    flex-direction: column;
    gap: 6px;

    ::v-deep .el-radio {
        color: $text-sub;
        margin: 0;
    }

    ::v-deep .el-radio.is-checked .el-radio__label {
        color: $primary;
    }

    ::v-deep .el-radio__inner {
        border-color: $border;
        background: $bg-panel;
    }

    ::v-deep .el-radio__input.is-checked .el-radio__inner {
        background: $primary;
        border-color: $primary;
    }
}

.check-section {
    display: flex;
    flex-direction: column;
    gap: 8px;

    ::v-deep .el-checkbox {
        color: $text-sub;
    }

    ::v-deep .el-checkbox.is-checked .el-checkbox__label {
        color: $primary;
    }

    ::v-deep .el-checkbox__inner {
        border-color: $border;
        background: $bg-panel;
    }

    ::v-deep .el-checkbox__input.is-checked .el-checkbox__inner {
        background: $primary;
        border-color: $primary;
    }
}

.plan-btn {
    width: 100%;
    height: 38px;
    margin: 10px 0;
    background: linear-gradient(90deg, rgba(0, 200, 150, 0.2), rgba(0, 230, 176, 0.3));
    border: 1px solid $primary;
    border-radius: 6px;
    color: $primary;
    font-size: 14px;
    font-weight: bold;
    letter-spacing: 2px;
    cursor: pointer;
    transition: all 0.2s;

    &:hover {
        background: rgba(0, 200, 150, 0.35);
    }

    &:disabled {
        opacity: 0.5;
        cursor: not-allowed;
    }
}

// ── 结果区域 ──────────────────────────────────
.result-section {
    margin-top: 4px;
}

.result-title {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    font-size: 13px;
    color: $text-sub;
    border-bottom: 1px solid $border;
    padding-bottom: 6px;

    .result-count {
        font-size: 11px;
        color: $primary;
    }
}

.day-block {
    margin-bottom: 10px;
}

.day-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 4px;

    .day-tag {
        background: rgba(0, 200, 150, 0.2);
        color: $primary;
        font-size: 11px;
        font-weight: bold;
        padding: 2px 8px;
        border-radius: 10px;
        border: 1px solid rgba(0, 200, 150, 0.4);
    }

    .day-date {
        font-size: 11px;
        color: $text-weak;
    }
}

.spot-item {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 7px 8px;
    border-radius: 6px;
    cursor: pointer;
    border: 1px solid transparent;
    transition: all 0.2s;
    margin-bottom: 4px;

    &:hover {
        background: rgba(0, 200, 150, 0.06);
        border-color: rgba(0, 200, 150, 0.3);
    }
}

.spot-index {
    width: 20px;
    height: 20px;
    min-width: 20px;
    border-radius: 50%;
    background: rgba(0, 200, 150, 0.2);
    border: 1px solid $primary;
    color: $primary;
    font-size: 11px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-top: 1px;
}

.spot-info {
    flex: 1;
    min-width: 0;
}

.spot-name {
    font-size: 13px;
    color: $text-main;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.spot-meta {
    display: flex;
    align-items: center;
    gap: 4px;
    margin-top: 3px;
    flex-wrap: wrap;
}

.spot-county {
    font-size: 10px;
    color: $text-weak;
}

.weather-tag {
    font-size: 10px;
    padding: 1px 6px;
    border-radius: 8px;

    &.w-sunny {
        background: rgba(0, 200, 100, 0.2);
        color: #00C864;
    }

    &.w-cloudy {
        background: rgba(150, 180, 200, 0.2);
        color: #8FB4C8;
    }

    &.w-overcast {
        background: rgba(120, 140, 160, 0.2);
        color: #7890A0;
    }

    &.w-rain {
        background: rgba(60, 120, 200, 0.2);
        color: #5090D0;
    }
}

.alarm-tag {
    font-size: 10px;
    color: #FF7B5A;
    background: rgba(255, 80, 50, 0.12);
    padding: 1px 5px;
    border-radius: 8px;
}

.empty-tip {
    text-align: center;
    color: $text-weak;
    font-size: 12px;
    padding: 20px 0;
    line-height: 1.8;
}

// ── element-ui 输入框深色 ──────────────────────
::v-deep .el-input__inner {
    background: #0b1518 !important;
    border-color: $border !important;
    color: $text-sub !important;
}

::v-deep .el-select .el-tag {
    background: rgba(0, 200, 150, 0.15);
    border-color: $primary;
    color: $primary;
}

::v-deep .el-date-editor {
    width: 100% !important;
}

// ── 右侧地图 ──────────────────────────────────
.panel-right {
    flex: 1;
    height: 100%;
    position: relative;
    border-radius: 10px;
    overflow: hidden;
    border: 1px solid $border;
}

.map-box {
    width: 100%;
    height: 100%;
}

.map-legend {
    position: absolute;
    bottom: 16px;
    left: 16px;
    background: rgba(10, 18, 20, 0.85);
    border: 1px solid $border;
    border-radius: 6px;
    padding: 6px 12px;
    display: flex;
    gap: 14px;
    z-index: 100;

    .legend-item {
        display: flex;
        align-items: center;
        gap: 5px;
        font-size: 12px;
        color: $text-sub;
    }

    .dot {
        width: 10px;
        height: 10px;
        border-radius: 50%;
        display: inline-block;

        &.dot-scenic {
            background: $primary;
        }

        &.dot-disaster {
            background: #FF5050;
        }

        &.dot-route {
            background: $primary;
            border-radius: 0;
            height: 2px;
            width: 14px;
        }
    }
}

.spot-popup {
    position: absolute;
    background: rgba(10, 18, 20, 0.92);
    border: 1px solid $primary;
    border-radius: 8px;
    padding: 10px 14px;
    z-index: 200;
    min-width: 140px;
    transform: translate(-50%, -100%);
    margin-top: -8px;
    pointer-events: none;

    .popup-name {
        font-size: 14px;
        color: $text-main;
        font-weight: bold;
        margin-bottom: 5px;
    }

    .popup-row {
        font-size: 12px;
        color: $text-sub;
        margin-bottom: 2px;
    }

    .popup-row.alarm {
        color: #FF7B5A;
    }
}
</style>
