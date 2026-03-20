# 雅安市文旅气象监管系统

基于 Vue2 的综合文化旅游气象监管平台，集气象实况监测、精细化预报、地质灾害管理、预警发布与智能行程规划于一体。

## 📋 项目概述

本系统是一套面向雅安市文化旅游和气象安全监管的综合性 Web 平台，服务于雅安市九个区县（雨城区、名山区、荥经县、汉源县、石棉县、天全县、芦山县、宝兴县、经开区）的文旅气象融合服务工程。

### 核心特性

- 🗺️ **OpenLayers 地图可视化** - 深色风格景区地图，支持多气象图层切换
- 📊 **气象数据展示** - 实况监测、24h/7天精细化预报、旅游指数、负氧离子、景观预报
- ⚠️ **预警管理系统** - 气象风险预警、靶向雨量预警、预警闭环管理、灾害预警产品
- 🧭 **智能行程规划** - 基于贪心 TSP 算法的多目标景区路线优化，综合天气、距离、预警三项指标
- 🔐 **权限管理** - 前端模拟 JWT 双 Token 鉴权，基于角色的访问控制（RBAC）
- 📱 **响应式设计** - 支持 1920×1080 及以上分辨率的 PC 端展示

## 🏗️ 项目结构

```
bishe/
├── front/                          # Vue2 前端项目
│   ├── src/
│   │   ├── api/                   # API 接口模块
│   │   │   ├── travel/            # 旅游相关接口
│   │   │   ├── user/              # 用户接口
│   │   │   └── weather/           # 气象接口
│   │   ├── components/            # 可复用组件
│   │   │   ├── landscape.vue      # 景观预报组件
│   │   │   └── travel-warnings/   # 预警子组件（4个）
│   │   ├── pages/pc/              # 页面组件
│   │   │   ├── login/             # 登录页
│   │   │   └── travel/
│   │   │       ├── home/          # 首页地图（9个子组件）
│   │   │       ├── plan/          # 行程规划页
│   │   │       ├── forecast/      # 天气预报管理（管理员）
│   │   │       ├── warning/       # 预警管理（管理员）
│   │   │       └── user/          # 基础信息管理（管理员）
│   │   ├── router/                # 路由配置
│   │   ├── utils/                 # 工具函数
│   │   │   ├── auth.js            # JWT Token 管理
│   │   │   └── request.js         # Axios 封装
│   │   ├── mock/                  # Mock 数据（5个 JSON 文件）
│   │   ├── permission.js          # 全局路由守卫
│   │   └── main.js                # 应用入口
│   ├── package.json
│   ├── vue.config.js
│   └── babel.config.js
├── end/                            # Java Spring Boot 后端项目
│   ├── src/main/java/
│   │   └── com/asiainfo/yaqxfw/
│   │       ├── controller/        # 控制器（20+个）
│   │       ├── service/           # 业务逻辑层
│   │       ├── mapper/            # 数据访问层
│   │       ├── entity/            # 数据实体
│   │       ├── config/            # 配置类
│   │       └── util/              # 工具类
│   ├── src/main/resources/
│   │   ├── mapper/                # MyBatis XML 映射文件
│   │   ├── application.yml        # 应用配置
│   │   └── logback.xml            # 日志配置
│   ├── pom.xml
│   └── lib/                       # 第三方 JAR（Aspose Words）
├── node-end/                       # Node.js 后端项目
│   ├── package.json
│   └── node_modules/
├── data/                           # 数据文件
│   ├── getActualTravelData.json   # 景区实况数据
│   ├── getAllScenicSpot.json      # 景区列表
│   ├── getList.json               # 预警列表
│   ├── getPercent.json            # 景观概率
│   ├── search.json                # 搜索结果
│   └── LandscapeProbabilityForecast24h.json
└── README.md                       # 项目说明文档
```

## 🛠️ 技术栈

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue.js | 2.x | 核心框架（Options API） |
| Vue Router | 3.x | 路由管理 |
| OpenLayers | 10.1.0 | 地图可视化 |
| ECharts | 5.5.1 | 图表展示 |
| Element UI | 2.15.14 | UI 组件库 |
| Axios | 0.x | HTTP 请求 |
| Webpack | 5.x | 模块打包 |
| Babel | 7.x | ES6+ 转译 |

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 2.x | 应用框架 |
| MyBatis Plus | 3.x | ORM 框架 |
| MySQL | 5.7+ | 数据库 |
| Redis | 5.x+ | 缓存 |
| JWT | RFC 7519 | 身份认证 |
| Minio | 最新 | 文件存储 |

