/**
 * 获取标注颜色样式
 * @param {string} type - 'rain' | 'temp'
 * @param {number} value - 数值
 * @param {string} imgType - 图片类型 (用于气温24h变温判断)
 * @returns {string} 颜色值
 */
export function getLabelColor(type, value, imgType = '') {
  if (type === 'rain') {
    if (value < 25) return '#64c667'
    if (value >= 25 && value < 50) return '#80c5fe'
    if (value >= 50 && value < 100) return '#3432fc'
    if (value >= 100 && value < 250) return '#f933fa'
    return '#993365'
  }
  
  if (type === 'temp') {
    if (imgType === 'qw-24') {
      if (-8 <= value && value <= -4) return '#58c7fa' // 蓝色
      if (-4 < value && value <= 0) return '#54b535' // 绿色
      if (0 < value) return 'rgba(238 ,92 ,66, 1)' // 红色
    } else {
      if (value <= 3) return '#c7cdf4' // 蓝色
      if (3 < value && value <= 20) return '#58c7fa' // 黑色 (实际上代码里注释是黑色但色值是蓝色系)
      if (20 < value && value <= 30) return '#54b535' // 绿色
      if (30 < value && value <= 35) return '#f3c555' // 黄色
      if (35 < value && value <= 37) return '#ee7e4f' // 橙色
      if (37 < value) return '#ec5f43' // 红色
    }
  }
  
  return '#000'
}

/**
 * 检查图片是否有效
 * @param {string} url 
 * @returns {Promise<boolean>}
 */
export function checkImage(url) {
  return new Promise(resolve => {
    const img = new Image()
    img.src = url
    img.onload = () => resolve(true)
    img.onerror = () => resolve(false)
  })
}
