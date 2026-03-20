//封装axios
import axios from "axios";

const request = axios.create({
    // 气象局地址
    baseURL: 'https://small.yaqxj.com.cn/yaqxfw/',
    // 胡
    // baseURL: 'https://816i9307t1.vicp.fun/yaqxfw/',
    // 石
    // baseURL:'http://44bae7c5.r1.cpolar.top/yaqxfw/',
    // timeout: 10000,

});

// 请求拦截器
request.interceptors.request.use((config) => {
    // 自动附加 Authorization header
    const token = localStorage.getItem('accessToken')
    if (token) {
        config.headers = config.headers || {}
        config.headers['Authorization'] = `Bearer ${token}`
    }
    return config;
});

//响应拦截器
request.interceptors.response.use(
    (response) => {
        return response.data;
    },
    (error) => {
        return Promise.reject(new Error(error.message));
    }
);

export default request;
