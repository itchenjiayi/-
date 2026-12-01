import request from "@/utils/request.js";

export function getHrByPage(params) {
    return request({
        url: '/api/system/basic/hr',
        method: 'get',
        params: params
    })
}

export function getAllHrRoles() {
    return request({
        url: '/api/system/basic/hr/roles',
        method: 'get'
    })
}

export function getHrRoleIds(id) {
    return request({
        url: '/api/system/basic/hr/' + id + '/roles',
        method: 'get'
    })
}

export function addHr(data) {
    return request({
        url: '/api/system/basic/hr',
        method: 'post',
        data: data
    })
}

export function updateHr(data) {
    return request({
        url: '/api/system/basic/hr',
        method: 'put',
        data: data
    })
}

export function deleteHrById(id) {
    return request({
        url: '/api/system/basic/hr/' + id,
        method: 'delete'
    })
}

export function updateHrRoles(id, rids) {
    return request({
        url: '/api/system/basic/hr/' + id + '/roles',
        method: 'put',
        data: rids
    })
}
