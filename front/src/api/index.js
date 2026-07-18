import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'POST',
    data
  })
}

export function register(data) {
  return request({
    url: '/auth/register',
    method: 'POST',
    data
  })
}

export function logout() {
  return request({
    url: '/auth/logout',
    method: 'POST'
  })
}

export function getUserInfo(id) {
  return request({
    url: `/users/${id}`,
    method: 'GET'
  })
}

export function updateUserInfo(data) {
  return request({
    url: '/users/profile',
    method: 'PUT',
    data
  })
}

export function getCurrentUserInfo() {
  return request({
    url: '/users/me',
    method: 'GET'
  })
}

export function getPosts(params) {
  return request({
    url: '/posts',
    method: 'GET',
    params
  })
}

export function getPostsByCategory(category, params) {
  return request({
    url: `/posts/category/${category}`,
    method: 'GET',
    params
  })
}

export function getPostDetail(id) {
  return request({
    url: `/posts/${id}`,
    method: 'GET'
  })
}

export function createPost(data) {
  return request({
    url: '/posts',
    method: 'POST',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function deletePost(id) {
  return request({
    url: `/posts/${id}`,
    method: 'DELETE'
  })
}

export function updatePostTop(id, top) {
  return request({
    url: `/posts/${id}/top`,
    method: 'PUT',
    data: { top }
  })
}

export function updatePostEssence(id, essence) {
  return request({
    url: `/posts/${id}/essence`,
    method: 'PUT',
    data: { essence }
  })
}

export function getComments(postId, params) {
  return request({
    url: `/posts/${postId}/comments`,
    method: 'GET',
    params
  })
}

export function createComment(postId, data) {
  return request({
    url: `/posts/${postId}/comments`,
    method: 'POST',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function replyComment(postId, commentId, data) {
  return request({
    url: `/posts/${postId}/comments/${commentId}/reply`,
    method: 'POST',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function deleteComment(postId, commentId) {
  return request({
    url: `/posts/${postId}/comments/${commentId}`,
    method: 'DELETE'
  })
}

export function getNotifications(params) {
  return request({
    url: '/notifications',
    method: 'GET',
    params
  })
}

export function markNotificationAsRead(id) {
  return request({
    url: `/notifications/${id}/read`,
    method: 'PUT'
  })
}

export function markAllNotificationsAsRead() {
  return request({
    url: '/notifications/read-all',
    method: 'PUT'
  })
}

export function uploadImage(data) {
  return request({
    url: '/upload/image',
    method: 'POST',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function searchPosts(params) {
  return request({
    url: '/posts/search',
    method: 'GET',
    params
  })
}

export function getUnreadNotificationCount() {
  return request({
    url: '/notifications/unread-count',
    method: 'GET'
  })
}
