import axios from "axios";
import Cookies from 'js-cookie';

// 创建 axios 实例

// const baseURL = "http://192.168.151.254:8080/yaqxfw"

// 石
const baseURL = 'https://small.yaqxj.com.cn/yaqxfw'

const Request = axios.create({
  baseURL,
  timeout: 10000,
  headers: {
      "Content-Type": "application/json; charset=utf-8",
  },
});

// 请求拦截器：动态读取 token，优先从 sessionStorage，其次 localStorage，最后 Cookie
Request.interceptors.request.use(
  function (config) {
    const token =
      sessionStorage.getItem('token') ||
      localStorage.getItem('token') ||
      Cookies.get('token');
    if (token) {
      config.headers['token'] = token;
    }
    return config;
  },
  function (error) {
    return Promise.reject(error);
  }
);

// 响应拦截器
Request.interceptors.response.use(
  function (response) {
    return response;
  },
  function (error) {
    return Promise.reject(error);
  }
);

export default Request;
export { baseURL };
