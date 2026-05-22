import request from './request'

export function getPosts(params) {
  if (params?.userId) {
    return request.get(`/user/${params.userId}/posts`)
  }

  const { page, ...rest } = params || {}
  return request.get('/posts', {
    params: {
      ...rest,
      ...(page ? { pageNum: page } : {})
    }
  })
}

export function getPostDetail(id) {
  return request.get(`/posts/${id}`)
}

export function getHotPosts(limit = 5) {
  return request.get('/posts/hot', {
    params: { limit }
  })
}

export function togglePostLike(postId, userId) {
  return request.post(`/posts/${postId}/like`, null, {
    params: { userId }
  })
}

export function getPostLikes(postId, userId) {
  return request.get(`/posts/${postId}/likes`, {
    params: userId ? { userId } : {}
  })
}

export function createPost(data) {
  return request.post('/posts', data)
}

export function updatePost(id, data) {
  return request.put(`/posts/${id}`, data)
}

export function deletePost(id, params) {
  return request.delete(`/posts/${id}`, { params })
}
