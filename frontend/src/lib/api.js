const BASE = '/api'

async function request(path, options = {}) {
  const res = await fetch(BASE + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  })
  const json = await res.json()
  if (json.code !== 200) {
    throw new Error(json.message || '请求失败')
  }
  return json.data
}

export const api = {
  getUser: () => request('/drill/user'),
  getCanvases: () => request('/drill/canvas/list'),
  bindCanvas: (data) => request('/drill/canvas/bind', { method: 'POST', body: JSON.stringify(data) }),
  reportProgress: (data) => request('/drill/progress/report', { method: 'POST', body: JSON.stringify(data) }),
  getPendingPackages: () => request('/drill/packages/pending'),
  getAllPackages: () => request('/drill/packages/all'),
  createOrder: (packageIds) => request('/drill/order/create', { method: 'POST', body: JSON.stringify({ packageIds }) }),
  getOrders: () => request('/drill/order/list'),
  mockPay: (outTradeNo) => request('/drill/payment/callback', {
    method: 'POST',
    body: JSON.stringify({ outTradeNo, tradeStatus: 'TRADE_SUCCESS', totalAmount: '9.9' })
  }),
  getNextPackages: () => request('/drill/next-packages'),
  cancelSubscription: (canvasId) => request(`/drill/canvas/${canvasId}/cancel`, { method: 'POST' })
}
