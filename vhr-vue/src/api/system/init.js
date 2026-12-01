import request from "@/utils/request.js";

export function getInitStatus() {
    return request({
        url: '/api/system/init/status',
        method: 'get'
    })
}

export function initDatabase() {
    return request({
        url: '/api/system/init',
        method: 'post',
        params: {
            confirm: true
        }
    })
}
