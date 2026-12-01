import request from "@/utils/request.js";

export function getOplogByPage(params) {
    return request({
        url: '/api/system/log',
        method: 'get',
        params: params
    })
}

export function deleteOplogById(id) {
    return request({
        url: '/api/system/log/' + id,
        method: 'delete'
    })
}
