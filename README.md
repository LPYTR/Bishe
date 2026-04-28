# 基于 Vue 与 OpenLayers 的旅游气象服务平台设计与实现

> 毕业设计 | 学号 202205840 | 周云兴

面向雅安市文化旅游与气象安全监管场景的综合性 Web 平台，集成 OpenLayers 地图可视化、气象实况/预报展示、地质灾害隐患标注、预警管理与智能行程规划功能。

---

## 目录

1. [项目概述](#1-项目概述)
2. [技术栈](#2-技术栈)
3. [项目结构](#3-项目结构)
4. [功能模块说明](#4-功能模块说明)
5. [核心算法](#5-核心算法)
6. [快速启动](#6-快速启动)
7. [构建与部署](#7-构建与部署)
8. [Mock 数据说明](#8-mock-数据说明)
9. [相关文档](#9-相关文档)

---

## 1. 项目概述

本系统是一套服务于雅安市九个区县（雨城区、名山区、荥经县、汉源县、石棉县、天全县、芦山县、宝兴县、经开区）的文旅气象融合服务平台。

### 核心功能

- **景区地图可视化** — 基于 OpenLayers 的深色风格地图，支持景区等级筛选（3A/4A/5A/全部），叠加雨量、气温、气象预警、气象景观等多种图层
- **气象数据展示** — 实时气象实况（降雨量、气温、风向风速）、24 小时 / 7 天精细化预报、旅游指数预报
- **负氧离子监测** — 各监测站点浓度展示与空气清新程度评级
- **气象景观预报** — 日出、日落、云海、星空、雪景五类景观出现概率图表
- **智能行程规划** — 基于贪心 TSP 算法的多目标路线优化，综合天气评分、预警风险与距离三项指标自动生成多日行程
- **预警管理系统** — 气象风险预警、精准靶向雨量预警、文旅预警闭环管理、气象灾害预警产品四个子模块
- **地质灾害管理** — 隐患点（滑坡、泥石流、崩塌）增删改查与风险等级标注
- **权限管理** — JWT 双 Token 鉴权（accessToken 15 分钟 + refreshToken 7 天），基于角色的访问控制（admin / guest）

---

## 2. 技术栈

### 前端

| 类别 | 技术 / 库 | 版本 |
|------|----------|------|
| 框架 | Vue 2（Options API） | ^2.6.14 |
| 构建工具 | Vue CLI / Webpack 5 | ~5.0.0 |
| 路由 | Vue Router | ^3.5.1 |
| UI 组件库 | Element UI | ^2.15.14 |
| 地图 SDK | OpenLayers（ol） | ^10.1.0 |
| 图表 | ECharts | ^5.5.1 |
| HTTP 请求 | Axios | ^1.7.2 |
| 样式预处理 | SCSS（sass） | ^1.79.0 |
| 时间处理 | Moment.js | ^2.30.1 |
| 视频流 | flv.js | ^1.6.2 |
| 加密 | JSEncrypt | ^3.3.2 |

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Node.js | >= 16 | 运行环境 |
| Express | ^4.18.2 | Web 应用框架 |
| MySQL | 5.7+ | 关系型数据库 |
| JWT（jsonwebtoken） | — | 身份认证与 Token 签发 |
| cors | ^2.8.5 | 跨域资源共享 |
| http-proxy-middleware | ^2.0.6 | 第三方气象数据接口代理 |

后端以 RESTful 风格提供接口，前端通过 Axios 统一调用，baseURL 配置于 `front/src/utils/request.js`。后端源码位于 `node-end/` 目录。

---

## 3. 项目结构

```
Bishe/
├── front/                          # Vue 2 前端项目（主体）
│   ├── src/
│   │   ├── api/                    # API 接口模块
│   │   │   ├── travel/home.js      #   首页相关接口（18 个）
│   │   │   ├── travel/plan.js      #   行程规划接口（4 个）
│   │   │   ├── user/request.js     #   用户鉴权 Axios 实例
│   │   │   └── weather/request.js  #   气象数据 Axios 实例
│   │   ├── assets/travel/          # 静态资源（50 个 SVG/PNG 图标）
│   │   ├── components/             # 可复用组件
│   │   │   ├── landscape.vue       #   气象景观预报
│   │   │   └── travel-warnings/    #   预警子组件（4 个 .vue）
│   │   ├── mock/                   # Mock 数据（5 个 JSON）
│   │   ├── pages/pc/
│   │   │   ├── login/              # 登录/注册页
│   │   │   └── travel/
│   │   │       ├── index.vue       #   平台布局入口（顶部导航栏）
│   │   │       ├── home/           #   首页（9 个子组件 + 地图）
│   │   │       ├── plan/           #   智能行程规划
│   │   │       ├── forecast/       #   天气预报管理（仅 admin）
│   │   │       ├── warning/        #   预警信息管理（仅 admin）
│   │   │       ├── monitor/        #   气象监测子面板（7 个子页）
│   │   │       └── user/           #   基础信息管理（仅 admin）
│   │   ├── router/                 # 路由配置
│   │   ├── utils/
│   │   │   ├── auth.js             #   JWT Token 管理
│   │   │   └── request.js          #   Axios 封装
│   │   ├── style/reset.scss        # 全局样式重置
│   │   ├── permission.js           # 全局路由守卫
│   │   └── main.js                 # 应用入口
│   ├── package.json
│   ├── vue.config.js
│   └── README.md                   # 前端详细文档（410 行）
├── node-end/                       # Node.js + Express 后端服务
│   └── package-lock.json
├── data/                           # 接口数据样本（开发调试用）
│   ├── getAllScenicSpot.json        #   景区列表
│   ├── getList.json                 #   预警列表
│   ├── getPercent.json              #   气象景观概率
│   ├── LandscapeProbabilityForecast24h.json
│   ├── getActualTravelData.json     #   实况数据（占位）
│   └── search.json                  #   搜索结果（占位）
├── docs/                           # 论文文档
│   └── 论文_202205840_周云兴_基于Vue与OpenLayers的旅游气象服务平台设计与实现..doc
└── README.md                       # 本文件（项目总览）
```

> 前端源码的详细目录说明、子组件 Props 接口、API 签名等，请参阅 [front/README.md](front/README.md)。

---

## 4. 功能模块说明

### 4.1 登录鉴权

| 特性 | 说明 |
|------|------|
| 认证方式 | JWT 双 Token（accessToken 15 分钟 / refreshToken 7 天） |
| 角色 | `admin`（管理员）、`guest`（游客） |
| 路由守卫 | 未登录强制跳转 `/login`；游客无法访问 admin 专属页面 |
| 存储 | localStorage（Token、角色、用户名）+ sessionStorage 兼容标记 |

**admin 专属页面**：天气预报（`/travel/forecast`）、预警信息（`/travel/warning`）、基础信息管理（`/travel/baseuser`）。

### 4.2 旅游首页

三栏布局（左 18% / 中 64% / 右 18%）：

| 区域 | 组件 | 功能 |
|------|------|------|
| 左侧 | WeatherCondition | 景区气象实况（降雨量、气温、风向风速） |
| 左侧 | RefinedForecast | 精细化预报（24h 折线图 / 7 天表格） |
| 左侧 | LandscapeForecast | 气象景观概率（日出/日落/云海/星空/雪景） |
| 中央 | WarningScroll | 预警滚动公告栏 |
| 中央 | SearchBox | 三段式搜索（区县 → 景区 → 关键字） |
| 中央 | MapContainer | OpenLayers 地图（多图层叠加，景区标记/灾害点/气象数据） |
| 右侧 | SpotIntroduction | 景区图片与文字简介 |
| 右侧 | NegativeOxygenIon | 负氧离子浓度与空气质量评级 |
| 右侧 | TourismForecast | 旅游指数预报（舒适度、穿衣、紫外线等） |

**数据流**：页面挂载时并发初始化，默认选中碧峰峡；用户点击地图 Marker 或执行搜索后，联动更新全部面板数据。

**地图图层类型**：

| 类型代码 | 说明 |
|----------|------|
| `yl-min/1/12/24` | 分钟/1h/12h/24h 雨量标注 |
| `qw-ss/rg/rd/24` | 实时/日高/日低/24h 变温 |
| `qxyj` | 气象预警图标 |
| `qxjg-rc/rl/yh/xk/xj` | 日出/日落/云海/星空/雪景景观概率 |

### 4.3 智能行程规划

左侧表单面板 + 右侧 OpenLayers 地图。用户选择出发地、目标景区（多选）、旅行日期，可勾选"回避气象预警区域"和"回避地质灾害隐患点"。系统自动：

1. 拉取景区列表与气象预警数据
2. 为每个景区计算天气评分与预警风险评分
3. 可选过滤灾害隐患点附近的景区
4. 使用贪心 TSP 算法排序
5. 按天分配景区，生成行程卡片
6. 在地图上绘制规划路线并标注景区与灾害点

### 4.4 天气预报管理（仅 admin）

左侧菜单切换四类预报产品（天气预报 / 精细化预报 / 气候趋势 / 气象景观三天预报），右侧表格支持按日期查询、查看 PDF 详情、发布新预报、删除预报。

### 4.5 预警信息管理（仅 admin）

| 子模块 | 说明 |
|--------|------|
| 气象风险预警产品 | 气象预警信息列表与详情 |
| 精准靶向雨量预警 | 按靶向区域发布的雨量预警 |
| 文旅预警闭环管理 | 预警发布 → 处置 → 反馈全流程管理 |
| 气象灾害预警产品 | 地质灾害相关预警产品 |

### 4.6 基础信息管理（仅 admin）

- **地质灾害隐患点管理** — 对滑坡、泥石流、崩塌类型的隐患点进行增删改查，含风险等级标注
- **地灾预警回执管理** — 预警发出后的回执状态跟踪

---

## 5. 核心算法

智能行程规划模块使用 **贪心 TSP（旅行商问题）近似解 + 多目标权重评分** 算法，源码位于 `front/src/pages/pc/travel/plan/utils/algorithm.js`。

### 评分体系

| 维度 | 函数 | 逻辑 |
|------|------|------|
| 天气评分 | `getWeatherScore(desc)` | 晴 → 100，多云 → 80，阴 → 65，小雨 → 45，中雨 → 30，大雨/暴雨 → 10 |
| 预警评分 | `getAlarmScore(level)` | 无预警 → 100，蓝色 → 70，黄色 → 50，橙色 → 25，红色 → 5 |
| 距离评分 | Haversine 公式 | 距离越近得分越高，归一化至 0-100 |

### 综合得分公式

```
score = 0.5 * weatherScore + 0.3 * distanceScore + 0.2 * alarmScore
```

### 算法流程

1. **`greedyTSP(spots, startCoord, weights)`** — 从出发地开始，每次贪心选择综合得分最高的未访问景区，直至全部访问完毕
2. **`assignSpotsToDays(sortedSpots, days, startDate)`** — 将排好序的景区按旅行天数均匀分配，生成 `[{ day, date, spots }]` 结构

---

## 6. 快速启动

### 环境要求

- Node.js >= 16
- npm >= 8
- MySQL >= 5.7

### 安装与运行

```bash
# 克隆项目
git clone <repo-url>
cd Bishe

# 1. 启动后端服务
cd node-end
npm install
npm run dev          # 默认监听 http://localhost:3000

# 2. 启动前端开发服务器（新开终端）
cd front
npm install
npm run serve        # 自动打开 http://localhost:8080
```

### 测试账号

| 角色 | 方式 |
|------|------|
| 管理员（admin） | 账号 `admin` / 密码 `admin123` |
| 游客（guest） | 点击登录页「游客访问」按钮，无需账号 |

> 游客可访问首页和行程规划页；天气预报、预警信息、基础信息管理等页面仅管理员可见。

---

## 7. 构建与部署

```bash
cd front
npm run build
# 产物输出至 front/dist/，静态资源在 front/dist/static/
```

### 关键配置（vue.config.js）

| 配置项 | 值 | 说明 |
|--------|----|------|
| `publicPath` | `'./'` | 相对路径，支持非根目录部署 |
| `outputDir` | `'dist'` | 构建输出目录 |
| `assetsDir` | `'static'` | 静态资源子目录 |
| `productionSourceMap` | `false` | 生产环境不生成 SourceMap |
| `devServer.port` | `8080` | 开发服务器端口 |

### 部署注意事项

1. **路由模式** — Vue Router 使用 hash 模式，静态服务器无需额外 Nginx rewrite 配置
2. **跨域** — 后端已配置 CORS，生产环境直连无跨域问题
3. **地图瓦片** — OpenLayers 使用高德 XYZ 瓦片（`wprd0{1-4}.is.autonavi.com`），无需 API Key
4. **部署路径** — `publicPath: './'` 支持部署至任意子目录

---

## 8. Mock 数据说明

为便于前端独立开发与调试，部分模块使用本地 JSON 文件作为数据源，位于 `front/src/mock/`：

| 文件 | 说明 | 数据量 |
|------|------|--------|
| `getAllScenicSpot.json` | 全部景区列表（含坐标、等级、实况数据） | ~2800 行 |
| `getList.json` | 气象预警列表（含状态、更新标记） | 预警若干条 |
| `getPercent.json` | 6 个景区的气象景观出现概率 | 5 类景观 x 3 天 |
| `LandscapeProbabilityForecast24h.json` | 24 小时逐时景观概率预报 | 单景区 |
| `disasterPoints.json` | 地质灾害隐患点 | 10 条（滑坡/泥石流/崩塌） |

`data/` 目录下的 JSON 文件为接口数据样本，用于前后端联调参考，不直接参与前端运行。

---

## 9. 相关文档

| 文档 | 路径 | 说明 |
|------|------|------|
| 前端详细文档 | [front/README.md](front/README.md) | 前端源码结构、子组件 Props、API 接口表、工具函数签名等（410 行） |
| 毕业论文 | [docs/](docs/) | 论文全文（.doc 格式） |

---

*文档更新时间：2026-04-26*
