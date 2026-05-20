<template>
  <div id="app">
    <el-container>
      <el-header>
        <nav-bar />
      </el-header>
      <el-main>
        <router-view />
      </el-main>
      <el-footer>
        <div class="footer-content">
          <p>© 2026 校园二手交易平台 | 校园真实好物，低价放心买</p>
        </div>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import NavBar from '@/components/NavBar.vue'
</script>

<style scoped>
#app,
.el-container {
  min-height: 100vh;
  background: var(--surface-page);
}

.el-header {
  background-color: var(--surface-card);
  border-bottom: 1px solid var(--border-soft);
  box-shadow: var(--shadow-sm);
  padding: 0;
  height: 60px !important;
}

.el-main {
  min-height: calc(100vh - 120px);
  padding: 0;
}

.el-footer {
  background-color: #2f2f2f;
  color: #fff;
  text-align: center;
  height: 60px !important;
  display: flex;
  align-items: center;
  justify-content: center;
}

.footer-content {
  font-size: 14px;
  opacity: 0.92;
}
</style>
