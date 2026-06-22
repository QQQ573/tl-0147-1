<script>
  import { onMount } from 'svelte'
  import { api } from '../lib/api.js'
  import Card from '../components/Card.svelte'
  import Toast from '../components/Toast.svelte'

  let packages = []
  let selectedIds = new Set()
  let loading = true
  let error = ''
  let toastMsg = ''
  let toastType = 'info'
  let ordering = false

  async function load() {
    try {
      loading = true
      packages = await api.getPendingPackages()
    } catch (e) {
      error = e.message
    } finally {
      loading = false
    }
  }

  function toggle(id) {
    if (selectedIds.has(id)) selectedIds.delete(id)
    else selectedIds.add(id)
    selectedIds = selectedIds
  }

  function toggleAll() {
    if (selectedIds.size === packages.length) selectedIds = new Set()
    else selectedIds = new Set(packages.map(p => p.id))
    selectedIds = selectedIds
  }

  $: totalAmount = packages
    .filter(p => selectedIds.has(p.id))
    .reduce((sum, p) => sum + parseFloat(p.price), 0)
    .toFixed(2)

  async function checkout() {
    if (selectedIds.size === 0) {
      showToast('请选择补包', 'error')
      return
    }
    try {
      ordering = true
      const order = await api.createOrder([...selectedIds])
      showToast('订单创建成功！请前往支付', 'success')
      setTimeout(async () => {
        try {
          await api.mockPay(order.outTradeNo)
          showToast('模拟支付成功！已生成发货单', 'success')
          load()
        } catch (e) {
          showToast('支付回调: ' + e.message, 'error')
        } finally {
          ordering = false
        }
      }, 1000)
    } catch (e) {
      showToast(e.message, 'error')
      ordering = false
    }
  }

  function showToast(msg, type) {
    toastMsg = msg; toastType = type
    setTimeout(() => { toastMsg = '' }, 3000)
  }

  onMount(load)
</script>

<Toast message={toastMsg} type={toastType} />

<Card title="🛒 补包购物车">
  {#if packages.length === 0 && !loading}
    <div class="empty">
      <div class="empty-icon">📭</div>
      <p>暂无待支付补包</p>
      <p class="hint">完成进度上报后，系统会自动生成应补钻包</p>
    </div>
  {:else}
    <div class="table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th style="width:40px">
              <input type="checkbox"
                checked={selectedIds.size === packages.length && packages.length > 0}
                on:change={toggleAll} />
            </th>
            <th>包号</th>
            <th>画布</th>
            <th>行范围</th>
            <th>钻量</th>
            <th>金额</th>
          </tr>
        </thead>
        <tbody>
          {#each packages as pkg}
            <tr class:selected={selectedIds.has(pkg.id)}>
              <td>
                <input type="checkbox"
                  checked={selectedIds.has(pkg.id)}
                  on:change={() => toggle(pkg.id)} />
              </td>
              <td class="mono">{pkg.packageNo}</td>
              <td>{pkg.canvasName}</td>
              <td>第 {pkg.startRow} - {pkg.endRow} 行</td>
              <td>{pkg.drillCount.toLocaleString()} 颗</td>
              <td class="price">¥{pkg.price}</td>
            </tr>
          {/each}
        </tbody>
      </table>
    </div>

    <div class="checkout-bar">
      <div class="selected-info">
        已选 <b>{selectedIds.size}</b> 个补包
      </div>
      <div class="total">
        合计: <span class="total-price">¥{totalAmount}</span>
      </div>
      <button class="btn-checkout" on:click={checkout} disabled={ordering || selectedIds.size === 0}>
        {ordering ? '处理中...' : '结算并模拟支付'}
      </button>
    </div>
  {/if}
</Card>

<style>
  .empty {
    padding: 60px 20px;
    text-align: center;
  }
  .empty-icon { font-size: 48px; margin-bottom: 12px; }
  .empty p { color: #606266; margin-bottom: 6px; }
  .hint { font-size: 13px; color: #909399; }
  .table-wrap {
    overflow-x: auto;
  }
  .table {
    width: 100%;
    border-collapse: collapse;
  }
  .table th, .table td {
    padding: 14px 16px;
    text-align: left;
    border-bottom: 1px solid #ebeef5;
    font-size: 14px;
  }
  .table th {
    background: #f5f7fa;
    font-weight: 600;
    color: #606266;
  }
  .table tr.selected {
    background: #f0f7ff;
  }
  .mono { font-family: 'SF Mono', Monaco, monospace; font-size: 13px; color: #667eea; }
  .price { color: #f56c6c; font-weight: 600; }
  .checkout-bar {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 20px;
    padding: 16px 24px;
    background: #fafbfc;
    border-top: 1px solid #ebeef5;
  }
  .selected-info { color: #606266; font-size: 14px; }
  .selected-info b { color: #667eea; }
  .total { font-size: 14px; color: #606266; }
  .total-price {
    font-size: 22px;
    font-weight: 700;
    color: #f56c6c;
    margin-left: 6px;
  }
  .btn-checkout {
    padding: 12px 32px;
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    color: white;
    border: none;
    border-radius: 8px;
    font-size: 15px;
    font-weight: 600;
    cursor: pointer;
    transition: opacity 0.2s;
  }
  .btn-checkout:hover:not(:disabled) { opacity: 0.9; }
  .btn-checkout:disabled { opacity: 0.5; cursor: not-allowed; }
</style>
