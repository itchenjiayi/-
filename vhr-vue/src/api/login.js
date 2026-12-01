import request from "@/utils/request.js";

export function getCaptcha() {
    return request({
        url: '/api/captcha',
        method: 'get'
    })
}

export function login(hr) {
    return request({
        url: '/api/login',
        method: 'post',
        data: hr
    })
}

export function logout() {
    return request({
        url: '/api/logout',
        method: 'get'
    })
}
