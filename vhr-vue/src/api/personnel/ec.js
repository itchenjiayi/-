import request from "@/utils/request.js";

export function getEmployeeecByPage(params) {
    return request({
        url: '/api/personnel/ec',
        method: 'get',
        params: params
    })
}

export function getAllEmployees() {
    return request({
        url: '/api/personnel/ec/employees',
        method: 'get'
    })
}

export function addEmployeeec(data) {
    return request({
        url: '/api/personnel/ec',
        method: 'post',
        data: data
    })
}

export function updateEmployeeec(data) {
    return request({
        url: '/api/personnel/ec',
        method: 'put',
        data: data
    })
}

export function deleteEmployeeecById(id) {
    return request({
        url: '/api/personnel/ec/' + id,
        method: 'delete'
    })
}
