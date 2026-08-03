import request from './request'

export const getGamesApi = (params) => request.get('/games', { params })

export const getAllGamesApi = () => request.get('/games/all')

export const createGameApi = (data) => request.post('/games', data)

export const updateGameApi = (id, data) => request.put(`/games/${id}`, data)

export const deleteGameApi = (id) => request.delete(`/games/${id}`)
