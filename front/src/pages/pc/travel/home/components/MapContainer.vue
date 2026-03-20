<template>
    <div class="map">
        <div id="map" ref="map">
            <!-- 处理成透明背景后的canvas -->
            <canvas ref="canvas" style="display:none;"></canvas>
            <!-- 地图上雨量气温的标注框 -->
            <div ref="info" class="info" style="display:none;"></div>
            <!-- 地图上气象景观的标注框 -->
            <div ref="landscapeinfo" class="landscapeinfo" style="display:none;"></div>

            <div class="level">
                <svg style="margin-right: 10px;" t="1723874642703" class="icon" viewBox="0 0 1024 1024" version="1.1"
                    xmlns="http://www.w3.org/2000/svg" p-id="5234" width="40" height="40">
                    <path
                        d="M750.545455 337.431273a110.592 110.592 0 0 0 110.545454-110.545455 110.592 110.592 0 0 0-110.545454-110.545454 110.615273 110.615273 0 0 0-110.545455 110.545454 110.126545 110.126545 0 0 0 110.545455 110.545455z"
                        fill="#DCE028" p-id="5235"></path>
                    <path
                        d="M186.042182 814.545455m46.545454 0l558.545455 0q46.545455 0 46.545454 46.545454l0 0q0 46.545455-46.545454 46.545455l-558.545455 0q-46.545455 0-46.545454-46.545455l0 0q0-46.545455 46.545454-46.545454Z"
                        fill="#29CC7E" opacity=".8" p-id="5236"></path>
                    <path
                        d="M630.295273 442.949818l-103.493818 179.2a93.090909 93.090909 0 0 0 80.616727 139.636364h206.987636a93.090909 93.090909 0 0 0 80.616727-139.636364l-103.493818-179.2a93.090909 93.090909 0 0 0-161.233454 0z"
                        fill="#66CC99" opacity=".8" p-id="5237"></path>
                    <path
                        d="M318.836364 293.376l-189.858909 328.843636a93.090909 93.090909 0 0 0 80.616727 139.636364h379.717818a93.090909 93.090909 0 0 0 80.616727-139.636364l-189.858909-328.843636a93.090909 93.090909 0 0 0-161.233454 0z"
                        fill="#29CC7E" opacity=".8" p-id="5238"></path>
                </svg>
                <span @click="changeLevel('5A')" :class="spot_level === '5A' ? 'active' : ''">5A级</span>
                <span @click="changeLevel('4A')" :class="spot_level === '4A' ? 'active' : ''">4A级</span>
                <span @click="changeLevel('3A')" :class="spot_level === '3A' ? 'active' : ''">3A级</span>
                <!-- <span @click="changeLevel('other')" :class="spot_level === 'other' ? 'active' : ''">其他景区</span> -->
                <span @click="changeLevel('all')" :class="spot_level === 'all' ? 'active' : ''">全部</span>
            </div>
            <div class="type">
                <span @click="changeType('yl')" :class="img_type.includes('yl') ? 'active' : ''">
                    <img src="@/assets/travel/rain-active.svg" alt="" v-if="img_type.includes('yl')" />
                    <img src="@/assets/travel/rain1.svg" alt="" v-else />

                    雨量
                    <div class="type_rain" v-show="img_type.includes('yl')">
                        <span @click.stop="changeType('yl-min')"
                            :class="img_type === 'yl-min' ? 'active' : ''">分钟雨量</span>
                        <span @click.stop="changeType('yl-1')" :class="img_type === 'yl-1' ? 'active' : ''">1小时雨量</span>
                        <span @click.stop="changeType('yl-12')"
                            :class="img_type === 'yl-12' ? 'active' : ''">12小时雨量</span>
                        <span @click.stop="changeType('yl-24')"
                            :class="img_type === 'yl-24' ? 'active' : ''">24小时雨量</span>
                    </div>
                </span>

                <span @click="changeType('qw')" :class="img_type === 'qw' ? 'active' : ''">
                    <img src="@/assets/travel/qw-active.svg" alt="" v-if="img_type.includes('qw')" />
                    <img src="@/assets/travel/qw1.svg" alt="" v-else />
                    气温
                    <div class="type_temp" v-show="img_type.includes('qw')">
                        <span @click.stop="changeType('qw-ss')"
                            :class="img_type === 'qw-ss' ? 'active' : ''">实时气温</span>
                        <span @click.stop="changeType('qw-rg')"
                            :class="img_type === 'qw-rg' ? 'active' : ''">日最高气温</span>
                        <span @click.stop="changeType('qw-rd')"
                            :class="img_type === 'qw-rd' ? 'active' : ''">日最低气温</span>
                        <span @click.stop="changeType('qw-24')"
                            :class="img_type === 'qw-24' ? 'active' : ''">24小时变温</span>
                    </div>
                </span>

                <span @click="changeType('qxyj')" :class="img_type === 'qxyj' ? 'active' : ''">
                    <img src="@/assets/travel/qxyj-active.svg" alt="" v-if="img_type === 'qxyj'" />
                    <img src="@/assets/travel/qxyj1.svg" alt="" v-else />
                    <el-badge is-dot class="item" :hidden="!redDotFlagYJ">气象预警</el-badge></span>

                <!-- <span @click="changeType('yjxh')" :class="img_type === 'yjxh' ? 'active' : ''">
                    <img src="@/assets/travel/yjxh-active.svg" alt="" v-if="img_type === 'yjxh'" />
                    <img src="@/assets/travel/yjxh1.svg" alt="" v-else />
                    <el-badge is-dot class="item" :hidden="!redDotFlagYJXH">预警信号</el-badge></span> -->
                <!-- <span @click="changeType('tqld')" :class="img_type === 'tqld' ? 'active' : ''">
                    <img src="@/assets/travel/tqld-active.svg" alt="" v-if="img_type === 'tqld'" />
                    <img src="@/assets/travel/tqld1.svg" alt="" v-else />
                    天气雷达</span> -->
                <span @click="changeType('qxjg')" :class="img_type === 'qxjg' ? 'active' : ''">
                    <img src="@/assets/travel/qxjg-active.svg" alt="" v-if="img_type.includes('qxjg')" />
                    <img src="@/assets/travel/qxjg1.svg" alt="" v-else />
                    气象景观
                    <div class="type_land" v-show="img_type.includes('qxjg')">
                        <span @click.stop="changeType('qxjg-rc')"
                            :class="img_type === 'qxjg-rc' ? 'active' : ''">日出</span>
                        <span @click.stop="changeType('qxjg-rl')"
                            :class="img_type === 'qxjg-rl' ? 'active' : ''">日落</span>
                        <span @click.stop="changeType('qxjg-yh')"
                            :class="img_type === 'qxjg-yh' ? 'active' : ''">云海</span>
                        <span @click.stop="changeType('qxjg-xk')"
                            :class="img_type === 'qxjg-xk' ? 'active' : ''">星空</span>
                        <span @click.stop="changeType('qxjg-xj')"
                            :class="img_type === 'qxjg-xj' ? 'active' : ''">雪景</span>
                    </div>
                </span>
                <!-- <span class="default" @click="changeType('wys')" :class="img_type === 'wys' ? 'active' : ''">
                    无要素</span> -->
            </div>
        </div>
    </div>
