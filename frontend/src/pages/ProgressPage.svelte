<script>
  import { onMount } from 'svelte'
  import { api } from '../lib/api.js'
  import Card from '../components/Card.svelte'
  import Toast from '../components/Toast.svelte'

  let canvases = []
  let loading = true
  let error = ''
  let toastMsg = ''
  let toastType = 'info'
  let showBindModal = false

  let bindForm = { canvasCode: '', canvasName: '', totalRows: 500 }
  let reportMap = {}

  async function loadCanvases() {
    try {
      loading = true
      canvases = await api.getCanvases()
      canvases.forEach(c => { reportMap[c.id] = c.completedRows || 0 })
    } catch (e) {
      error = e.message
    } finally {
      loading = false
    }
  }

  async function bindCanvas() {
    try {
      if (!bindForm.canvasCode || !bindForm.canvasName) {
        showToast('请填写画布编号和名称', 'error')
        return
      }
      await api.bindCanvas(bindForm)
      showToast('绑定成功！', 'success')
      showBindModal = false
      bindForm = { canvasCode: '', canvasName: '', totalRows: 500 }
      loadCanvases()
    } catch (e) {
      showToast(e.message, 'error')
    }
  }

  async function reportProgress(canvas) {
    try {
      const rows = reportMap[canvas.id]
      if (rows == null || rows < 0) {
        showToast('请输入有效的完成行数', 'error')
        return
      }
      await api.reportProgress({ canvasCode: canvas.canvasCode, completedRows: rows })
      showToast('上报成功！补包已自动生成', 'success')
      loadCanvases()
    } catch (e) {
      showToast(e.message, 'error')
    }
  }

  function showToast(msg, type) {
    toastMsg = msg
    toastType = type
    setTimeout(() => { toastMsg = '' }, 3000)
  }

  function statusText(s) {
    return { ACTIVE: '订阅中', CANCELLED: '已取消' }[s] || s
  }

  onMount(loadCanvases)
</script>

<Toast message={toastMsg} type={toastType} />

