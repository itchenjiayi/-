import request from "@/utils/request.js";

export function getEmployeeByPage(params) {
    return request({
        url: '/api/employee/basic',
        method: 'get',
        params: params
    })
}

export function addEmployee(data) {
    return request({
        url: '/api/employee/basic/emp',
        method: 'post',
        data: data
    })
}

export function updateEmployee(data) {
    return request({
        url: '/api/employee/basic/emp',
        method: 'put',
        data: data
    })
}

export function deleteEmployeeById(id) {
    return request({
        url: '/api/employee/basic/emp/' + id,
        method: 'delete'
    })
}

export function getNations() {
    return request({
        url: '/api/employee/basic/nations',
        method: 'get'
    })
}

export function getPoliticsstatus() {
    return request({
        url: '/api/employee/basic/politicsstatus',
        method: 'get'
    })
}

export function getDepartments() {
    return request({
        url: '/api/employee/basic/departments',
        method: 'get'
    })
}

export function getJoblevels() {
    return request({
        url: '/api/employee/basic/joblevels',
        method: 'get'
    })
}

export function getPositions() {
    return request({
        url: '/api/employee/basic/positions',
        method: 'get'
    })
}
