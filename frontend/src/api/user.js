import request from './request'

export const getUsersApi = () => request.get('/users')

export const createUserApi = (data) => request.post('/users', data)

export const updateUserApi = (id, data) => request.put(`/users/${id}`, data)

export const deleteUserApi = (id) => request.delete(`/users/${id}`)
