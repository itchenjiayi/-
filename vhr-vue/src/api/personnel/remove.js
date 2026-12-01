import request from "@/utils/request.js";

export function getEmployeeRemoveByPage(params) {
    return request({
        url: '/api/personnel/remove',
        method: 'get',
        params: params
    })
}

export function getAllEmployees() {
    return request({
        url: '/api/personnel/remove/employees',
        method: 'get'
    })
}

export function getAllDepartments() {
    return request({
        url: '/api/personnel/remove/departments',
        method: 'get'
    })
}

export function getAllJoblevels() {
    return request({
        url: '/api/personnel/remove/joblevels',
        method: 'get'
    })
}

export function addEmployeeRemove(data) {
    return request({
        url: '/api/personnel/remove',
        method: 'post',
        data: data
    })
}

export function updateEmployeeRemove(data) {
    return request({
        url: '/api/personnel/remove',
        method: 'put',
        data: data
    })
}

export function deleteEmployeeRemoveById(id) {
    return request({
        url: '/api/personnel/remove/' + id,
        method: 'delete'
    })
}