<Card title="📊 进度上报">
  <div class="toolbar">
    <button class="btn-primary" on:click={() => showBindModal = true}>+ 绑定新画布</button>
    <p class="hint">每周上报完成行数，系统自动计算并生成应补钻包</p>
  </div>

  {#if canvases.length === 0 && !loading}
    <div class="empty">暂无画布，点击上方按钮绑定</div>
  {/if}

  <div class="canvas-list">
    {#each canvases as canvas}
      <div class="canvas-item">
        <div class="canvas-header">
          <div class="canvas-title">
            <h3>{canvas.canvasName}</h3>
            <span class="canvas-code">编号: {canvas.canvasCode}</span>
          </div>
          <span class="status" class:active={canvas.status === 'ACTIVE'}>{statusText(canvas.status)}</span>
        </div>

        <div class="progress-section">
          <div class="progress-bar">
            <div class="progress-fill" style="width: {Math.min(canvas.progressPercent, 100)}%"></div>
          </div>
          <div class="progress-info">
            <span>{canvas.completedRows} / {canvas.totalRows} 行</span>
            <span class="percent">{canvas.progressPercent}%</span>
          </div>
        </div>

        {#if canvas.status === 'ACTIVE'}
          <div class="report-row">
            <label>本周完成行数：</label>
            <input
              type="number"
              min={canvas.completedRows || 0}
              max={canvas.totalRows}
              bind:value={reportMap[canvas.id]}
            />
            <button class="btn-primary btn-small" on:click={() => reportProgress(canvas)}>上报进度</button>
          </div>
        {/if}

        {#if canvas.lastReportDate}
          <div class="last-report">上次上报: {canvas.lastReportDate}</div>
        {/if}
      </div>
    {/each}
  </div>
</Card>

{#if showBindModal}
  <div class="modal-overlay" on:click={() => showBindModal = false}>
    <div class="modal" on:click|stopPropagation>
      <h3>绑定新画布</h3>
      <div class="form-group">
        <label>画布编号 *</label>
        <input bind:value={bindForm.canvasCode} placeholder="如: CV-2024-003" />
      </div>
      <div class="form-group">
        <label>画布名称 *</label>
        <input bind:value={bindForm.canvasName} placeholder="如: 清明上河图" />
      </div>
      <div class="form-group">
        <label>总行数</label>
        <input type="number" bind:value={bindForm.totalRows} />
      </div>
      <div class="modal-actions">
        <button class="btn-secondary" on:click={() => showBindModal = false}>取消</button>
        <button class="btn-primary" on:click={bindCanvas}>确认绑定</button>
      </div>
    </div>
  </div>
{/if}

<style>
  .toolbar {
    padding: 20px 24px;
    display: flex;
    align-items: center;
    gap: 16px;
    flex-wrap: wrap;
  }
  .hint {
    color: #909399;
    font-size: 13px;
  }
  .empty {
    padding: 40px;
    text-align: center;
    color: #909399;
  }
  .canvas-list {
    padding: 0 24px 24px;
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  .canvas-item {
    border: 1px solid #ebeef5;
    border-radius: 10px;
    padding: 20px;
  }
  .canvas-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 14px;
  }
  .canvas-title h3 {
    font-size: 16px;
    margin-bottom: 4px;
  }
  .canvas-code {
    color: #909399;
    font-size: 13px;
  }
  .status {
    padding: 4px 10px;
    border-radius: 20px;
    font-size: 12px;
    background: #f4f4f5;
    color: #909399;
  }
  .status.active {
    background: #f0f9eb;
    color: #67c23a;
  }
  .progress-section {
    margin-bottom: 14px;
  }
  .progress-bar {
    height: 8px;
    background: #ebeef5;
    border-radius: 4px;
    overflow: hidden;
    margin-bottom: 8px;
  }
  .progress-fill {
    height: 100%;
    background: linear-gradient(90deg, #667eea, #764ba2);
    border-radius: 4px;
    transition: width 0.3s;
  }
  .progress-info {
    display: flex;
    justify-content: space-between;
    font-size: 13px;
    color: #606266;
  }
  .percent {
    font-weight: 600;
    color: #667eea;
  }
  .report-row {
    display: flex;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;
    padding: 12px;
    background: #f5f7fa;
    border-radius: 8px;
  }
  .report-row label {
    font-size: 14px;
  }
  .report-row input {
    padding: 8px 12px;
    border: 1px solid #dcdfe6;
    border-radius: 6px;
    width: 120px;
    font-size: 14px;
  }
  .last-report {
    margin-top: 10px;
    font-size: 12px;
    color: #909399;
  }
  .btn-primary {
    padding: 10px 20px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    border: none;
    border-radius: 8px;
    font-size: 14px;
    cursor: pointer;
    transition: opacity 0.2s;
  }
  .btn-primary:hover { opacity: 0.9; }
  .btn-primary:disabled { opacity: 0.5; cursor: not-allowed; }
  .btn-small { padding: 7px 14px; font-size: 13px; }
  .btn-secondary {
    padding: 10px 20px;
    background: white;
    color: #606266;
    border: 1px solid #dcdfe6;
    border-radius: 8px;
    font-size: 14px;
    cursor: pointer;
  }
  .modal-overlay {
    position: fixed;
    inset: 0;
    background: rgba(0,0,0,0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 1000;
  }
  .modal {
    background: white;
    padding: 24px;
    border-radius: 12px;
    width: 90%;
    max-width: 420px;
  }
  .modal h3 {
    margin-bottom: 20px;
  }
  .form-group {
    margin-bottom: 16px;
  }
  .form-group label {
    display: block;
    font-size: 14px;
    margin-bottom: 6px;
    color: #606266;
  }
  .form-group input {
    width: 100%;
    padding: 10px 12px;
    border: 1px solid #dcdfe6;
    border-radius: 6px;
    font-size: 14px;
  }
  .modal-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 20px;
  }
</style>
