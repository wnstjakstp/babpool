import http from './http'

// API 명세서 한 줄 = 함수 하나. 주석의 번호가 명세서 ID다.
export const authApi = {
  signup: (body) => http.post('/users', body),                 // U01
  login: (body) => http.post('/auth/login', body),             // U02
  logout: () => http.post('/auth/logout'),                     // U03
  me: () => http.get('/auth/me'),                              // U04
}
export const userApi = {
  update: (body) => http.patch('/users/me', body),             // U05
  withdraw: () => http.delete('/users/me'),                    // U06
  reviews: (userId, params) => http.get(`/users/${userId}/reviews`, { params }), // U08
  trust: () => http.get('/users/me/trust'),                    // U09
  favorites: () => http.get('/users/me/favorites'),            // S08
}
export const metaApi = {
  districts: () => http.get('/districts'),                     // G01
  categories: () => http.get('/categories'),                   // G02
}
export const restaurantApi = {
  list: (params) => http.get('/restaurants', { params }),      // S01
  detail: (id) => http.get(`/restaurants/${id}`),              // S02
  rating: (id) => http.get(`/restaurants/${id}/rating`),       // S03
  inBounds: (params) => http.get('/restaurants/in-bounds', { params }), // S04
  nearby: (params) => http.get('/restaurants/nearby', { params }),      // S05
  favorite: (id) => http.post(`/restaurants/${id}/favorite`),  // S06
  unfavorite: (id) => http.delete(`/restaurants/${id}/favorite`), // S07
  summary: (id) => http.get(`/restaurants/${id}/summary`),     // AI01
}
export const reviewApi = {
  list: (restaurantId, params) => http.get(`/restaurants/${restaurantId}/reviews`, { params }), // R01
  create: (restaurantId, body) => http.post(`/restaurants/${restaurantId}/reviews`, body),     // R02
  get: (reviewId) => http.get(`/reviews/${reviewId}`),          // R03
  update: (reviewId, body) => http.put(`/reviews/${reviewId}`, body), // R04
  remove: (reviewId) => http.delete(`/reviews/${reviewId}`),    // R05
  helpful: (reviewId) => http.post(`/reviews/${reviewId}/helpful`),   // R06
  unhelpful: (reviewId) => http.delete(`/reviews/${reviewId}/helpful`), // R07
  report: (reviewId, body) => http.post(`/reviews/${reviewId}/reports`, body), // R08
}
export const uploadApi = {
  image: (file) => {                                            // F01
    const form = new FormData()
    form.append('file', file)
    return http.post('/uploads', form)
  },
}
export const aiApi = {
  chat: (body) => http.post('/chat', body),                     // AI02
  session: (sessionId) => http.get(`/chat/sessions/${sessionId}`), // AI03
}
