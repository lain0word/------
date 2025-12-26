import axios from "axios";

const API = axios.create({
    // baseURL:'http://localhost:8080',
    baseURL: process.env.BASE_API,
    timeout: 2000
})

// 请求拦截器 - 在每个请求中添加token
API.interceptors.request.use(
    config => {
        const user = JSON.parse(localStorage.getItem('user'));
        if (user && user.token) {
            config.headers['Authorization'] = 'Bearer ' + user.token;
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
);

// 响应拦截器 - 处理认证失败等
API.interceptors.response.use(
    response => {
        return response;
    },
    error => {
        if (error.response && error.response.status === 401) {
            // Token无效或过期，清除本地存储并跳转到登录页
            localStorage.removeItem('user');
            window.location.href = '/#/Login';
        }
        return Promise.reject(error);
    }
);

export default API