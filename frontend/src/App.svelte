<script>
  import { Router, Link, Route } from 'svelte-routing'
  import Layout from './components/Layout.svelte'
  import ProgressPage from './pages/ProgressPage.svelte'
  import CartPage from './pages/CartPage.svelte'
  import AccountPage from './pages/AccountPage.svelte'
  import OrdersPage from './pages/OrdersPage.svelte'
</script>

<Router>
  <Layout>
    <Route path="/" component={ProgressPage} />
    <Route path="/cart" component={CartPage} />
    <Route path="/orders" component={OrdersPage} />
    <Route path="/account" component={AccountPage} />
  </Layout>
</Router>

<style>
  :global(*) {
    box-sizing: border-box;
    margin: 0;
    padding: 0;
  }
  :global(body) {
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'PingFang SC', 'Microsoft YaHei', sans-serif;
    background: #f5f7fa;
    color: #303133;
  }
  :global(a) {
    text-decoration: none;
    color: inherit;
  }
</style>
