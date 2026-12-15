<script setup>
const stack = ['Vue 3', 'Vite', 'Element Plus', 'Pinia', 'Vue Router', 'Axios', 'ECharts']
</script>

<template>
  <main class="home-view">
    <el-card class="welcome-card" shadow="never">
      <p class="eyebrow">CAMPUS RUNNER</p>
      <h1>校园跑腿代取平台</h1>
      <p class="description">
        前端工程骨架已就绪，登录、下单、接单与统计等业务模块将在后续步骤中接入。
      </p>
      <div class="stack">
        <el-tag v-for="item in stack" :key="item" effect="plain" round>{{ item }}</el-tag>
      </div>
    </el-card>
  </main>
</template>

<style scoped>
.home-view {
  display: grid;
  place-items: center;
  min-height: 100vh;
  padding: 24px;
}

.welcome-card {
  width: min(680px, 100%);
  padding: 24px 12px;
  text-align: center;
  border-radius: 16px;
}

.eyebrow {
  margin: 0 0 8px;
  color: #2563eb;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.18em;
}

h1 {
  margin: 0;
  color: #1f2937;
  font-size: clamp(26px, 4vw, 36px);
}

.description {
  max-width: 520px;
  margin: 16px auto 24px;
  color: #6b7280;
  line-height: 1.8;
}

.stack {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 8px;
}
</style>
