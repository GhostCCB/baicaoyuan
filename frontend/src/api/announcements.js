import request from '@/utils/request'

export const getAnnouncements = () => request({ url: '/announcements', method: 'get' })

export const getCenterAnnouncements = () => request({ url: '/center/announcements', method: 'get' })

export const createCenterAnnouncement = data => request({ url: '/center/announcements', method: 'post', data })

export const updateCenterAnnouncement = (id, data) => request({ url: `/center/announcements/${id}`, method: 'put', data })

export const deleteCenterAnnouncement = id => request({ url: `/center/announcements/${id}`, method: 'delete' })
