import request from "@/utils/request.js";

export function getSalaryByPage(params) {
    return request({
        url: '/api/salary/sob',
        method: 'get',
        params: params
    })
}

export function addSalary(data) {
    return request({
        url: '/api/salary/sob',
        method: 'post',
        data: data
    })
}

export function updateSalary(data) {
    return request({
        url: '/api/salary/sob',
        method: 'put',
        data: data
    })
}

export function deleteSalaryById(id) {
    return request({
        url: '/api/salary/sob/' + id,
        method: 'delete'
    })
}

export function getEmployeeSalaryByPage(params) {
    return request({
        url: '/api/salary/sobcfg',
        method: 'get',
        params: params
    })
}

export function getSalaryTable(params) {
    return request({
        url: '/api/salary/table',
        method: 'get',
        params: params
    })
}

export function updateEmployeeSalary(eid, sid) {
    return request({
        url: '/api/salary/sobcfg',
        method: 'put',
        params: {
            eid: eid,
            sid: sid
        }
    })
}

export function getMonthSummary() {
    return request({
        url: '/api/salary/month',
        method: 'get'
    })
}

export function processMonth(month) {
    return request({
        url: '/api/salary/month',
        method: 'post',
        params: {
            month: month
        }
    })
}

export function getSalarySearch(params) {
    return request({
        url: '/api/salary/search',
        method: 'get',
        params: params
    })
}

export function getSalarySearchDepartments() {
    return request({
        url: '/api/salary/search/departments',
        method: 'get'
    })
}
