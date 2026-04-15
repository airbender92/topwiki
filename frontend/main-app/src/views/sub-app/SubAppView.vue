<template>
  <div class="sub-app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>子应用</span>
        </div>
      </template>
      <!-- 子应用容器 -->
      <div id="sub-app-container" class="sub-app-wrapper"></div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
// 子应用容器页面
</script>

<style scoped>
.sub-app-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sub-app-wrapper {
  width: 100%;
  min-height: 600px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
}
</style>
