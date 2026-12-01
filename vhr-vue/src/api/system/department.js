import request from "@/utils/request.js";

export function getDepartments() {
    return request({
        url: '/api/system/basic/dep',
        method: 'get'
    })
}

export function addDepartment(data) {
    return request({
        url: '/api/system/basic/dep',
        method: 'post',
        data: data
    })
}

export function updateDepartment(data) {
    return request({
        url: '/api/system/basic/dep',
        method: 'put',
        data: data
    })
}

export function deleteDepartmentById(id) {
    return request({
        url: '/api/system/basic/dep/' + id,
        method: 'delete'
    })
}
