<script>
  import { onMount } from 'svelte'
  import { api } from '../lib/api.js'
  import Card from '../components/Card.svelte'
  import Toast from '../components/Toast.svelte'

  let user = null
  let nextPackages = []
  let canvases = []
  let loading = true
  let error = ''
  let toastMsg = ''
  let toastType = 'info'

  async function load() {
    try {
      loading = true
      ;[user, nextPackages, canvases] = await Promise.all([
        api.getUser(),
        api.getNextPackages(),
        api.getCanvases()
      ])
    } catch (e) {
      error = e.message
    } finally {
      loading = false
    }
  }

  async function cancelSubscription(canvasId, canvasName) {
    if (!confirm(`确定取消画布「${canvasName}」的订阅吗？存在在途包裹时将无法取消。`)) return
    try {
      await api.cancelSubscription(canvasId)
      showToast('订阅已取消', 'success')
      load()
    } catch (e) {
      showToast(e.message, 'error')
    }
  }

  function showToast(msg, type) {
    toastMsg = msg; toastType = type
    setTimeout(() => { toastMsg = '' }, 3000)
  }

  onMount(load)
</script>

<Toast message={toastMsg} type={toastType} />

<div class="grid">
  <Card title="👤 账户信息">
    {#if user}
      <div class="user-info">
        <div class="avatar">{user.username.charAt(0).toUpperCase()}</div>
        <div class="info-list">
          <div class="info-row">
            <span class="label">用户名</span>
            <span class="value">{user.username}</span>
          </div>
          <div class="info-row">
            <span class="label">收货人</span>
            <span class="value">{user.receiverName}</span>
          </div>
          <div class="info-row">
            <span class="label">联系电话</span>
            <span class="value masked">{user.maskedReceiverPhone}</span>
          </div>
          <div class="info-row">
            <span class="label">收货地址</span>
            <span class="value">{user.address}</span>
          </div>
        </div>
      </div>
    {/if}
  </Card>

  <Card title="📅 下次预计补包">
    {#if nextPackages.length === 0 && !loading}
      <div class="empty">暂无待补包，完成进度后将自动生成</div>
    {:else}
      <div class="package-list">
        {#each nextPackages as pkg}
          <div class="next-pkg">
            <div class="pkg-header">
              <span class="pkg-name">{pkg.canvasName}</span>
              <span class="pkg-code">{pkg.canvasCode}</span>
            </div>
            <div class="pkg-detail">
              第 <b>{pkg.nextStartRow}</b> - <b>{pkg.nextEndRow}</b> 行 ·
              约 <b>{pkg.estimatedDrillCount.toLocaleString()}</b> 颗钻
            </div>
            <div class="pkg-ship">
              <span class="ship-icon">🚚</span>
              预计发货: {pkg.estimatedShipDate}
            </div>
          </div>
        {/each}
      </div>
    {/if}
  </Card>

  <Card title="🎨 我的画布">
    <div class="canvas-manage">
      {#each canvases as canvas}
        <div class="canvas-row">
          <div class="canvas-info">
            <div class="c-name">{canvas.canvasName}</div>
            <div class="c-code">{canvas.canvasCode} · {canvas.totalRows} 行 · 进度 {canvas.progressPercent}%</div>
          </div>
          {#if canvas.status === 'ACTIVE'}
            <button class="btn-danger" on:click={() => cancelSubscription(canvas.id, canvas.canvasName)}>
              取消订阅
            </button>
          {:else}
            <span class="tag-cancelled">已取消</span>
          {/if}
        </div>
      {/each}
    </div>
  </Card>
</div>

<style>
  .grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(360px, 1fr));
    gap: 20px;
  }
  .user-info {
    padding: 8px 24px 24px;
    display: flex;
    gap: 20px;
    align-items: center;
  }
  .avatar {
    width: 64px;
    height: 64px;
    border-radius: 50%;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    font-size: 26px;
    font-weight: 600;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }
  .info-list {
    flex: 1;
  }
  .info-row {
    display: flex;
    padding: 8px 0;
    border-bottom: 1px solid #f5f5f5;
    font-size: 14px;
  }
  .info-row:last-child { border-bottom: none; }
  .label {
    width: 80px;
    color: #909399;
  }
  .value {
    color: #303133;
    flex: 1;
  }
  .masked {
    font-family: monospace;
    letter-spacing: 1px;
  }
  .empty {
    padding: 30px;
    text-align: center;
    color: #909399;
  }
  .package-list {
    padding: 0 24px 24px;
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  .next-pkg {
    padding: 14px 16px;
    border: 1px solid #ebeef5;
    border-radius: 10px;
    background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf3 100%);
  }
  .pkg-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 8px;
  }
  .pkg-name { font-weight: 600; font-size: 15px; }
  .pkg-code { font-size: 12px; color: #909399; font-family: monospace; }
  .pkg-detail { font-size: 13px; color: #606266; margin-bottom: 8px; }
  .pkg-detail b { color: #667eea; }
  .pkg-ship {
    font-size: 13px;
    color: #67c23a;
    font-weight: 500;
  }
  .ship-icon { margin-right: 4px; }
  .canvas-manage {
    padding: 0 24px 24px;
    display: flex;
    flex-direction: column;
    gap: 10px;
  }
  .canvas-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 14px 16px;
    border: 1px solid #ebeef5;
    border-radius: 8px;
  }
  .c-name { font-weight: 600; margin-bottom: 4px; }
  .c-code { font-size: 12px; color: #909399; }
  .btn-danger {
    padding: 7px 14px;
    background: white;
    color: #f56c6c;
    border: 1px solid #fbc4c4;
    border-radius: 6px;
    font-size: 13px;
    cursor: pointer;
    transition: all 0.2s;
  }
  .btn-danger:hover {
    background: #fef0f0;
  }
  .tag-cancelled {
    padding: 4px 10px;
    background: #f4f4f5;
    color: #909399;
    border-radius: 4px;
    font-size: 12px;
  }
</style>