## 🚀 快速开始

### 前置要求

- Node.js >= 18.19.0
- npm >= 9.0.0
- Java >= 11
- MySQL >= 5.7
- Redis >= 5.0

### 前端开发

```bash
# 进入前端目录
cd front

# 安装依赖
npm install

# 启动开发服务器（localhost:8080）
npm run serve

# 构建生产版本
npm run build

# 代码检查
npm run lint
```

### 后端开发

```bash
# 进入后端目录
cd end

# 使用 Maven 构建
mvn clean install

# 运行应用
mvn spring-boot:run

# 或使用 IDE 直接运行 YaqxfwApplication.java
```

## 📖 功能模块

### 1. 用户认证与权限管理

- **管理员登录** - 账号密码登录，获取 JWT Token
- **游客访问** - 一键免登录预览
- **双 Token 机制** - accessToken（15分钟）+ refreshToken（7天）
- **RBAC 权限控制** - 基于角色的路由访问控制

**登录凭证示例：**
```
管理员账号：admin
管理员密码：123456
游客：点击"游客预览"按钮
```

### 2. 景区地图展示

- 🗺️ 高德 XYZ 瓦片底图（深色风格）
- 📍 景区标记（按等级分类：5A/4A/3A/其他）
- 🔍 多条件搜索（区县/景区/关键字）
- 📊 多气象图层切换（雨量/气温/预警/景观）
- ✨ 飞行定位动画
- ⚠️ 预警图标标注

### 3. 气象数据展示

#### 气象实况
- 降雨量、气温、风向、风速实时数据
- 景区级别的精细化监测

#### 精细化预报
- 24 小时逐小时预报（折线图）
- 7 天天气预报（表格）
- 气温、降水、风力等多维度数据

#### 旅游指数
- 旅游指数雷达图展示
- 多项指标综合评分

#### 负氧离子监测
- 各监测站浓度数据
- 空气质量分级显示

#### 气象景观预报
- 日出、日落、云海、星空、雪景
- 未来三天出现概率可视化

### 4. 预警管理系统（管理员）

#### 气象风险预警
- 预警产品发布与编辑
- 预警等级管理（红/橙/黄/蓝）

#### 靶向雨量预警
- 精准降雨预警
- 区域级别预警管理

#### 预警闭环管理
- 预警发布 → 处置 → 反馈全流程
- 预警状态跟踪

#### 灾害预警产品
- 地质灾害预警
- 气象灾害预警

**首页预警滚动公告** - 实时展示有效预警信息

### 5. 地质灾害管理（管理员）

- 灾害隐患点增删改查
- 地图可视化标注（滑坡/泥石流/崩塌）
- 灾害点周边景区风险评估

### 6. 智能行程规划

#### 规划参数
- 出发地选择
- 目标景区多选
- 旅行天数设置
- 回避选项（气象预警/地质灾害）

#### 算法设计

基于**贪心 TSP 近似算法**，综合三项指标生成最优路线：

$$Score = 0.45 \times WeatherScore + 0.35 \times DistScore + 0.2 \times AlarmScore$$

**天气评分：** 晴(100) → 多云(80) → 阴(65) → 小雨(45) → 中雨(30) → 大雨(10)

**距离评分：** $(1 - d/d_{max}) \times 100$

**预警风险评分：** 无预警(100) → 蓝(70) → 黄(50) → 橙(25) → 红(5)

#### 输出结果
- 多日行程卡片展示
- 地图路线可视化（带箭头）
- 起终点标注
- 每日景区分配

## 🔐 安全机制

### JWT 双 Token 认证

```javascript
// Token 结构
{
  "header": { "alg": "HS256" },
  "payload": { "role": "admin", "username": "admin", "exp": 1234567890 },
  "signature": "sig_timestamp"
}

// 编码方式支持中文
btoa(encodeURIComponent(JSON.stringify(payload)))
```

### 权限控制

```javascript
// 路由守卫
const ADMIN_ONLY = ['/travel/forecast', '/travel/warning', '/travel/baseuser']

router.beforeEach((to, from, next) => {
    if (!isAuthenticated()) { next('/login'); return }
    if (getRole() === 'guest' && ADMIN_ONLY.some(p => to.path.startsWith(p))) {
        next('/travel/home'); return
    }
    next()
})
```

## 📊 API 接口

