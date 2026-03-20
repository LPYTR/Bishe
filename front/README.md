# 雅安市文旅气象监管系统 — 前端项目文档

> 基于 Vue 2 + Vue CLI (Webpack) 构建的旅游安全辅助 Web 平台，集成 OpenLayers 地图、ECharts 图表、气象实况/预报、地质灾害点标注与智能行程规划，服务于雅安市文化旅游气象安全监管场景。

---

## 目录

1. [项目概述](#1-项目概述)
2. [技术栈](#2-技术栈)
3. [目录结构](#3-目录结构)
4. [路由与权限](#4-路由与权限)
5. [页面模块说明](#5-页面模块说明)
6. [首页子组件说明](#6-首页子组件说明)
7. [Mock 数据](#7-mock-数据)
8. [API 接口层](#8-api-接口层)
9. [工具函数](#9-工具函数)
10. [快速启动](#10-快速启动)
11. [构建与部署](#11-构建与部署)

---

## 1. 项目概述

核心功能：

- 基于 **OpenLayers** 的景区地图，支持按景区等级（3A/4A/5A/全部）筛选，叠加雨量、气温、气象预警、气象景观等图层
- 实时气象实况（降雨量、气温、风向风速）与精细化预报（24小时 / 7天）
- 负氧离子监测数据，含空气清新程度评级
- 气象景观预报（日出、日落、云海、星空、雪景）概率图表
- 地质灾害隐患点标注（滑坡、泥石流、崩塌，含风险等级）
- 气象预警 / 熔断预警展示与管理（气象预警产品、靶向预警、闭环管理、灾害预警）
- 智能行程规划：贪心 TSP 算法，综合天气评分、预警风险与距离，生成多日路线并可视化
- 登录鉴权，区分管理员（admin）与游客（guest），支持 Token 自动刷新
- 预警滚动公告、旅游指数可视化

覆盖区域：雅安市雨城区、名山区、荥经县、汉源县、石棉县、天全县、芦山县、宝兴县、经开区。

---

## 2. 技术栈

| 类别 | 技术 / 库 | 版本 |
|------|----------|------|
| 框架 | Vue 2 (Options API) | ^2.6.14 |
| 构建工具 | Vue CLI / Webpack 5 | ~5.0.0 |
| 路由 | Vue Router | ^3.5.1 |
| UI 组件库 | Element UI | ^2.15.14 |
| 地图 SDK | OpenLayers (ol) | ^10.1.0 |
| 图表 | ECharts | ^5.5.1 |
| 图表（补充）| Chart.js / @jiaminghi/charts | — |
| HTTP 请求 | Axios | ^1.7.2 |
| 样式 | SCSS | sass ^1.79.0 |
| 时间处理 | Moment.js | ^2.30.1 |
| 视频流 | flv.js | ^1.6.2 |
| 加密 | JSEncrypt | ^3.3.2 |
| Cookie | js-cookie | ^3.0.5 |
| Mock 数据 | 本地 JSON 文件 | — |

> 后端接口 baseURL：`https://small.yaqxj.com.cn/yaqxfw/`

---

## 3. 目录结构

```
front/src/
├── api/
│   ├── travel/home.js          # 首页接口（实况、预报、景区、预警、景观等）
│   ├── travel/plan.js          # 行程规划接口
│   ├── user/request.js         # 用户接口（含鉴权）
│   └── weather/request.js
├── assets/travel/              # 图标、背景图、marker SVG
├── components/
│   ├── landscape.vue
│   └── travel-warnings/        # closedLoop / disasterWarn / targeted / weatherWarn
├── mock/
│   ├── disasterPoints.json     # 地质灾害隐患点（10条）
│   ├── getAllScenicSpot.json    # 全部景区数据
│   ├── getList.json            # 预警列表
│   ├── getPercent.json         # 气象景观概率
│   └── LandscapeProbabilityForecast24h.json
├── pages/pc/
│   ├── login/index.vue
│   └── travel/
│       ├── index.vue           # 平台布局入口（导航栏）
│       ├── home/
│       │   ├── index.vue       # 首页主组件
│       │   ├── components/     # 9个子组件（见第6节）
│       │   ├── config/constants.js
│       │   ├── utils/index.js  # 时间/风向格式化
│       │   ├── utils/mapUtils.js
│       │   └── yaan.json       # 雅安行政区划边界 GeoJSON
│       ├── plan/
│       │   ├── index.vue
│       │   └── utils/algorithm.js  # TSP 贪心算法
│       ├── forecast/index.vue  # 天气预报产品（仅 admin）
│       ├── warning/index.vue   # 熔断预警管理（仅 admin）
│       ├── monitor/            # 气象监测子面板
│       └── user/               # 基础信息管理（仅 admin）
├── router/routes.js
├── utils/auth.js               # JWT Token 管理
├── utils/request.js            # Axios 封装
└── permission.js               # 全局路由守卫
```

---

## 4. 路由与权限

### 4.1 路由表

| 路径 | 组件 | 权限 |
|------|------|------|
| `/login` | `login/index.vue` | 公开 |
| `/travel/home` | `home/index.vue` | 所有登录用户 |
| `/travel/monitor` | `plan/index.vue` | 所有登录用户 |
| `/travel/forecast` | `forecast/index.vue` | **仅 admin** |
| `/travel/warning` | `warning/index.vue` | **仅 admin** |
| `/travel/baseuser` | `user/index.vue` | **仅 admin** |
| `/travel/baseuser/disaster_manage` | `Geological_disaster.vue` | **仅 admin** |
| `/travel/baseuser/warning_manage` | `warning_manage.vue` | **仅 admin** |

> **注意**：路由 `/travel/monitor` 实际挂载的是 `plan/index.vue`（行程规划），路径名称与功能不一致。

### 4.2 路由守卫（`permission.js`）

1. 访问 `/login`：已登录则跳转首页，否则放行
2. 未登录：强制跳转 `/login`
3. `guest` 访问 admin 专属路由：跳回 `/travel/home`

### 4.3 认证工具（`utils/auth.js`）

双 Token 机制（模拟 JWT）：accessToken 有效期 15 分钟，refreshToken 有效期 7 天。

| 函数 | 说明 |
|------|------|
| `saveAuth(role, username)` | 生成并存储 access / refresh token |
| `getAccessToken()` | 获取有效 token，过期自动用 refreshToken 刷新 |
| `isAuthenticated()` | 判断是否持有有效 token |
| `getRole()` | 获取角色（`admin` / `guest`）|
| `getUsername()` | 获取用户名 |
| `clearAuth()` | 清除所有认证信息（登出）|

---

## 5. 页面模块说明

### 5.1 登录页（`login/index.vue`）

- 左侧品牌宣传面板：系统名称、功能特性卡片、标语
- 右侧登录卡片：账号/密码输入（含密码显示切换）、错误提示、登录/游客访问按钮
- 登录成功调用 `saveAuth` 存储 Token，跳转 `/travel/home`
- 游客以 `guest` 角色进入，管理员专属功能不可见

### 5.2 旅游首页（`home/index.vue`）

三栏布局（左 18% / 中 64% / 右 18%）：

| 区域 | 组件 |
|------|------|
| 左侧 | WeatherCondition、NegativeOxygenIon、TourismForecast |
| 中央 | WarningScroll、SearchBox、MapContainer |
| 右侧 | SpotIntroduction、RefinedForecast、LandscapeForecast |

关键数据流：挂载时并发初始化 → 默认选中碧峰峡 → 点击地图 Marker 或 SearchBox 操作 → 更新全部面板；景区等级筛选/图层切换 → 通过 `$refs.mapContainer` 方法刷新地图。

### 5.3 智能行程规划页（`plan/index.vue`）

| 区域 | 内容 |
|------|------|
| 左侧面板 | 出发地、目标景区多选、旅行日期、回避预警/灾害选项、生成行程按钮、按天行程卡片 |
| 右侧地图 | 景区点/灾害点/规划路线；悬停高亮，点击弹出 popup |

行程生成流程：拉取景区与预警 → 计算天气/预警评分 → 可选过滤灾害点附近景区 → `greedyTSP` 排序 → `assignSpotsToDays` 分天 → 地图绘制路线。

### 5.4 天气预报页（`forecast/index.vue`）— 仅 admin

左侧菜单切换四类产品（天气预报/精细化预报/气候趋势/气象景观三天预报），右侧表格支持日期查询，可获取 PDF 详情。

### 5.5 熔断预警页（`warning/index.vue`）— 仅 admin

| 菜单项 | 组件 | 说明 |
|--------|------|------|
| 气象风险预警产品 | `weatherWarn.vue` | 气象预警信息列表 |
| 精准靶向雨量预警 | `targeted.vue` | 靶向发布的雨量预警 |
| 文旅预警闭环管理 | `closedLoop.vue` | 预警发布—处置—反馈闭环 |
| 气象灾害预警产品 | `disasterWarn.vue` | 地质灾害预警产品 |

### 5.6 基础信息管理页（`user/`）— 仅 admin

顶部下拉菜单切换子模块；`Geological_disaster.vue` 管理地质灾害隐患点增删改查；`warning_manage.vue` 管理预警回执。

---

## 6. 首页子组件说明

### 6.1 MapContainer（地图核心组件）

**初始化：** 高德 XYZ 瓦片底图，中心 `[102.9199, 29.9884]`，zoom 9，绘制雅安行政边界。

**图层体系：**

| 图层 | 内容 | zIndex |
|------|------|--------|
| 底图 | 高德街道图 | 1 |
| 景区标记层 | 按等级图标（3A/4A/5A/其他）| 10 |
| 灾害隐患点层 | 圆点 + 文字标注 | 9 |
| 气象预警层 | 预警图标 | 8 |
| 雨量/气温标注层 | 站点数值标签 | 7 |
| 气象景观标注层 | 景观概率标签 | 6 |

**`img_type` 取值：**

| 值 | 说明 |
|----|------|
| `yl-min/1/12/24` | 分钟/1h/12h/24h 雨量标注 |
| `qw-ss/rg/rd/24` | 实时/日高/日低/24h变温 气温标注 |
| `qxyj` | 气象预警图标 |
| `qxjg-rc/rl/yh/xk/xj` | 日出/日落/云海/星空/雪景 景观概率 |

**供父组件调用的方法：**

| 方法 | 说明 |
|------|------|
| `flyTo(lon, lat, zoom?)` | 飞行定位到指定坐标 |
| `createSpotLayer(spotData)` | 重新渲染景区标记图层 |
| `getLayer()` | 根据 `img_type` 刷新叠加图层 |

**emit 事件：** `map-click`（点击 Marker，返回 spotData）、`changeLevel`（等级筛选）、`changeType`（图层切换）

### 6.2 SearchBox

三段式搜索栏：区县下拉 → 景区名称下拉 → 关键字输入。通过 `.sync` 双向绑定，emit `areaChange` / `spotChange` / `searchSpot` 触发父组件定位逻辑。

### 6.3 SpotIntroduction

展示景区图片与文字简介，点击「more」弹出 `el-dialog` 查看完整内容。Props：`select_spot`、`spot_introduction`（`{ url, content }`）、`visible`（`.sync`）。

### 6.4 WeatherCondition

展示景区气象实况：降雨量、气温、风向、风速。

### 6.5 NegativeOxygenIon

表格展示各监测站负氧离子浓度（asa 值）、更新时间、空气质量评级（空气清新 / 较清新 / 一般 / 不够清新）。

### 6.6 TourismForecast

展示景区旅游指数预报（舒适度、穿衣、紫外线等），数据来自 `reqTourismIndex(dsid)`。

### 6.7 RefinedForecast

精细化天气预报，支持 24小时折线图和 7天表格两种视图，通过 `forecast` prop（`'24'` / `'7'`）切换。

### 6.8 LandscapeForecast

气象景观预报，显示日出、日落、云海、星空、雪景五类景观的出现概率（`percent1/2/3` 对应未来三天），通过 `landscape` prop 切换展示类型。

### 6.9 WarningScroll

横向滚动公告栏，展示当日有效预警名称。数据来自 `mock/getList.json`，过滤 `status === '0'` 的条目。

---

## 7. Mock 数据

所有 Mock 文件位于 `src/mock/`，在真实接口未就绪时直接 `import` 使用。

| 文件 | 说明 |
|------|------|
| `disasterPoints.json` | 地质灾害隐患点 10 条，字段：`id/name/lon/lat/county/clazz/level` |
| `getAllScenicSpot.json` | 全部景区列表，字段含 `dsid/scenicName/scenicClass/county/town/lon/lat/wsId/rainLiveWithCoordinate/temperatureLiveWithCoordinate` |
| `getPercent.json` | 6个景区的气象景观概率，每条含 `percentList`（5种景观 × 3天，字段 `percent1/2/3`）|
| `getList.json` | 预警列表，字段含 `status`（`'0'` 有效）、`fullName`、`is24hUpdate`（首页红点）|
| `LandscapeProbabilityForecast24h.json` | 24h景观预报，含 `forecastTime` 与 `data` 数组（逐小时各景观概率）|

---

## 8. API 接口层

### 8.1 Axios 封装（`utils/request.js`）

baseURL：`https://small.yaqxj.com.cn/yaqxfw/`

响应拦截器自动剥离一层，调用方拿到 `{ code, msg, data }` 结构。

### 8.2 首页接口（`api/travel/home.js`）

| 函数 | 方法 | 路径 | 说明 |
|------|------|------|------|
| `reqRainLayer` | GET | `/weatherfacts/rainLiveGis` | 雨量图层 |
| `reqTempLayer` | GET | `/weatherfacts/temperatureLiveGis` | 气温图层 |
| `reqWeatherCondition` | GET | `/travel/getActualTravelData` | 气象实况 |
| `reqRadarEcho` | GET | `/weatherfacts/weatherRadarPic` | 雷达回波 |
| `req24Forecast` | GET | `/weatherforecast/weatherforecast24H` | 24小时预报 |
| `req7Forecast` | GET | `/weatherforecast/weatherforecast7Days` | 7天预报 |
| `reqAllSpots` | GET | `/travel/getAllScenicSpot` | 所有景区 |
| `reqSearchSpots` | POST | `/travel/search` | 条件查询景区 |
| `reqLandscape` | POST | `/travel/getPercent` | 气象景观概率 |
| `reqLandscape24` | GET | `/travel/LandscapeProbabilityForecast24h` | 24h景观预报 |
| `reqIntroduction` | GET | `/travel/introductionOfScenicSpot` | 景区简介 |
| `reqWarningList` | GET | `/alarmList/getList` | 预警列表 |
| `reqWarningIcon` | GET | `/picRelaUrl/getAlarmPicUrl` | 预警图标 |
| `reqTourismIndex` | GET | `/travel/getScenicSpotIndex` | 旅游指数 |
| `reqMonitor` | GET | `/travel/videoMonitoring` | 景区视频监控 |
| `reqSetViews` | GET | `/accessInfo/setAccessInfo` | 记录访问量 |
| `reqGetViews` | GET | `/accessInfo/getAccessNum` | 获取访问量 |

### 8.3 行程规划接口（`api/travel/plan.js`）

| 函数 | 方法 | 路径 | 说明 |
|------|------|------|------|
| `reqAllSpots` | GET | `/travel/getAllScenicSpot` | 复用 home.js |
| `reqDisasterPoints` | GET | `/newDisasterPoint/list` | 地质灾害隐患点（需鉴权）|
| `reqAlarmList` | GET | `/alarmList/getAlarmList` | 气象预警列表 |
| `req7Forecast` | GET | `/weatherforecast/weatherforecast7Days` | 7天预报 |

---

## 9. 工具函数

### `utils/auth.js`

见第 4.3 节。

### `home/utils/index.js`

| 函数 | 说明 |
|------|------|
| `solveTime(timeStr)` | 格式化为 `MM-DD HH:mm` |
| `solveTimeHour(timeStr)` | 格式化为 `HH:mm` |
| `solveWindDirection(degree)` | 风向角度转文字 |
| `formatDateToHourString(dateStr)` | 日期格式化为含小时字符串 |

### `home/utils/mapUtils.js`

| 函数 | 说明 |
|------|------|
| `getLabelColor(value, type)` | 雨量/气温数值 → 颜色 |
| `checkImage(url)` | 检测图片 URL 是否可访问（Promise）|

### `plan/utils/algorithm.js`

| 函数 | 说明 |
|------|------|
| `getWeatherScore(desc)` | 天气描述 → 评分（晴 100，暴雨 10）|
| `getAlarmScore(level)` | 预警等级 → 安全评分（红色 5，蓝色 70，无 100）|
| `calcDistance(lon1,lat1,lon2,lat2)` | Haversine 公式计算距离（km）|
| `greedyTSP(spots, startCoord, weights)` | 贪心 TSP，返回排序后景区数组 |
| `assignSpotsToDays(spots, days, startDate)` | 按天分配景区，返回 `[{day, date, spots}]` |

默认权重：`{ weather: 0.5, distance: 0.3, alarm: 0.2 }`

---

## 10. 快速启动

**前置要求：** Node.js >= 16，npm >= 8

```bash
# 安装依赖
cd front
npm install

# 启动开发服务器（自动打开 http://localhost:8080）
npm run serve
```

**测试账号：**

| 角色 | 方式 |
|------|------|
| 管理员 | 联系后端获取 admin 账号密码 |
| 游客 | 点击登录页「游客访问」按钮，无需账号 |

> 游客可访问首页和行程规划页；天气预报、熔断预警、基础信息管理等管理员专属页面不可见。

---

## 11. 构建与部署

```bash
npm run build
# 产物输出至 dist/，静态资源在 dist/static/
```

**关键配置（`vue.config.js`）：**

```js
module.exports = {
    publicPath: './',           // 相对路径，支持非根目录部署
    outputDir: 'dist',
    assetsDir: 'static',
    lintOnSave: process.env.NODE_ENV === 'development',
    productionSourceMap: false,
    devServer: { port: 8080, open: true }
}
```

**部署注意事项：**

1. **路由模式**：Vue Router 使用 hash 模式，静态服务器无需额外 Nginx 配置
2. **跨域**：后端接口已开启 CORS，生产环境直连无跨域问题
3. **地图瓦片**：OpenLayers 使用高德 XYZ 瓦片，无需 API Key
4. **部署路径**：`publicPath: './'` 可部署至任意子目录

---

*文档生成时间：2026-03-12*