<template>
    <div class="container">
        <div class="box">
            <div class="left">
                <!-- 天气实况 -->
                <WeatherCondition :select_spot="select_spot" :WeatherCondition="WeatherCondition" />
                <!-- 精细化预报 -->
                <RefinedForecast :select_spot="select_spot" :forecast.sync="forecast" :forecastOptions="forecastOptions"
                    :WeatherForecastCollecTime="WeatherForecastCollecTime" :WeatherForecastTable="WeatherForecastTable"
                    :WeatherForecast="WeatherForecast" @getweatherForecast="getweatherForecast" />
                <!-- 气象景观预报 -->
                <LandscapeForecast :select_spot="select_spot" :landscape.sync="landscape"
                    :landscapeOptions="landscapeOptions" :landscape24Data="landscape24Data"
                    @initBox3Chart="initBox3Chart" />

            </div>
            <div class="center">
                <WarningScroll :scrollText="scrollText" />
                <!-- 搜索 -->
                <SearchBox :area.sync="area" :areaOptions="areaOptions" :spot.sync="spot" :spotOptions="spotOptions"
                    :search.sync="search" @areaChange="areaChange" @spotChange="spotChange" @searchSpot="searchSpot" />
                <!-- 地图 -->
                <MapContainer ref="mapContainer" :spot_level="spot_level" :img_type="img_type"
                    :redDotFlagYJ="redDotFlagYJ" :redDotFlagYJXH="redDotFlagYJXH"
                    :spots_rain_station="spots_rain_station" :spots_temp_station="spots_temp_station"
                    :spot_data="spot_data" @changeLevel="handleChangeLevel" @changeType="handleChangeType"
                    @map-click="handleMapClick" />
            </div>

            <div class="right">
                <!-- 景区简介 -->
                <SpotIntroduction :select_spot="select_spot" :spot_introduction="spot_introduction"
                    :visible.sync="visible" />
                <!-- 负氧离子 -->
                <NegativeOxygenIon :tableData="tableData" />
                <!-- 旅游指数预报 -->
                <TourismForecast :select_spot="select_spot" :tourismIndexData="tourismIndexData" />
            </div>
        </div>
    </div>
</template>

<script>
import axios from 'axios'
import moment from 'moment'

// Config & Utils
import { NEGATIVE_ION_MAPPINGS } from './config/constants'
import { solveTime, solveTimeHour, solveWindDirection, formatDateToHourString } from './utils'

// Components
import WeatherCondition from './components/WeatherCondition.vue'
import NegativeOxygenIon from './components/NegativeOxygenIon.vue'
import TourismForecast from './components/TourismForecast.vue'
import WarningScroll from './components/WarningScroll.vue'
import SearchBox from './components/SearchBox.vue'
import MapContainer from './components/MapContainer.vue'
import SpotIntroduction from './components/SpotIntroduction.vue'
import RefinedForecast from './components/RefinedForecast.vue'
import LandscapeForecast from './components/LandscapeForecast.vue'

// 负氧离子
// import { reqNegToken } from '@/api/pc-index'

import {
    // reqWeatherCondition,
    req24Forecast,
    // req7Forecast,
    // reqAllSpots,
    // reqSearchSpots,
    reqIntroduction,
    // reqWarningList,
    // reqLandscape24,
    reqTourismIndex
} from '@/api/travel/home.js'

// Mock 数据
import mockAllSpots from '@/mock/getAllScenicSpot.json'
import mockGetList from '@/mock/getList.json'
import mockGetPercent from '@/mock/getPercent.json'
import mockLandscape24 from '@/mock/LandscapeProbabilityForecast24h.json'

