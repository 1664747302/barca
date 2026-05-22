import request from './request'

export function getNotices() {
  return request.get('/notices')
}
