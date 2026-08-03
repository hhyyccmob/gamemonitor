import request from './request'

export const analyzeApi = (data) => request.post('/ai/analyze', data)

export const getReportsApi = () => request.get('/ai/reports')

export const deleteReportApi = (id) => request.delete(`/ai/reports/${id}`)