export default {
    name: 'home',
    components: {
        WeatherCondition,
        NegativeOxygenIon,
        TourismForecast,
        WarningScroll,
        SearchBox,
        MapContainer,
        SpotIntroduction,
        RefinedForecast,
        LandscapeForecast
    },
    data() {
        return {
            // 1.天气实况
            WeatherCondition: null,
            // 2.景区实景||负氧离子
            monitor_url: '',
            tableData: [],
            // 3.旅游指数
            tourismIndexData: [],
            // 4.搜索
            area: '',
            areaOptions: [
                { value: '雅安' },
                { value: '雨城' },
                { value: '经开' },
                { value: '名山' },
                { value: '天全' },
                { value: '芦山' },
                { value: '宝兴' },
                { value: '荥经' },
                { value: '汉源' },
                { value: '石棉' }
            ],
            spot: '',
            spotOptions: [],
            search_spot: null,
            redDotFlagYJXH: false,
            redDotFlagYJ: false,
            select_spot_id: '',
            select_spot: null,
            search: '',
            // 5.地图
            scrollText: '',
            spots_rain_station: [],
            spots_temp_station: [],
            img_type: '',
            spot_level: '',
            spot_data: [],
            clickArea: '',

            // 6.景区简介
            spot_introduction: null,
            visible: false,
            introduction_urls: [
                'https://small.yaqxj.com.cn/yaqx/travel_pic/311803000001%E7%A2%A7%E5%B3%B0%E5%B3%A1.jpg',
                'https://small.yaqxj.com.cn/yaqx/travel_pic/311803000016%E4%B8%9C%E6%8B%89%E5%B1%B1.jpg',
                'https://small.yaqxj.com.cn/yaqx/travel_pic/311803000023%E7%89%9B%E8%83%8C%E5%B1%B1.jpg',
                'https://small.yaqxj.com.cn/yaqx/travel_pic/311803000028%E5%AE%89%E9%A1%BA%E5%9C%BA.jpg'
            ],

            //7.精细化预报
            forecast: '24',
            forecastOptions: [
                { value: '24', label: '24小时预报' },
                { value: '7', label: '7天预报' }
            ],
            WeatherForecastTable: null,
            WeatherForecastCollecTime: '缺',
            WeatherForecast: null,

            // 8.气象景观
            landscape: '',
            landscapeOptions: [
                { value: '日出' },
                { value: '日落' },
                { value: '云海' },
                { value: '星空' },
                { value: '雪景' }
            ],
            landscape24Data: null
        }
    },
    mounted() {
        Promise.all([
            this.redDot(),
            this.getAllSpots(),
            this.getNegToken(),
            this.warnningScroll()
        ]).catch(err => {
            console.error('Initial data fetch failed:', err)
        })
    },
    methods: {
        // 1.天气实况（mock）
        getweatherCondition(name) {
            const spot = mockAllSpots.data.find(s => s.scenicName === name) || mockAllSpots.data[0]
            const rain = spot.rainLiveWithCoordinate || {}
            const temp = spot.temperatureLiveWithCoordinate || {}
            // 按景区海拔/位置给出差异化的风向风速 mock
            const mockWindMap = {
                '碧峰峡': { dir: '东南风', speed: '1.2' }, '蒙顶山': { dir: '西南风', speed: '2.5' },
                '上里古镇': { dir: '南风', speed: '1.8' }, '龙苍沟': { dir: '西风', speed: '3.1' },
                '喇叭河': { dir: '北风', speed: '2.0' }, '神木垒': { dir: '西北风', speed: '4.2' },
                '达瓦更扎': { dir: '西北风', speed: '5.6' }, '轿顶山': { dir: '东北风', speed: '3.8' },
                '牛背山': { dir: '西风', speed: '4.5' }, '王岗坪': { dir: '南风', speed: '2.2' }
            }
            const wind = mockWindMap[name] || { dir: '东南风', speed: '1.5' }
            let rainfall = rain.rain1h != null ? rain.rain1h.toFixed(1) : '0.0'
            let temperature = temp.dqqw != null ? temp.dqqw.toFixed(1) : '缺'
            this.WeatherCondition = {
                wsName: spot.wsName,
                rainfall,
                windDirection: wind.dir,
                windSpeed: wind.speed,
                temperature,
                elementNum: 4
            }
            this.WeatherCondition.time = solveTimeHour(rain.time || temp.time || '')
        },


        // 2.负氧离子（mock）
        getNegToken() { this.fetchNegData() },
        fetchNegData() {
            const mockNegData = [
                { asa: 1850, devicename: '雅安市上里古镇大气负氧离子自动监测站', updatedate: '2026-03-12 10:00:00' },
                { asa: 3100, devicename: '荥经县龙苍沟风景区', updatedate: '2026-03-12 10:00:00' },
                { asa: 2200, devicename: '雅安市名山区蒙顶山风景区', updatedate: '2026-03-12 10:00:00' },
                { asa: 1500, devicename: '天全县喇叭河景区大气负（氧）离子监测站', updatedate: '2026-03-12 10:00:00' },
                { asa: 2800, devicename: '雅安市海子山大气负氧离子自动监测站', updatedate: '2026-03-12 10:00:00' },
                { asa: 1200, devicename: '雅安市气象局观测场大气负氧离子自动监测站', updatedate: '2026-03-12 10:00:00' },
            ]
            mockNegData.filter(item => {
                let tourismName
                let { asa, devicename, updatedate } = item
                if (asa > 9000 || asa < 100) return
                if (NEGATIVE_ION_MAPPINGS[devicename]) {
                    tourismName = NEGATIVE_ION_MAPPINGS[devicename].tourismName
                    devicename = NEGATIVE_ION_MAPPINGS[devicename].devicename
                }
                updatedate = formatDateToHourString(updatedate)
                let degree = ''
                if (asa >= 1200) degree = '空气清新'
                else if (asa >= 500) degree = '空气较清新'
                else if (asa >= 100) degree = '空气一般'
                else degree = '空气不够清新'
                this.tableData.push({ asa, devicename, updatedate, degree, tourismName })
            })
        },


        // 3.旅游指数
        async getTourismIndex(dsid) {
            let res = await reqTourismIndex(dsid)
            this.tourismIndexData = res.data
            this.tourismIndexData.collectTime = this.tourismIndexData[0]?.date
                ? solveTime(this.tourismIndexData[0]?.date)
                : '缺'
        },

        // 4.选择,搜索功能
        areaChange() {
            this.spot = ''
            const area = this.area === '雅安' ? '' : this.area
            // mock: 直接从本地景区数据按区县过滤
            this.spotOptions = area
                ? mockAllSpots.data.filter(s => s.county === area)
                : mockAllSpots.data
        },

        spotChange() {
            this.getAllSpots()
            this.search_spot = this.spotOptions.find(item => item.scenicName === this.spot)
            if (this.search_spot) {
                if (this.$refs.mapContainer) {
                    this.$refs.mapContainer.flyTo(this.search_spot.lon, this.search_spot.lat)
                }
                // 同步更新右侧面板数据
                this.select_spot = this.search_spot
                this.getTourismIndex(this.search_spot.dsid)
                this.getweatherCondition(this.search_spot.scenicName)
                this.getweatherForecast(this.search_spot.town)
                this.getSpotIntroduction(this.search_spot.scenicName)
                this.getLandscape24(this.search_spot.scenicName)
            }
        },

        searchSpot() {
            // mock: 直接从本地景区数据按关键字过滤
            const keyword = (this.search || '').trim()
            const results = keyword
                ? mockAllSpots.data.filter(s =>
                    s.scenicName.includes(keyword) || (s.county && s.county.includes(keyword))
                )
                : mockAllSpots.data
            this.search_spot = results[0] || null
            if (this.search_spot) {
                if (this.$refs.mapContainer) {
                    this.$refs.mapContainer.flyTo(this.search_spot.lon, this.search_spot.lat)
                }
                // 同步更新右侧面板数据
                this.select_spot = this.search_spot
                this.getTourismIndex(this.search_spot.dsid)
                this.getweatherCondition(this.search_spot.scenicName)
                this.getweatherForecast(this.search_spot.town)
                this.getSpotIntroduction(this.search_spot.scenicName)
                this.getLandscape24(this.search_spot.scenicName)
            }
        },

        // 5.地图相关 (Delegated to MapContainer)
        handleChangeLevel(level) {
            this.spot_level = level
            this.getSearchSpots()
            this.img_type = ''
            if (this.$refs.mapContainer) {
                this.$refs.mapContainer.flyTo(102.741538, 29.909998, 9)
            }
        },

        handleChangeType(type) {
            this.img_type = type
            this.spot_level = ''
            this.$nextTick(() => {
                if (this.$refs.mapContainer) {
                    this.$refs.mapContainer.getLayer()
                }
            })
        },

        handleMapClick(select_spot) {
            this.select_spot = select_spot
            this.select_spot_id = select_spot.dsid

            // 重新获取各项数据
            this.getTourismIndex(this.select_spot.dsid)
            this.getweatherForecast(this.select_spot.town)
            this.getweatherCondition(this.select_spot.scenicName)
            this.getSpotIntroduction(this.select_spot.scenicName)
            this.getLandscape24(this.select_spot.scenicName)
        },

        getAllSpots() {
            // mock: 直接使用本地景区数据
            this.spot_data = mockAllSpots.data

            this.$nextTick(() => {
                if (this.$refs.mapContainer) {
                    this.$refs.mapContainer.createSpotLayer(this.spot_data)
                }
            })

            this.select_spot = this.spot_data.find(item => item.scenicName === '碧峰峡') || this.spot_data[0]

            // 默认获取碧峰峡数据
            this.getTourismIndex('311803000001')
            this.getSpotIntroduction('碧峰峡')
            this.getLandscape24('碧峰峡')
            this.getweatherCondition('碧峰峡')
            this.getweatherForecast('碧峰峡')

            this.spots_rain_station = []
            this.spots_temp_station = []

            // Mock 雨量数据：各景区差异化降雨量，与图层色阶对应
            const mockRainMap = {
                '碧峰峡':   { rainMinute: 0.3, rain1h: 2.1, rain12h: 8.4,  rain24h: 15.2 },
                '蒙顶山':   { rainMinute: 0.1, rain1h: 1.2, rain12h: 5.6,  rain24h: 10.8 },
                '上里古镇': { rainMinute: 0.0, rain1h: 0.5, rain12h: 2.3,  rain24h: 4.1  },
                '龙苍沟':   { rainMinute: 0.6, rain1h: 4.8, rain12h: 18.5, rain24h: 32.6 },
                '喇叭河':   { rainMinute: 0.4, rain1h: 3.2, rain12h: 12.0, rain24h: 22.4 },
                '神木垒':   { rainMinute: 0.2, rain1h: 1.8, rain12h: 7.2,  rain24h: 13.5 },
                '达瓦更扎': { rainMinute: 0.0, rain1h: 0.3, rain12h: 1.5,  rain24h: 3.2  },
                '轿顶山':   { rainMinute: 0.5, rain1h: 5.6, rain12h: 22.1, rain24h: 41.3 },
                '牛背山':   { rainMinute: 0.1, rain1h: 0.8, rain12h: 3.4,  rain24h: 6.7  },
                '王岗坪':   { rainMinute: 0.3, rain1h: 2.6, rain12h: 10.3, rain24h: 19.8 },
                '周公山':   { rainMinute: 0.2, rain1h: 1.5, rain12h: 6.2,  rain24h: 11.4 },
                '龙门古镇': { rainMinute: 0.0, rain1h: 0.4, rain12h: 1.8,  rain24h: 3.6  },
                '云台山':   { rainMinute: 0.4, rain1h: 3.8, rain12h: 14.6, rain24h: 27.2 },
                '夹金山':   { rainMinute: 0.1, rain1h: 1.0, rain12h: 4.5,  rain24h: 8.9  },
                '硗碛湖':   { rainMinute: 0.0, rain1h: 0.6, rain12h: 2.8,  rain24h: 5.4  },
                '花海果乡': { rainMinute: 0.0, rain1h: 0.2, rain12h: 0.9,  rain24h: 1.8  },
                '汉源湖':   { rainMinute: 0.0, rain1h: 0.1, rain12h: 0.5,  rain24h: 1.1  },
            }

            this.spot_data.forEach(item => {
                // 将 mock 雨量值合并到原始数据（原始数据作为兜底）
                const mockRain = mockRainMap[item.scenicName]
                const mergedRain = mockRain
                    ? Object.assign({}, item.rainLiveWithCoordinate, mockRain)
                    : item.rainLiveWithCoordinate

                let rain = {
                    name: item.scenicName,
                    coords: [item.lon, item.lat],
                    data: mergedRain
                }
                let temp = {
                    name: item.scenicName,
                    coords: [item.lon, item.lat],
                    data: item.temperatureLiveWithCoordinate
                }
                this.spots_rain_station.push(rain)
                this.spots_temp_station.push(temp)
            })
        },

        getSearchSpots() {
            // mock: 直接从本地景区数据按 scenicClass 过滤
            const scenicClass = this.spot_level === 'all' ? '' : this.spot_level
            this.spot_data = scenicClass
                ? mockAllSpots.data.filter(s => s.scenicClass === scenicClass)
                : mockAllSpots.data

            if (this.$refs.mapContainer) {
                this.$refs.mapContainer.createSpotLayer(this.spot_data)
            }
        },

        // 预警滚动（mock）
        warnningScroll() {
            const warnning = (mockGetList.data || []).filter(item => item.status === '0')
            if (warnning.length === 0) {
                this.scrollText = '今日无预警'
                return
            }
            this.scrollText = ''
            warnning.forEach(item => {
                this.scrollText += item.fullName + ', '
            })
        },

        redDot() {
            // mock: 使用 getList mock 数据的 is24hUpdate
            this.redDotFlagYJXH = mockGetList.is24hUpdate || false
            this.redDotFlagYJ = mockGetList.is24hUpdate || false
        },



        // 6.景区简介
        async getSpotIntroduction(name) {
            let res = await reqIntroduction('', name)
            this.spot_introduction = res.data[0]
        },

        // 7.精细化预报
        async getweatherForecast(town) {
            if (this.forecast === '7') {
                // mock: 7天预报数据
                const mockForecast7 = {
                    collecTime: '2026-03-12 08:00:00',
                    date: ['03/12', '03/13', '03/14', '03/15', '03/16', '03/17', '03/18'],
                    weatherDay: ['多云', '阴', '小雨', '中雨', '阴', '多云', '晴'],
                    weatherNight: ['阴', '小雨', '中雨', '小雨', '多云', '晴', '多云'],
                    temperatureHighest: [18, 15, 13, 12, 14, 17, 20],
                    temperatureLowest: [10, 9, 8, 7, 8, 10, 12]
                }
                this.WeatherForecastTable = mockForecast7
                this.WeatherForecastCollecTime = solveTimeHour(mockForecast7.collecTime) || '缺'
            } else if (this.forecast === '24') {
                let res = await req24Forecast(town)
                this.WeatherForecast = res.data
                this.WeatherForecastCollecTime = solveTimeHour(res.data.collecTime) || '缺'
            }
        },

        // 8.气象景观（mock）
        getLandscape24(name) {
            this.landscape24Data = mockLandscape24.data[0]
            if (this.landscape24Data) {
                this.landscape24Data.forecastTime = solveTimeHour(mockLandscape24.forecastTime)
            }
        },
        initBox3Chart() {
            // Triggered by LandscapeForecast component if needed, 
            // but the component handles the chart rendering itself based on props.
            // This might not be needed unless we need to fetch data based on type change.
            // But getLandscape24 fetches all data.
            // LandscapeForecast uses 'landscape' prop (e.g. '日出') to select data to show.
            // So no data fetch is needed here on type change.
        }
    }
}
</script>

<style lang="scss" scoped>
.container {
    width: 100%;
    height: 100%;

    .box {
        padding: 8px 12px;
        width: 100%;
        box-sizing: border-box;
        height: 100%;
        display: flex;
        justify-content: space-between;
        align-items: center;

        .left {
            width: 18%;
            height: 100%;
            display: flex;
            flex-wrap: wrap;
            justify-content: center;
            align-items: center;
            gap: 8px;
            box-sizing: border-box;
        }

        .center {
            width: 64%;
            height: 100%;
            box-sizing: border-box;
        }

        .right {
            width: 18%;
            height: 100%;
            display: flex;
            flex-wrap: wrap;
            justify-content: center;
            align-items: center;
            gap: 8px;
            box-sizing: border-box;
        }
    }
}
</style>