</template>

<script>
import 'ol/ol.css'
import { fromLonLat } from 'ol/proj'
import XYZ from 'ol/source/XYZ'
import TileLayer from 'ol/layer/Tile'
import VectorLayer from 'ol/layer/Vector'
import VectorSource from 'ol/source/Vector'
import { Map, View, Feature } from 'ol'
import { Style, Stroke, Fill, Text, Circle } from 'ol/style'
import { Polygon, MultiPolygon, Point } from 'ol/geom'
import { defaults } from 'ol/control'
import { Vector } from 'ol/source.js'
import OlGeomPoint from 'ol/geom/Point'
import OlStyleStyle from 'ol/style/Style'
import OlStyleIcon from 'ol/style/Icon'
import Vectors from 'ol/layer/Vector.js'
import Overlay from 'ol/Overlay.js'
import ImageLayer from 'ol/layer/Image'
import ImageStatic from 'ol/source/ImageStatic'
import Attribution from 'ol/control/Attribution'
import Projection from 'ol/proj/Projection'
import yaan from '../yaan.json'
import { reqLandscape, reqRadarEcho } from '@/api/travel/home.js'
import mockGetList from '@/mock/getList.json'
import { getLabelColor } from '../utils/mapUtils'
import { solveTime } from '../utils/index'
import { LANDSCAPE_COLORS, WARNING_COORDS } from '../config/constants'

