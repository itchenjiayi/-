import request from "@/utils/request.js";

export function listBackups() {
    return request({
        url: '/api/system/data/backups',
        method: 'get'
    })
}

export function backupDatabase() {
    return request({
        url: '/api/system/data/backup',
        method: 'post'
    })
}

export function restoreDatabase(fileName) {
    return request({
        url: '/api/system/data/restore',
        method: 'post',
        params: {
            fileName: fileName,
            confirm: true
        }
    })
}
