<script setup>
defineProps({
  title: {
    type: String,
    required: true,
  },
  description: {
    type: String,
    default: '页面骨架已就绪，业务功能将在后续迭代中接入。',
  },
})
</script>

<template>
  <el-card class="placeholder-card" shadow="never">
    <template #header>
      <div class="placeholder-header">
        <h2>{{ title }}</h2>
        <el-tag type="info" effect="plain" round>待实现</el-tag>
      </div>
    </template>
    <el-empty :description="description" />
  </el-card>
</template>

<style scoped>
.placeholder-card {
  border-radius: 16px;
  border-color: #e5eaf3;
}

.placeholder-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.placeholder-header h2 {
  margin: 0;
  color: #1f2937;
  font-size: 18px;
  font-weight: 600;
}
</style>
