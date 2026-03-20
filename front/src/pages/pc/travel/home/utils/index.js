import { WIND_DIRECTION_MAPPINGS } from '../config/constants'

/**
 * 格式化时间为 YYYY年MM月DD日
 * @param {string} time - 时间字符串 (HH:mm)
 * @returns {string}
 */
export function solveTime(time) {
  if (!time) return '缺'
  return time.split(':')[0].replace(/(\d{4})-(\d{2})-(\d{2}) (\d{2})/, '$1年$2月$3日')
}

/**
 * 格式化时间为 YYYY年MM月DD日HH时
 * @param {string} time - 时间字符串
 * @returns {string}
 */
export function solveTimeHour(time) {
  if (!time) return '缺'
  return time.split(':')[0].replace(/(\d{4})-(\d{2})-(\d{2}) (\d{2})/, '$1年$2月$3日$4时')
}

/**
 * 根据角度获取风向名称
 * @param {number} num - 风向角度
 * @returns {string} 风向名称
 */
export function solveWindDirection(num) {
  if (num === 999017) {
    return '静风'
  }
  const match = WIND_DIRECTION_MAPPINGS.find(item => num >= item.value[0] && num <= item.value[1])
  return match ? match.name : '未知'
}

/**
 * 格式化日期为 X日
 * @param {string} dateString
 * @returns {string}
 */
export function formatDateToHourString(dateString) {
  if (!dateString) return ''
  const datePart = dateString.split('T')[0] + '日'
  return datePart
}
