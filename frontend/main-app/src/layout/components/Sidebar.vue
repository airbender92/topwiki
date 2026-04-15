<template>
  <div class="sidebar-container">
    <div class="logo">
      <span v-if="!collapsed" class="logo-text">TopWiki IAM</span>
      <span v-else class="logo-text-short">TW</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      :collapse="collapsed"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#ffffff"
      router
    >
      <el-menu-item index="/dashboard">
        <el-icon><Odometer /></el-icon>
        <template #title>Dashboard</template>
      </el-menu-item>
      <el-menu-item index="/users">
        <el-icon><User /></el-icon>
        <template #title>用户管理</template>
      </el-menu-item>
      <el-menu-item index="/roles">
        <el-icon><Avatar /></el-icon>
        <template #title>角色管理</template>
      </el-menu-item>
      <el-menu-item index="/permissions">
        <el-icon><Lock /></el-icon>
        <template #title>权限管理</template>
      </el-menu-item>
      <el-menu-item index="/projects">
        <el-icon><Briefcase /></el-icon>
        <template #title>项目管理</template>
      </el-menu-item>
      <el-menu-item index="/sub-app">
        <el-icon><Grid /></el-icon>
        <template #title>子应用</template>
      </el-menu-item>
      <el-menu-item index="/sub-app-1">
        <el-icon><Monitor /></el-icon>
        <template #title>子应用 Dashboard</template>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Odometer, User, Avatar, Lock, Grid, Briefcase, Monitor } from '@element-plus/icons-vue'

defineProps<{
  collapsed: boolean
}>()

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style lang="scss" scoped>
.sidebar-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 1px;
}

.logo-text-short {
  font-size: 20px;
  font-weight: 700;
}

.el-menu {
  border-right: none;
  flex: 1;
}
</style>
