import request from "@/utils/request.js";

export function getSystemCfg() {
    return request({
        url: '/api/system/cfg',
        method: 'get'
    })
}

export function updateSystemCfg(data) {
    return request({
        url: '/api/system/cfg',
        method: 'put',
        data: data
    })
}

export function resetSystemCfg() {
    return request({
        url: '/api/system/cfg/reset',
        method: 'post'
    })
}
