import request from './request'

export const getOverviewApi = (params) => request.get('/dashboard/overview', { params })

export const getTrendApi = (params) => request.get('/dashboard/trend', { params })

export const getDistributionApi = (params) => request.get('/dashboard/distribution', { params })
