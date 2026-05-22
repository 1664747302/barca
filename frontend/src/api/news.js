import request from './request'

export function getOfficialNews() {
  return request.get('/news/official')
}

export function getOfficialNewsDetail(url) {
  return request.get('/news/official/detail', {
    params: { url }
  })
}
