import request from '../utils/request.js'

export function getUnreadNotificationCount() {
  return request({
    url: '/notifications/unread-count',
    method: 'GET'
  })
}
