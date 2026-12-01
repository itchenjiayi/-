import request from "@/utils/request.js";

export function getAllRoles() {
    return request({
        url: '/api/system/basic/role',
        method: 'get'
    })
}

export function addRole(data) {
    return request({
        url: '/api/system/basic/role',
        method: 'post',
        data: data
    })
}

export function updateRole(data) {
    return request({
        url: '/api/system/basic/role',
        method: 'put',
        data: data
    })
}

export function deleteRoleById(id) {
    return request({
        url: '/api/system/basic/role/' + id,
        method: 'delete'
    })
}

export function getRoleMenus(id) {
    return request({
        url: '/api/system/basic/role/' + id + '/menus',
        method: 'get'
    })
}

export function updateRoleMenus(id, mids) {
    return request({
        url: '/api/system/basic/role/' + id + '/menus',
        method: 'put',
        data: mids
    })
}
