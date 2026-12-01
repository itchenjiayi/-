import request from "@/utils/request.js";

export function getEmployeeTrainByPage(params) {
    return request({
        url: '/api/personnel/train',
        method: 'get',
        params: params
    })
}

export function getAllEmployees() {
    return request({
        url: '/api/personnel/train/employees',
        method: 'get'
    })
}

export function addEmployeeTrain(data) {
    return request({
        url: '/api/personnel/train',
        method: 'post',
        data: data
    })
}

export function updateEmployeeTrain(data) {
    return request({
        url: '/api/personnel/train',
        method: 'put',
        data: data
    })
}

export function deleteEmployeeTrainById(id) {
    return request({
        url: '/api/personnel/train/' + id,
        method: 'delete'
    })
}
