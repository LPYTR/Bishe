// 首页相关的请求
import request from '@/utils/request'

// 获取负离子token
export const reqNegToken=(username)=>request.get(`/getToken?username=${username}`)