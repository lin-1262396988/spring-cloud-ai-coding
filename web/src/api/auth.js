import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/system/auth/login',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/system/auth/register',
    method: 'post',
    data
  })
}

export function getUserInfo() {
  return request({
    url: '/system/auth/userInfo',
    method: 'get'
  })
}