export default {
    name: 'MapContainer',
    props: {
        spot_level: {
            type: String,
            default: ''
        },
        img_type: {
            type: String,
            default: ''
        },
        redDotFlagYJ: {
            type: Boolean,
            default: false
        },
        redDotFlagYJXH: {
            type: Boolean,
            default: false
        },
        spots_rain_station: {
            type: Array,
            default: () => []
        },
        spots_temp_station: {
            type: Array,
            default: () => []
        },
        spot_data: {
            type: Array,
            default: () => []
        }
    },
    data() {
        return {
            map: null,
            currentLayer: null,
            currentPoints: null,
            overlays: [],
            areaLayer: null,
            resultImage: null,
            rainLayer: null,
            rainLabelOverlays: [],
            tempLayer: null,
            layerData: [],
            clickArea: '',
            landscapeData: []
        }
    },
    mounted() {
        this.initMap()
        this.addArea(yaan)
        this.spotClick()
        // 鼠标移上地图变手
        this.map.on('pointermove', () => {
            this.map.getTargetElement().style.cursor = 'pointer'
        });
    },
    methods: {
        // 初始化地图
        initMap() {
            this.map = new Map({
                target: 'map',
                controls: defaults({
                    zoom: true
                }).extend([]),
                layers: [
                    new TileLayer(
                        {
                            source: new XYZ({
                                className: 'blueLayer',
                                url:
                                    // 高德
                                    'https://webrd04.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}',
                                // attributions:
                                //     '<img src="https://webapi.amap.com/theme/v2.0/logo@1x.png"> © 2024 AutoNavi - GS(2024)1158号', // 可以在此处添加高德的版权信息

                                tileLoadFunction: function (imageTile, src) {
                                    // 使用滤镜 将白色修改为深色
                                    let img = new Image()
                                    // img.crossOrigin = ''
                                    // 设置图片不从缓存取，从缓存取可能会出现跨域，导致加载失败
                                    img.setAttribute('crossOrigin', 'anonymous')
                                    img.onload = function () {
                                        let canvas = document.createElement('canvas')
                                        let w = img.width
                                        let h = img.height
                                        canvas.width = w
                                        canvas.height = h
                                        let context = canvas.getContext('2d')
                                        context.filter =
                                            'grayscale(100%) invert(100%) sepia(10%) hue-rotate(100deg) saturate(1600%) brightness(80%) contrast(90%)'
                                        context.drawImage(img, 0, 0, w, h, 0, 0, w, h)
                                        imageTile.getImage().src = canvas.toDataURL('image/png')
                                    }
                                    img.src = src
                                }
                            })
                        },
                        { zoomOffset: 1 }
                    )
                ],
                view: new View({
                    center: fromLonLat([102.741538, 29.909998]),
                    zoom: 9,
                    maxZoom: 15,
                    minZoom: 9
                })
            })
            var copyright = new Attribution({
                collapsible: false
            })

            this.map.addControl(copyright)
        },
        // 描边雅安市
        addArea(geo = []) {
            if (geo.length == 0) return false
            let areaFeature = null
            // 设置图层
            this.areaLayer = new VectorLayer({
                source: new VectorSource({
                    features: []
                })
            })
            // 添加图层
            this.map.addLayer(this.areaLayer)
            geo[0].features.forEach(g => {
                let lineData = g
                if (lineData.geometry.type == 'MultiPolygon') {
                    areaFeature = new Feature({
                        geometry: new MultiPolygon(lineData.geometry.coordinates).transform(
                            'EPSG:4326',
                            'EPSG:3857'
                        )
                    })
                } else if (lineData.geometry.type == 'Polygon') {
                    areaFeature = new Feature({
                        geometry: new Polygon(lineData.geometry.coordinates).transform(
                            'EPSG:4326',
                            'EPSG:3857'
                        )
                    })
                }
                areaFeature.setStyle(
                    new Style({
                        fill: new Fill({ color: '#00b07c30' }),
                        stroke: new Stroke({
                            width: 1,
                            color: [255, 255, 255, 1]
                        })
                    })
                )
                this.areaLayer.getSource().addFeatures([areaFeature])
            })
        },
        changeLevel(level) {
            this.$emit('changeLevel', level)
        },
        changeType(type) {
            this.$emit('changeType', type)
        },
        // 标注样式
        createLabelStyle(feature, color) {
            //返回一个样式
            return new OlStyleStyle({
                //图标样式
                image: new OlStyleIcon({
                    anchor: [10, 18], //设置图标偏移
                    scale: 0.6, // 图标缩小显示
                    anchorOrigin: 'top-right', //标注样式的起点位置
                    anchorXUnits: 'pixels', //X方向单位：分数
                    anchorYUnits: 'pixels', //Y方向单位：像素
                    offsetOrigin: 'bottom-left', //偏移起点位置的方向
                    opacity: 0.9, //透明度
                    src: feature.get('img') //图片路径
                }),
                //文本样式
                text: new Text({
                    textAlign: 'center', //对齐方式
                    textBaseline: 'middle', //文本基线
                    font: 'bold 12px 微软雅黑', //字体样式
                    text: feature.get('name'), //文本内容
                    offsetY: -25, // Y轴偏置
                    fill: new Fill({
                        //填充样式
                        color
                    }),

                    backgroundFill: new Fill({
                        // 填充背景
                        color: '#fff'
                    }),

                    padding: [5, 5, 5, 5]
                }),
                // 设置层级
                zIndex: 199
            })
        },
        // 统一渲染景区
        async createSpotLayer(data) {
            // 删除覆盖物
            if (this.currentLayer) this.map.removeLayer(this.currentLayer)
            if (this.currentPoints) this.map.removeLayer(this.currentPoints)
            this.removeAllOverlays()

            const source = new Vector()

            // 预警信号（mock）
            let warnning = (mockGetList.data || []).filter(item => item.status === '0')
            let warnningList = warnning.map(item => item.countyName === '雅安' ? '雨城' : item.countyName)
            warnningList = Array.from(new Set(warnningList))

            data.forEach(item => {
                let marker
                if (warnningList.includes(item.county)) {
                    marker = '预警.gif'
                } else {
                    if (item.scenicClass === '5A') marker = '5A景区.svg'
                    else if (item.scenicClass === '4A') marker = '4A景区.svg'
                    else if (item.scenicClass === '3A') marker = '3A景区.svg'
                    else marker = '其他景区.svg'
                }

                const feature = new Feature({
                    geometry: new OlGeomPoint(fromLonLat([+item.lon, +item.lat])),
                    name: item.scenicName,
                    img: require(`@/assets/travel/${marker}`),
                    type: 'spot',
                    dsid: item.dsid
                })

                feature.setId(item.dsid)
                const color = marker === '预警.gif' ? 'red' : '#000'
                feature.setStyle(this.createLabelStyle(feature, color))
                source.addFeature(feature)
            })

            this.currentLayer = new Vectors({
                source: source,
                zIndex: 999
            })
            this.map.addLayer(this.currentLayer)
        },
        // 点击景点
        spotClick() {
            this.map.on('click', evt => {
                var pixel = this.map.getEventPixel(evt.originalEvent)
                var feature = this.map.forEachFeatureAtPixel(pixel, (feature) => {
                    return feature
                })

                if (feature) {
                    // var coordinates = feature.getGeometry().getCoordinates();
                    // 检查feature的type属性
                    if (feature.get('type') && feature.get('type') === 'spot') {
                        // 更改为你自己生成的marker类型
                        this.clickArea = feature.get('name')
                        // overlay.setPosition(coordinates);
                        // this.map.addOverlay(overlay);

                        // 改变选中的旅游景点
                        let select_spot_id = feature.get('dsid')

                        // 筛选选中的景区
                        let select_spot = this.spot_data.filter(item => {
                            return item.dsid === select_spot_id
                        })[0]

                        // 触发事件给父组件
                        this.$emit('map-click', select_spot);

                        // 1. 聚焦到某经纬度
                        this.map.getView().animate({
                            zoom: 13, // 地图层级
                            center: fromLonLat([select_spot.lon, select_spot.lat]), // 聚焦位置
                            duration: 1000 // 过渡时间
                        })
                    } else if (feature.get('type') === 'warning') {
                        // 预警标注点击：弹出预警原因
                        const alarmName = feature.get('alarmName') || ''
                        const levelName = feature.get('levelName') || ''
                        const countyName = feature.get('countyName') || ''
                        const fullName = feature.get('name') || ''
                        const levelColor = alarmName.includes('红') ? '#FF2020'
                            : alarmName.includes('橙') ? '#FF8C00'
                                : alarmName.includes('黄') ? '#FFD700'
                                    : '#409EFF'
                        this.$message({
                            message: `<span style="font-size:14px;line-height:1.8"><b style="color:${levelColor}">⚠ ${alarmName || levelName}</b><br><span style="color:#B8C5C7">区域：${countyName}</span><br><span style="color:#B8C5C7;font-size:12px">${fullName}</span></span>`,
                            dangerouslyUseHTMLString: true,
                            duration: 4000,
                            customClass: 'warning-popup-msg'
                        })
                    }
                }
            })
        },
        // 图层数据请求
        async getLayer() {
            // 雨量
            if (this.img_type === 'yl-min') {
                // let res = await reqRainLayer('', '', '1h')
                // this.layerData = res.data.data
                this.transparentBack('rain_ya_min')
                this.spotRainLabel(this.spots_rain_station, 'rainMinute')
            }
            if (this.img_type === 'yl-12') {
                // let res = await reqRainLayer('', '', '12h')
                // this.layerData = res.data.data
                this.transparentBack('rain_ya_12h')
                this.spotRainLabel(this.spots_rain_station, 'rain12h')
            }
            if (this.img_type === 'yl-1') {
                // let res = await reqRainLayer('', '', '1h')
                // this.layerData = res.data.data
                this.transparentBack('rain_ya_1h')
                this.spotRainLabel(this.spots_rain_station, 'rain1h')
            }
            if (this.img_type === 'yl-24') {
                // let res = await reqRainLayer('', '', '24h')
                // this.layerData = res.data.data
                this.transparentBack('rain_ya_24h')
                this.spotRainLabel(this.spots_rain_station, 'rain24h')
            }

            // 气温
            if (this.img_type === 'qw-ss') {
                // let res = await reqTempLayer('', '', 'minute')
                // this.layerData = res.data
                // this.TempLayer()
                this.spotTempLabel(this.spots_temp_station, 'dqqw')
            }
            if (this.img_type === 'qw-rg') {
                // let res = await reqTempLayer('', '', 'max')
                // this.layerData = res.data
                // this.TempLayer()
                this.spotTempLabel(this.spots_temp_station, 'dtzg')
            }
            if (this.img_type === 'qw-rd') {
                // let res = await reqTempLayer('', '', 'min')
                // this.layerData = res.data
                // this.TempLayer()
                this.spotTempLabel(this.spots_temp_station, 'dtzd')
            }
            if (this.img_type === 'qw-24') {
                // let res = await reqTempLayer('', '', 'subtract')
                // this.layerData = res.data
                // this.TempLayer()
                this.spotTempLabel(this.spots_temp_station, 'temperatureChange24h')
            }

            // 气象景观
            if (this.img_type === 'qxjg-rc') {
                this.getLandscape('日出')
            }
            if (this.img_type === 'qxjg-rl') {
                this.getLandscape('日落')
            }
            if (this.img_type === 'qxjg-yh') {
                this.getLandscape('云海')
            }
            if (this.img_type === 'qxjg-xk') {
                this.getLandscape('星空')
            }
            if (this.img_type === 'qxjg-xj') {
                this.getLandscape('雪景')
            }

            if (this.img_type === 'yjxh') {
                this.getWarnningList('预警信号')
            }
            if (this.img_type === 'qxyj') {
                this.getWarnningList('预警')
            }

            // 无要素
            if (this.img_type === 'wys') {
                // 删除覆盖物
                this.map.removeLayer(this.currentLayer)
                // 删除点
                this.map.removeLayer(this.currentPoints)
                // 删除框
                this.removeAllOverlays()
            }
        },
        // 雨量分布图
        rainFallLayer() {
            // 移除当前图层
            if (this.currentLayer) {
                this.map.removeLayer(this.currentLayer)
            }
            // 2.叠加图
            // 计算扩展范围
            // const extent = [101.836303, 28.741122, 103.502488, 31.041223];
            const extent = [
                101.83724834208186,
                28.750917474649338,
                103.49246370747355,
                31.041276301224034
            ]

            var projection = new Projection({
                code: 'EPSG:4326',
                extent: extent
            })
            this.currentLayer = new ImageLayer({
                source: new ImageStatic({
                    url: this.resultImage,
                    projection: projection,
                    imageExtent: extent,
                    zoom: 9
                })
            })

            this.map.addLayer(this.currentLayer) // 添加雨量图层
        },

        // 景区降雨标注
        spotRainLabel(data, type) {
            // 删除覆盖物
            this.map.removeLayer(this.currentLayer)
            // 删除点
            this.map.removeLayer(this.currentPoints)
            // 删除框
            this.removeAllOverlays()

            // 添加具体景点雨量标注
            const vectorSource = new VectorSource()

            this.currentPoints = new VectorLayer({
                source: vectorSource
            })
            this.map.addLayer(this.currentPoints)

            data.forEach(station => {
                if (!station.data) {
                    return
                }
                const feature = new Feature({
                    geometry: new Point(fromLonLat(station.coords)),
                    rainfall: station.data[type]
                })

                feature.setStyle(
                    new Style({
                        image: new Circle({
                            radius: 7,
                            fill: new Fill({ color: getLabelColor('rain', station.data[type], this.img_type) }),
                            stroke: new Stroke({ color: 'white', width: 2 })
                        })
                    })
                )

                vectorSource.addFeature(feature)

                // const overlays = [];
                // 创建信息框 overlay
                const overlay = new Overlay({
                    element: this.$refs.info.cloneNode(true),
                    positioning: 'bottom-center',
                    stopEvent: false
                })

                this.map.addOverlay(overlay)

                this.overlays.push(overlay)

                // 设置信息框内容并显示
                // overlay.getElement().innerHTML = '雨量: ' + station.rainfall;
                // overlay.setPosition(fromLonLat(station.coords));
                // overlay.getElement().style.display = 'block';

                overlay.getElement().innerHTML = `<span>${station.name}</span></br><span>${station.data[type]
                    }mm</span>`
                overlay.getElement().style.backgroundColor = getLabelColor('rain', station.data[type], this.img_type)
                overlay.getElement().style.color = 'white'
                overlay.setPosition(fromLonLat(station.coords))
                overlay.getElement().style.display = 'block'
            })
        },
        // 移除框
        removeAllOverlays() {
            this.overlays.forEach(overlay => {
                this.map.removeOverlay(overlay) // 删除每个 overlay
            })
            this.overlays = [] // 清空数组
        },
        // 景区气温标注
        spotTempLabel(data, type) {
            // 删除覆盖物
            this.map.removeLayer(this.currentLayer)
            // 删除点
            this.map.removeLayer(this.currentPoints)
            // 删除框
            this.removeAllOverlays()

            // 添加具体景点气温标注
            const vectorSource = new VectorSource()
            this.currentPoints = new VectorLayer({
                source: vectorSource
            })
            this.map.addLayer(this.currentPoints)

            data.forEach(station => {
                // 没有数据
                if (!station.data) {
                    return
                }
                const feature = new Feature({
                    geometry: new Point(fromLonLat(station.coords)),
                    temp: station.data[type]
                })

                feature.setStyle(
                    new Style({
                        image: new Circle({
                            radius: 7,
                            fill: new Fill({ color: getLabelColor('temp', station.data[type], this.img_type) }),
                            stroke: new Stroke({ color: 'white', width: 2 })
                        })
                    })
                )

                vectorSource.addFeature(feature)

                // 创建信息框 overlay
                const overlay = new Overlay({
                    element: this.$refs.info.cloneNode(true),
                    positioning: 'bottom-center',
                    stopEvent: false
                })

                this.map.addOverlay(overlay)
                this.overlays.push(overlay)

                overlay.getElement().innerHTML = `<span>${station.name}</span></br><span>${station.data[type]
                    }℃</span>`
                overlay.getElement().style.backgroundColor = getLabelColor('temp', station.data[type], this.img_type)
                overlay.getElement().style.color = 'white'
                overlay.setPosition(fromLonLat(station.coords))
                overlay.getElement().style.display = 'block'
            })
        },

        // 雷达图
        async getRadarEcho() {
            await reqRadarEcho()
            // console.log('雷达图', res)
        },
        // 预警（mock）
        getWarnningList() {
            // mock: 直接使用本地预警数据
            let warnning = (mockGetList.data || []).filter(item => item.status === '0')

            if (warnning.length === 0) {
                this.$message.error('暂无数据')
            }

            // warnningList 用于 createSpotLayer 中判断景区是否有预警
            let warnningList = warnning.map(item => item.countyName === '雅安' ? '雨城' : item.countyName)
            warnningList = Array.from(new Set(warnningList))
            this._warnningList = warnningList

            let data = []

            warnning.forEach(item => {
                const coords = WARNING_COORDS[item.countyName]
                if (!coords) return
                let obj = {
                    coords,
                    icon: item.picRelaUrl[0]?.picUrl,
                    id: item.id,
                    actionName: item.actionName,
                    alarmName: item.alarmName,
                    countyName: item.countyName,
                    fullName: item.fullName,
                    levelName: item.levelName
                }
                data.push(obj)
            })

            // console.log('预警', data)
            this.spotWarnningLabel(data)
        },

        // 预警标注样式
        createWarnningLabelStyle(feature) {
            //返回一个样式
            return new OlStyleStyle({
                //图标样式
                image: new OlStyleIcon({
                    scale: 0.2, // 图标缩小显示
                    anchorOrigin: 'top-right', //标注样式的起点位置
                    anchorXUnits: 'pixels', //X方向单位：分数
                    anchorYUnits: 'pixels', //Y方向单位：像素
                    offsetOrigin: 'bottom-left', //偏移起点位置的方向
                    opacity: 0.9, //透明度
                    src: feature.get('img') //图片路径
                }),
                //文本样式
                text: new Text({
                    textAlign: 'center', //对齐方式
                    textBaseline: 'middle', //文本基线
                    font: 'normal 12px 微软雅黑', //字体样式
                    text: feature.get('name'), //文本内容
                    offsetX: 75, // X轴偏置
                    offsetY: 20, // Y轴偏置
                    fill: new Fill({
                        //填充样式
                        color: '#000'
                    }),
                    backgroundFill: new Fill({
                        // 填充背景
                        color: 'white'
                    }),

                    padding: [2, 5, 2, 5]
                }),
                // 设置层级
                zIndex: 199
            })
        },
        // 检查图片是否有效的函数
        checkImage(url) {
            return new Promise(resolve => {
                const img = new Image()
                img.src = url

                img.onload = () => resolve(true) // 图片加载成功
                img.onerror = () => resolve(false) // 图片加载失败
            })
        },
        // 异步渲染feature

        // 预警信号标注
        spotWarnningLabel(data) {
            // 删除覆盖物
            this.map.removeLayer(this.currentLayer)
            // 删除点
            this.map.removeLayer(this.currentPoints)
            // 删除框
            this.removeAllOverlays()
            const source = new Vector() // 初始化矢量数据源

            data.forEach(async item => {
                const defaultIcon = require('@/assets/travel/warnning.svg') // 定义默认图片路径
                let iconValid = await this.checkImage(item.icon) // 修复：使用 this.checkImage
                // console.log(iconValid)
                const feature = new Feature({
                    geometry: new OlGeomPoint(fromLonLat(item.coords)),
                    name: item.fullName,
                    img: iconValid ? item.icon : defaultIcon, // 根据验证结果选择图片
                    type: 'warning',
                    id: item.id,
                    alarmName: item.alarmName || '',
                    levelName: item.levelName || '',
                    actionName: item.actionName || '',
                    countyName: item.countyName || ''
                })
                feature.setId(item.id)
                feature.setStyle(this.createWarnningLabelStyle(feature))

                source.addFeature(feature) // 将标签要素添加至矢量数据源
            })
            this.currentLayer = new Vectors({
                // 创建矢量图层
                source: source,
                zIndex: 999
            })

            this.map.addLayer(this.currentLayer) // 将矢量图层添加至地图
        },
        // 图片底透明处理
        transparentBack(type) {
            const img = new Image()
            img.crossOrigin = 'Anonymous' // 允许跨域
            img.src = `http://small.yaqxj.com.cn/yaqx/travel_pic/${type}.png`

            img.onload = () => {
                const canvas = this.$refs.canvas
                const ctx = canvas.getContext('2d', { willReadFrequently: true })

                // 设置 Canvas 尺寸与图片相同
                canvas.width = img.width
                canvas.height = img.height

                // 将图像绘制到 Canvas 中
                ctx.drawImage(img, 0, 0)
                const imageData = ctx.getImageData(0, 0, canvas.width, canvas.height)
                const data = imageData.data

                // 遍历像素数据，将白色变为透明
                for (let i = 0; i < data.length; i += 4) {
                    const r = data[i] // 红色
                    const g = data[i + 1] // 绿色
                    const b = data[i + 2] // 蓝色

                    // 判断白色区域
                    if (r > 200 && g > 200 && b > 200) {
                        data[i + 3] = 0 // 设置 alpha 值为 0，代表透明
                    }
                }

                // 把处理过的图像数据放回 Canvas
                ctx.putImageData(imageData, 0, 0)

                // 输出为数据 URL
                this.resultImage = canvas.toDataURL('image/png')

                this.rainFallLayer()
            }

            img.onerror = () => {
                this.$message.error('无法加载图像，请检查图片地址是否正确')
            }
        },
        // 获取气象景观数据
        async getLandscape(type) {
            let res = await reqLandscape({
                jsid: '', //景区编号
                begin: '', //开始时间
                end: '', //结束时间
                label: '', //景区名称
                type //景观类型
            })
            this.landscapeData = res.list
            // console.log('气象景观', this.landscapeData)
            this.landScapeLabel(this.landscapeData, type)
        },

        // 气象景观标注
        landScapeLabel(data, type) {
            const color = LANDSCAPE_COLORS[type] || '#000'
            // 删除覆盖物
            this.map.removeLayer(this.currentLayer)
            // 删除点
            this.map.removeLayer(this.currentPoints)
            // 删除框
            this.removeAllOverlays()
            // 添加具体景点气象景观标注
            const vectorSource = new VectorSource()
            this.currentPoints = new VectorLayer({
                source: vectorSource
            })
            this.map.addLayer(this.currentPoints)

            data.forEach(item => {
                // 没有数据
                // if(!item){
                //     return
                // }
                const feature = new Feature({
                    geometry: new Point(fromLonLat([item.lon, item.lat])),
                    jsid: item.jsid
                })

                feature.setStyle(
                    new Style({
                        image: new Circle({
                            radius: 7,
                            fill: new Fill({ color: color }),
                            stroke: new Stroke({ color: 'white', width: 2 })
                        })
                    })
                )

                vectorSource.addFeature(feature)

                // 创建信息框 overlay
                const overlay = new Overlay({
                    element: this.$refs.landscapeinfo.cloneNode(true),
                    positioning: 'bottom-center',
                    stopEvent: false
                })

                this.map.addOverlay(overlay)
                this.overlays.push(overlay)

                overlay.getElement().innerHTML = `
                <div style="background-image:url(${require(`@/assets/travel/${type}.png`)});    background-size: cover;
    background-repeat: no-repeat;width:100%;height:100%;position:absolute;top:0;left:0;opacity:0.8;z-index:-1">
                </div>
<span style="font-size: 15px;z-index:999">${item.scenicName}${type}</span>
<table style="z-index:999">
    <thead>
        <tr>
            <th>时间</th>
            <th>出现概率</th>
        </tr>
        <tr>
        <td>${solveTime(item.dateList[0])}</td>
        <td>${item.percentList[0].percent1}%</td>
        </tr>
        <tr>
        <td>${solveTime(item.dateList[1])}</td>
        <td>${item.percentList[0].percent2}%</td>
        </tr>
        <tr>
        <td>${solveTime(item.dateList[2])}</td>
        <td>${item.percentList[0].percent3}%</td>
        </tr>
    </thead>
    <tbody>

    </tbody>
</table> `

                // overlay.getElement().style.backgroundColor = color
                // overlay.getElement().style.backgroundImage = `url(${require(`@/assets/travel/${type}.png`)})`;
                overlay.getElement().style.color = 'white'
                overlay.setPosition(fromLonLat([item.lon, item.lat]))
                overlay.getElement().style.display = 'block'
            })
        },
        // Expose method to fly to a location
        flyTo(lon, lat, zoom = 13) {
            this.map.getView().animate({
                zoom: zoom,
                center: fromLonLat([lon, lat]),
                duration: 1000
            })
        }
    }
}
</script>

