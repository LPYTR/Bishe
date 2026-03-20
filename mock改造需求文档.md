# home/index.vue Mock 数据改造需求文档 v2

## 背景
部分后端接口存在：500错误、返回空数据、第三方不稳定、线上数据固定可本地化等问题。

---

## 需要 Mock 的接口（共 8 个）

### 1. `/travel/getAllScenicSpot`（所有景区）
- **函数：** `reqAllSpots()`
- **问题：** 线上数据固定，直接本地化减少请求
- **Mock：** `data/getAllScenicSpot.json`（已有30条）
- **方法：** `getAllSpots()` 直接用 `mockAllSpots.data`，注释接口调用

### 2. `/travel/getActualTravelData`（天气实况）
- **函数：** `reqWeatherCondition()`
- **问题：** 返回 code 500
- **Mock：** 从 `getAllScenicSpot.json` 按 `scenicName` 匹配景区，取 `rainLiveWithCoordinate.rain1h` 作为雨量、`temperatureLiveWithCoordinate.dqqw` 作为气温，风向风速置 null 显示「缺」
- **方法：** `getweatherCondition(name)`

### 3. 负氧离子第三方接口（`api.epext.com`）
- **问题：** 第三方不稳定
- **Mock：** 内联6条固定数据，devicename 需与 `NEGATIVE_ION_MAPPINGS` 的 key 匹配
- **方法：** `fetchNegData()`，注释 axios 请求

### 4. `/travel/getPercent`（气象景观地图）
- **函数：** `reqLandscape(data)`
- **问题：** 概率全为 0
- **Mock：** `data/getPercent.json` import 后，JS 覆盖 percentList 为有意义非零值（日出30-70%、日落40-75%、云海15-45%、星空20-60%、雪景5-30%）
- **方法：** `getLandscape()`

### 5. `/travel/LandscapeProbabilityForecast24h`（景观24h预报折线图）
- **函数：** `reqLandscape24(name)`
- **问题：** 所有概率数组全为 "0"
- **Mock：** `data/LandscapeProbabilityForecast24h.json` import 后，各数组替换为模拟一天变化的有意义值（日出集中早晨、星空集中夜间）
- **方法：** `getLandscape24(name)`，忽略 name 参数

### 6. `/alarmList/getList`（预警滚动条 + 红点）
- **函数：** `reqWarningList()`
- **问题：** 返回 `data: []`，滚动条显示「今日无预警」，红点不亮
- **Mock：** `data/getList.json` 需补充 `status: '0'` 的预警条目，`is24hUpdate: true`
- **方法：** `warnningScroll()` 和 `redDot()` 同步替换

### 7. `/weatherforecast/weatherforecast7Days`（7天预报）
- **函数：** `req7Forecast(town)`
- **问题：** 接口通但返回空数据
- **Mock：** 内联构造7天天气预报数据（需先读取 `RefinedForecast.vue` 确认字段格式后实现）
- **方法：** `getweatherForecast()` 中 `forecast === '7'` 分支

### 8. `/travel/search`（景区搜索）
- **函数：** `reqSearchSpots(data)`
- **问题：** 本地已有完整景区数据
- **Mock：** 直接从 `this.spot_data` 按 keyword/scenicClass 过滤，不再请求接口
- **方法：** `searchSpot()`、`getSearchSpots()`

---

## 不需要 Mock 的接口

| 接口 | 原因 |
|------|------|
| `/weatherforecast/weatherforecast24H` | 线上正常 |
| `/travel/getScenicSpotIndex` | 线上正常 |
| `/travel/introductionOfScenicSpot` | 线上正常 |
| 各图层接口（雨量/气温/雷达等） | 已有处理 |
| `/alarmList/getAlarmList` | 预警列表页使用，线上正常 |

---

## 改造原则

1. 只替换数据来源，数据处理逻辑不变
2. 原接口调用注释掉而非删除
3. 在 `home/index.vue` 顶部统一 import mock JSON
4. `getAllScenicSpot` mock 数据被接口1、2、8复用，只 import 一次
5. 概率类数据（接口4、5）需有真实感的非零值

---

## 修改文件清单

| 文件 | 修改内容 |
|------|----------|
| `home/index.vue` | 替换8个接口调用为mock，顶部统一import |
| `data/getList.json` | 补充带 status:'0' 的预警条目和 is24hUpdate:true |
| `data/getPercent.json` | percentList 中补充非零概率值 |
| `data/LandscapeProbabilityForecast24h.json` | 各概率数组补充模拟真实变化的非零值 |

---

## 待确认事项

- [ ] 读取 `NEGATIVE_ION_MAPPINGS` 常量，确认负氧离子 devicename 字段名
- [ ] 读取 `RefinedForecast.vue`，确认7天预报所需字段格式
- [ ] `data/getList.json` 中 `fullName` 字段格式（预警滚动条拼接文字用）
