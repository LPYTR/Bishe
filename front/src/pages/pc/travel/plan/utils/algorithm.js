/**
 * 行程规划核心算法
 * 基于贪心 + 多目标权重评分的 TSP 近似解
 */

// 天气评分（越高越好）
export function getWeatherScore(weatherDesc) {
  if (!weatherDesc) return 60
  const desc = weatherDesc.toString()
  if (desc.includes('晴')) return 100
  if (desc.includes('多云')) return 80
  if (desc.includes('阴')) return 65
  if (desc.includes('小雨')) return 45
  if (desc.includes('中雨')) return 30
  if (desc.includes('大雨') || desc.includes('暴雨')) return 10
  return 60
}

// 预警风险评分（越低越差）
export function getAlarmScore(alarmLevel) {
  if (!alarmLevel) return 100
  if (alarmLevel.includes('蓝色')) return 70
  if (alarmLevel.includes('黄色')) return 50
  if (alarmLevel.includes('橙色')) return 25
  if (alarmLevel.includes('红色')) return 5
  return 100
}

// 计算两点之间的直线距离（km，Haversine 公式）
export function calcDistance(lon1, lat1, lon2, lat2) {
  const R = 6371
  const dLat = ((lat2 - lat1) * Math.PI) / 180
  const dLon = ((lon2 - lon1) * Math.PI) / 180
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos((lat1 * Math.PI) / 180) *
      Math.cos((lat2 * Math.PI) / 180) *
      Math.sin(dLon / 2) *
      Math.sin(dLon / 2)
  return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
}

/**
 * 贪心 TSP：从起点出发，每次选择综合得分最高的未访问景区
 * @param {Array} spots - 景区列表，每个包含 { lon, lat, scenicName, weatherScore, alarmScore }
 * @param {Object} startCoord - 出发地坐标 { lon, lat }
 * @param {Object} weights - 权重 { weather, distance, alarm }
 * @returns {Array} 排序后的景区顺序
 */
export function greedyTSP(spots, startCoord, weights = { weather: 0.5, distance: 0.3, alarm: 0.2 }) {
  if (!spots || spots.length === 0) return []

  const unvisited = [...spots]
  const result = []
  let currentCoord = startCoord

  // 归一化距离：找最大距离用于归一化
  const maxDist = Math.max(
    ...unvisited.map(s => calcDistance(startCoord.lon, startCoord.lat, s.lon, s.lat))
  ) || 1

  while (unvisited.length > 0) {
    let bestScore = -Infinity
    let bestIdx = 0

    unvisited.forEach((spot, idx) => {
      const dist = calcDistance(currentCoord.lon, currentCoord.lat, spot.lon, spot.lat)
      const distScore = (1 - dist / maxDist) * 100 // 距离越近得分越高
      const score =
        weights.weather * (spot.weatherScore || 60) +
        weights.distance * distScore +
        weights.alarm * (spot.alarmScore || 100)

      if (score > bestScore) {
        bestScore = score
        bestIdx = idx
      }
    })

    const chosen = unvisited.splice(bestIdx, 1)[0]
    result.push(chosen)
    currentCoord = { lon: chosen.lon, lat: chosen.lat }
  }

  return result
}

/**
 * 将排好序的景区按天分配
 * @param {Array} sortedSpots - 排序后的景区
 * @param {number} days - 旅行天数
 * @returns {Array} 按天分组的行程 [{ day, date, spots }]
 */
export function assignSpotsToDays(sortedSpots, days, startDate) {
  const perDay = Math.ceil(sortedSpots.length / days)
  const result = []
  for (let i = 0; i < days; i++) {
    const daySpots = sortedSpots.slice(i * perDay, (i + 1) * perDay)
    const date = new Date(startDate)
    date.setDate(date.getDate() + i)
    result.push({
      day: i + 1,
      date: date.toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'short' }),
      dateStr: date.toISOString().split('T')[0],
      spots: daySpots
    })
  }
  return result
}