### 景区数据

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/travel/getAllScenicSpot` | 获取全部景区列表 |
| POST | `/travel/search` | 条件查询景区 |
| GET | `/travel/introductionOfScenicSpot` | 景区图文简介 |

### 气象数据

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/travel/getActualTravelData` | 景区气象实况 |
| GET | `/weatherforecast/weatherforecast24H` | 24 小时预报 |
| GET | `/weatherforecast/weatherforecast7Days` | 7 天预报 |
| POST | `/travel/getPercent` | 景观概率数据 |
| GET | `/travel/getScenicSpotIndex` | 旅游指数预报 |

### 预警数据

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/alarmList/getList` | 预警信息列表 |
| POST | `/alarmList/add` | 新增预警 |
| PUT | `/alarmList/update` | 更新预警 |
| DELETE | `/alarmList/delete/{id}` | 删除预警 |

### 灾害数据

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/newDisasterPoint/list` | 地质灾害隐患点列表 |
| POST | `/newDisasterPoint/add` | 新增隐患点 |
| PUT | `/newDisasterPoint/update` | 更新隐患点 |
| DELETE | `/newDisasterPoint/delete/{id}` | 删除隐患点 |

## 🧪 测试

### 功能测试

```bash
# 前端单元测试
npm run test:unit

# 前端 E2E 测试
npm run test:e2e
```

### 性能指标

| 指标 | 结果 |
|------|------|
| 首屏加载时间 | ~3.2 秒 |
| 地图瓦片渲染 | ~1.8 秒 |
| 行程规划算法（20 景区） | ~12 ms |
| 行程规划算法（50 景区） | ~68 ms |
| 图表渲染帧率 | 60 fps |

## 📝 主要功能测试用例

### 用户认证

- ✅ 管理员登录（admin/123456）
- ✅ 游客一键预览
- ✅ 中文用户名支持
- ✅ Token 自动刷新
- ✅ 越权访问拦截

### 地图交互

- ✅ 景区标记渲染
- ✅ 等级筛选
- ✅ 点击景区定位
- ✅ 预警图标交互
- ✅ 关键字搜索
- ✅ 气象图层切换

### 行程规划

- ✅ 多景区选择
- ✅ 多日分配
- ✅ 回避灾害点
- ✅ 回避预警区域
- ✅ 路线可视化

## 🎨 UI 设计特点

- **深色主题** - 背景色 `#0A1214`，适合长时间使用
- **灰度反转地图** - 与系统主题协调的深蓝色地图风格
- **预警颜色编码** - 红/橙/黄/蓝 四级预警视觉区分
- **响应式布局** - 三栏布局（左 18% / 中 64% / 右 18%）
- **流畅动画** - 地图飞行定位、预警滚动、图表渲染

## 🔧 配置说明

### 环境变量

```bash
# .env.development
VUE_APP_API_BASE_URL=https://small.yaqxj.com.cn/yaqxfw/
VUE_APP_USE_MOCK=true  # 是否使用 Mock 数据

# .env.production
VUE_APP_API_BASE_URL=https://small.yaqxj.com.cn/yaqxfw/
VUE_APP_USE_MOCK=false
```

### 后端配置

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/yaqxfw
    username: root
    password: password
  redis:
    host: localhost
    port: 6379
```

## 📚 文档

- [前端开发文档](./front/项目文档.md)
- [论文初稿](./front/论文初稿.md)
- [需求文档](./front/行程规划模块需求文档.md)
- [测试报告](./front/第6章_软件测试.md)

## 🐛 已知问题与改进方向

### 当前不足

1. **Mock 数据局限** - 大量接口采用本地 Mock 数据，实时性有待验证
2. **算法精度** - 贪心 TSP 为近似算法，景区数量 >30 时可能次优
3. **移动端适配** - 当前主要面向 PC 端（1920×1080）
4. **后端依赖** - 真实部署需与后端联调确认接口格式

### 未来规划

- [ ] 接入真实气象数据接口，实现实时动态更新
- [ ] 引入机器学习算法提升行程规划智能化
- [ ] 开发移动端版本（Vue3 + Vant）
- [ ] 升级路线规划算法，考虑实际道路距离
- [ ] 增加历史气象数据分析功能

## 👥 团队信息

- **作者** - 周云兴
- **指导教师** - [待填写]
- **完成日期** - 2026 年 3 月
- **学院** - 信息工程学院

## 📄 许可证

本项目仅供学习和研究使用。

## 📞 联系方式

如有问题或建议，欢迎提交 Issue 或 Pull Request。

---

**最后更新** - 2026 年 3 月 20 日