<style lang="scss" scoped>
::v-deep .ol-attribution,
.ol-unselectable,
.ol-control,
.ol-uncollapsible {
    position: absolute;
    left: 0;
    bottom: 0;
    width: 300px;
    justify-content: left;
}

.map {
    width: 100%;
    height: 92%;

    #map {
        width: 100%;
        height: 100%;
        position: relative;
        filter: filedrop(NaN) hue-rotate(91deg) invert(0.9) brightness(0.8) saturate(1.5) sepia(0.39) grayscale(1) contrast(3);

        // #popup-content {
        //     div {
        //         width: 200px;
        //         height: 100px;
        //         // background-color: rgba($color: #050b32, $alpha: 0.8);
        //         background-color: white;
        //         box-shadow: rgba(255, 255, 255, 0.1) 0px 1px 1px 0px inset, rgba(50, 50, 93, 0.25) 0px 50px 100px -20px, rgba(0, 0, 0, 0.3) 0px 30px 60px -30px;
        //         border-radius: 5px;

        //     }
        // }

        .level {
            display: flex;
            justify-content: space-around;
            align-items: center;
            background-color: #0e1110;
            width: 350px;
            height: 50px;
            position: absolute;
            top: 5px;
            right: 5px;
            z-index: 999;
            border-radius: 10px;
            box-shadow: rgba(243, 243, 243, 0.05) 5px 5px 20px;
            box-sizing: border-box;

            span {
                width: 22%;
                height: 90%;
                display: flex;
                justify-content: center;
                align-items: center;
                cursor: pointer;
                font-size: 12px;
                font-weight: bold;
                color: white;

                &.active {
                    border-radius: 10px;
                    color: #46a95f;
                    box-shadow: rgba(60, 64, 67, 0.3) 0px 1px 2px 0px,
                        rgba(60, 64, 67, 0.15) 0px 2px 6px 2px;
                }
            }
        }

        .type {
            display: flex;
            flex-wrap: wrap;
            justify-content: space-around;
            align-items: center;
            background-color: #0e1110;
            width: 100px;
            height: 250px;
            position: absolute;
            bottom: 5px;
            right: 5px;
            z-index: 999;
            border-radius: 10px;
            box-shadow: rgba(243, 243, 243, 0.05) 5px 5px 20px;
            box-sizing: border-box;

            span {
                width: 95%;
                height: 14%;
                display: flex;
                justify-content: flex-start;
                align-items: center;
                cursor: pointer;
                font-size: 12px;
                font-weight: bold;
                position: relative;
                color: white;

                &.active {
                    border-radius: 10px;
                    color: #46a95f;
                    box-shadow: rgba(60, 64, 67, 0.3) 0px 1px 2px 0px,
                        rgba(60, 64, 67, 0.15) 0px 2px 6px 2px;
                }

                img {
                    width: 25px;
                    height: 25px;
                    margin: 0 5px;
                }

                .type_rain {
                    position: absolute;
                    left: -85px;
                    top: 0;
                    display: flex;
                    flex-wrap: wrap;
                    justify-content: space-around;
                    align-items: center;
                    background-color: #0e1110;
                    width: 80px;
                    height: 150px;
                    z-index: 999;
                    border-radius: 10px;
                    box-shadow: rgba(243, 243, 243, 0.05) 5px 5px 20px;
                    box-sizing: border-box;

                    span {
                        width: 95%;
                        height: 24%;
                        display: flex;
                        justify-content: center;
                        align-items: center;
                        cursor: pointer;
                        font-size: 12px;
                        font-weight: bold;
                        color: white;

                        &.active {
                            border-radius: 10px;
                            color: #46a95f;
                            box-shadow: rgba(60, 64, 67, 0.3) 0px 1px 2px 0px,
                                rgba(60, 64, 67, 0.15) 0px 2px 6px 2px;
                        }
                    }
                }

                .type_temp {
                    position: absolute;
                    left: -85px;
                    top: 0;
                    display: flex;
                    flex-wrap: wrap;
                    justify-content: space-around;
                    align-items: center;
                    background-color: #0e1110;
                    width: 80px;
                    height: 150px;
                    z-index: 999;
                    border-radius: 10px;
                    box-shadow: rgba(243, 243, 243, 0.05) 5px 5px 20px;
                    box-sizing: border-box;

                    span {
                        width: 95%;
                        height: 24%;
                        display: flex;
                        justify-content: center;
                        align-items: center;
                        cursor: pointer;
                        font-size: 12px;
                        font-weight: bold;
                        color: white;

                        &.active {
                            border-radius: 10px;
                            color: #46a95f;
                            box-shadow: rgba(60, 64, 67, 0.3) 0px 1px 2px 0px,
                                rgba(60, 64, 67, 0.15) 0px 2px 6px 2px;
                        }
                    }
                }

                .type_land {
                    position: absolute;
                    left: -85px;
                    top: -130px;
                    display: flex;
                    flex-wrap: wrap;
                    justify-content: space-around;
                    align-items: center;
                    background-color: #0e1110;
                    width: 80px;
                    height: 180px;
                    z-index: 999;
                    border-radius: 10px;
                    box-shadow: rgba(243, 243, 243, 0.05) 5px 5px 20px;
                    box-sizing: border-box;

                    span {
                        width: 95%;
                        height: 20%;
                        display: flex;
                        justify-content: center;
                        align-items: center;
                        cursor: pointer;
                        font-size: 12px;
                        font-weight: bold;
                        color: white;

                        &.active {
                            border-radius: 10px;
                            color: #46a95f;
                            box-shadow: rgba(60, 64, 67, 0.3) 0px 1px 2px 0px,
                                rgba(60, 64, 67, 0.15) 0px 2px 6px 2px;
                        }
                    }
                }
            }

            .default {
                width: 95%;
                height: 14%;
                display: flex;
                justify-content: center;
                align-items: center;
                cursor: pointer;
                font-size: 12px;
                font-weight: bold;
                position: relative;
                color: white;

                &.active {
                    border-radius: 10px;
                    color: #46a95f;
                    box-shadow: rgba(60, 64, 67, 0.3) 0px 1px 2px 0px,
                        rgba(60, 64, 67, 0.15) 0px 2px 6px 2px;
                }
            }
        }
    }
}

