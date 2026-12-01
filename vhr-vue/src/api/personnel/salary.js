import request from "@/utils/request.js";

export function getAdjustSalaryByPage(params) {
    return request({
        url: '/api/personnel/salary',
        method: 'get',
        params: params
    })
}

export function getAllEmployees() {
    return request({
        url: '/api/personnel/salary/employees',
        method: 'get'
    })
}

export function addAdjustSalary(data) {
    return request({
        url: '/api/personnel/salary',
        method: 'post',
        data: data
    })
}

export function updateAdjustSalary(data) {
    return request({
        url: '/api/personnel/salary',
        method: 'put',
        data: data
    })
}

export function deleteAdjustSalaryById(id) {
    return request({
        url: '/api/personnel/salary/' + id,
        method: 'delete'
    })
}
