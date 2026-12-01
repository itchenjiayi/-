import request from "@/utils/request.js";

export function getAllStatistics() {
    return request({
        url: '/api/statistics/all',
        method: 'get'
    })
}

export function getScoreStatistics() {
    return request({
        url: '/api/statistics/score',
        method: 'get'
    })
}

export function getPersonnelStatistics() {
    return request({
        url: '/api/statistics/personnel',
        method: 'get'
    })
}

export function getRecordStatistics() {
    return request({
        url: '/api/statistics/record',
        method: 'get'
    })
}
