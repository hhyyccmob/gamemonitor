import request from './request'

export const getGameDataApi = (params) => request.get('/game-data', { params })

export const createGameDataApi = (data) => request.post('/game-data', data)

export const updateGameDataApi = (id, data) => request.put(`/game-data/${id}`, data)

export const deleteGameDataApi = (id) => request.delete(`/game-data/${id}`)
