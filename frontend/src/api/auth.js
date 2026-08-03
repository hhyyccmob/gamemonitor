import request from './request'

export const loginApi = (data) => request.post('/auth/login', data)

export const getUserInfoApi = () => request.get('/auth/info')

export const registerApi = (data) => request.post('/auth/register', data)
