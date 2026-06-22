<script>
  export let message = ''
  export let type = 'info'
</script>

{#if message}
  <div class="toast" class:success={type === 'success'} class:error={type === 'error'}>
    {message}
  </div>
{/if}

<style>
  .toast {
    padding: 12px 20px;
    border-radius: 8px;
    margin-bottom: 16px;
    font-size: 14px;
    background: #ebf5ff;
    color: #409eff;
    border: 1px solid #d9ecff;
  }
  .toast.success {
    background: #f0f9eb;
    color: #67c23a;
    border-color: #e1f3d8;
  }
  .toast.error {
    background: #fef0f0;
    color: #f56c6c;
    border-color: #fde2e2;
  }
</style>
