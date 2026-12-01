/*在这个文件中我们对请求和响应进行封装*/
import axios from "axios";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";

axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8'

const service = axios.create({
    timeout: 10000
})

// 请求拦截器：统一携带 JWT
service.interceptors.request.use(config => {
    const token = window.sessionStorage.getItem('token');
    if (token) {
        config.headers['Authorization'] = 'Bearer ' + token;
    }
    return config;
}, error => Promise.reject(error));

service.interceptors.response.use(success => {
    const resp = success.data || {};
    const code = resp.status || 200;
    if (code == 200) {
        if (resp.message) {
            ElMessage.success(resp.message)
        }
        return resp;
    } else {
        const msg = resp.message || '操作失败';
        ElMessage.error(msg)
        return Promise.reject(msg);
    }
}, error => {
    const resp = error.response;
    if (resp && resp.status == 401) {
        window.sessionStorage.removeItem('token');
        window.sessionStorage.removeItem('hr');
        router.replace('/');
    }
    const msg = (resp && resp.data && (resp.data.message || resp.data.msg)) || error.message || '请求失败';
    ElMessage.error(msg);
    return Promise.reject(error);
})

export default service;
