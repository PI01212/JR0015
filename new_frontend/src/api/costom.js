import request from '@/utils/request'
// 登录
export function CostomLogin(account, password,role) {
    return request({
        url: '/costom/login',
        method: 'post',
        headers: {
            'Content-Type': 'application/json',
            isToken: false
          },
        data: { account, password, role }
    })
}

export function CostomRegister(username, account, password) {
    return request({
        url: '/costom/register',
        method: 'post',
        headers: {
            'Content-Type': 'application/json'
        },
        data: { 
            username,
            account,
            password
        }
    })
}
export function  getIdandName(){
    return request({
        url: '/costom/getIdandName',
        method: 'get'
    })
}

export function changePassword(oldPassword, newPassword) {
    return request({
        url: '/costom/changePassword',
        method: 'post',
        headers: {
            'Content-Type': 'application/json',
            isToken: true
        },
        data: {oldPassword, newPassword}
    })
}


export function userCostomInfo(costomInfo) {

    return request({
        url: '/costom/updateInfo',
        method: 'post',
        headers: {
            'Content-Type': 'application/json',
            isToken: true
        },
        data: costomInfo
    })
}