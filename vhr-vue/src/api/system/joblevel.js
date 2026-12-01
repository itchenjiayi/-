import request from "@/utils/request.js";

export function getAllJoblevels() {
    return request({
        url: '/api/system/basic/joblevel',
        method: 'get'
    })
}

export function addJoblevel(data) {
    return request({
        url: '/api/system/basic/joblevel',
        method: 'post',
        data: data
    })
}

export function updateJoblevel(data) {
    return request({
        url: '/api/system/basic/joblevel',
        method: 'put',
        data: data
    })
}

export function deleteJoblevelById(id) {
    return request({
        url: '/api/system/basic/joblevel/' + id,
        method: 'delete'
    })
}
