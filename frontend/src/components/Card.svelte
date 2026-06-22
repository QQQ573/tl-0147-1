<script>
  export let title
  export let loading = false
  export let error = ''
</script>

<div class="card">
  <div class="card-header">
    <h2>{title}</h2>
  </div>
  {#if loading}
    <div class="loading">加载中...</div>
  {:else if error}
    <div class="error">{error}</div>
  {:else}
    <slot />
  {/if}
</div>

<style>
  .card {
    background: white;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0,0,0,0.05);
    overflow: hidden;
    margin-bottom: 20px;
  }
  .card-header {
    padding: 20px 24px;
    border-bottom: 1px solid #f0f0f0;
  }
  .card-header h2 {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
  }
  .loading, .error {
    padding: 40px;
    text-align: center;
    color: #909399;
  }
  .error {
    color: #f56c6c;
  }
</style>