.info {
    width: 70px;
    height: 50px;
    /* 背景颜色 */
    border: none;
    border-radius: 5px;
    text-align: center;
    line-height: 25px;
    box-sizing: border-box;
    /* 内边距 */
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
    font-size: 13px;
    /* 字体大小 */
    white-space: nowrap;
    transform: translate(0, 68px);
}

.info::after {
    content: '';
    position: absolute;
    bottom: 100%;
    left: 50%;
    margin-left: -5px;
    border-width: 5px;
    border-style: solid;
    border-color: transparent transparent #fff transparent;
}

.landscapeinfo {
    position: relative;
    text-align: center;
    line-height: 20px;
    width: auto;
    height: auto;
    /* 背景颜色 */
    border: none;
    border-radius: 5px;
    display: flex;
    justify-content: center;
    align-items: center;
    box-sizing: border-box;
    /* 内边距 */
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
    font-size: 14px;
    /* 字体大小 */
    white-space: nowrap;
    transform: translate(2px, 120px);
    // background-image: url('@/assets/travel/日落.jpg');
    background-size: cover;
    background-repeat: no-repeat;
}

.landscapeinfo::after {
    content: '';
    position: absolute;
    bottom: 100%;
    left: 50%;
    margin-left: -5px;
    border-width: 5px;
    border-style: solid;
    border-color: transparent transparent #fff transparent;
}
</style>
