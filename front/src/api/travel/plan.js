// 行程规划相关接口
import request from '@/utils/request'
import UserRequest from '@/api/user/request'
import { reqAllSpots } from '@/api/travel/home'

// 重新导出景区接口（复用 home.js）
export { reqAllSpots }

// 获取地质灾害隐患点（需要 token，使用 user/request，响应不剥离层级）
export const reqDisasterPoints = () => UserRequest.get('/newDisasterPoint/list', {
  params: { pageNum: 1, pageSize: 9999 }
})

// 获取气象预警列表（utils/request 已剥离一层，res = { code, data: [...] }）
export const reqAlarmList = (params) => request.get('/alarmList/getAlarmList', { params })

// 获取景区7天天气预报
export const req7Forecast = (county) => request.get('/weatherforecast/weatherforecast7Days', {
  params: { county }
})
