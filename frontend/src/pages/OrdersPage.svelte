<script>
  import { onMount } from 'svelte'
  import { api } from '../lib/api.js'
  import Card from '../components/Card.svelte'

  let orders = []
  let loading = true
  let error = ''

  async function load() {
    try {
      loading = true
      orders = await api.getOrders()
    } catch (e) {
      error = e.message
    } finally {
      loading = false
    }
  }

  function statusText(s) {
    return { PENDING: '待支付', PAID: '已支付', FAILED: '支付失败', CANCELLED: '已取消' }[s] || s
  }

  function statusClass(s) {
    return { PENDING: 'pending', PAID: 'paid', FAILED: 'failed', CANCELLED: 'cancelled' }[s] || ''
  }

  function downloadPdf(outTradeNo) {
    window.open('/api/drill/pdf/manifest/' + outTradeNo, '_blank')
  }

  onMount(load)
</script>

<Card title="📦 我的订单">
  {#if orders.length === 0 && !loading}
    <div class="empty">暂无订单记录</div>
  {:else}
    <div class="order-list">
      {#each orders as order}
        <div class="order-card">
          <div class="order-header">
            <span class="order-no">订单号: {order.outTradeNo}</span>
            <span class="status {statusClass(order.status)}">{statusText(order.status)}</span>
          </div>
          <div class="order-info">
            <div>下单时间: {order.createdAt}</div>
            {#if order.paidAt}
              <div>支付时间: {order.paidAt}</div>
            {/if}
            <div class="amount">金额: <span class="price">¥{order.totalAmount}</span></div>
          </div>
          {#if order.status === 'PAID'}
            <div class="order-actions">
              <button class="btn-primary" on:click={() => downloadPdf(order.outTradeNo)}>
                📄 下载补钻清单 PDF
              </button>
            </div>
          {/if}
        </div>
      {/each}
    </div>
  {/if}
</Card>

<style>
  .empty {
    padding: 40px;
    text-align: center;
    color: #909399;
  }
  .order-list {
    padding: 0 24px 24px;
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  .order-card {
    border: 1px solid #ebeef5;
    border-radius: 10px;
    padding: 18px 20px;
  }
  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
  }
  .order-no {
    font-family: monospace;
    font-size: 13px;
    color: #606266;
  }
  .status {
    padding: 4px 12px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 500;
  }
  .status.pending { background: #fdf6ec; color: #e6a23c; }
  .status.paid { background: #f0f9eb; color: #67c23a; }
  .status.failed { background: #fef0f0; color: #f56c6c; }
  .status.cancelled { background: #f4f4f5; color: #909399; }
  .order-info {
    font-size: 13px;
    color: #606266;
    line-height: 1.8;
  }
  .amount { margin-top: 6px; }
  .price { color: #f56c6c; font-weight: 700; font-size: 16px; }
  .order-actions { margin-top: 14px; }
  .btn-primary {
    padding: 8px 18px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    border: none;
    border-radius: 6px;
    font-size: 13px;
    cursor: pointer;
  }
  .btn-primary:hover { opacity: 0.9; }
</style>
