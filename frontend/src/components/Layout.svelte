<script>
  import { Link, useLocation } from 'svelte-routing'

  let { pathname } = useLocation()

  const navItems = [
    { path: '/', label: '进度上报', icon: '📊' },
    { path: '/cart', label: '补包购物车', icon: '🛒' },
    { path: '/orders', label: '我的订单', icon: '📦' },
    { path: '/account', label: '账户中心', icon: '👤' }
  ]
</script>

<div class="app">
  <header class="header">
    <div class="header-inner">
      <h1 class="logo">🎨 大图分月贴 · 补钻订阅</h1>
      <nav class="nav">
        {#each navItems as item}
          <Link to={item.path} class="nav-item" class:active={pathname === item.path}>
            <span class="icon">{item.icon}</span>
            <span>{item.label}</span>
          </Link>
        {/each}
      </nav>
    </div>
  </header>

  <main class="main">
    <slot />
  </main>

  <footer class="footer">
    <p>© 2024 材料商大图分月贴补钻服务</p>
  </footer>
</div>

<style>
  .app {
    min-height: 100vh;
    display: flex;
    flex-direction: column;
  }
  .header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    padding: 0;
    box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  }
  .header-inner {
    max-width: 1200px;
    margin: 0 auto;
    padding: 16px 24px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 16px;
  }
  .logo {
    font-size: 20px;
    font-weight: 600;
  }
  .nav {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
  }
  .nav-item {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 10px 18px;
    border-radius: 8px;
    font-size: 14px;
    transition: all 0.2s;
    opacity: 0.85;
  }
  .nav-item:hover {
    background: rgba(255,255,255,0.15);
    opacity: 1;
  }
  .nav-item.active {
    background: rgba(255,255,255,0.25);
    opacity: 1;
    font-weight: 500;
  }
  .icon {
    font-size: 16px;
  }
  .main {
    flex: 1;
    max-width: 1200px;
    width: 100%;
    margin: 0 auto;
    padding: 24px;
  }
  .footer {
    text-align: center;
    padding: 20px;
    color: #909399;
    font-size: 13px;
    border-top: 1px solid #ebeef5;
    background: white;
  }
</style>
