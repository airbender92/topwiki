<template>
  <div class="dashboard">
    <h2>Dashboard</h2>
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>User Info</template>
          <el-descriptions :column="1" size="small">
            <el-descriptions-item label="Username">
              {{ userStore.userInfo?.username }}
            </el-descriptions-item>
            <el-descriptions-item label="Email">
              {{ userStore.userInfo?.email }}
            </el-descriptions-item>
            <el-descriptions-item label="Nickname">
              {{ userStore.userInfo?.nickname }}
            </el-descriptions-item>
            <el-descriptions-item label="Roles">
              <el-tag
                v-for="role in userStore.userInfo?.roles"
                :key="role"
                size="small"
                style="margin-right: 4px;"
              >
                {{ role }}
              </el-tag>
              <span v-if="!userStore.userInfo?.roles?.length">-</span>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>System Info</template>
          <el-descriptions :column="1" size="small">
            <el-descriptions-item label="Platform">TopWiki IAM</el-descriptions-item>
            <el-descriptions-item label="Version">1.0.0</el-descriptions-item>
            <el-descriptions-item label="Auth">JWT + Token</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>Quick Actions</template>
          <div style="display: flex; flex-direction: column; gap: 10px;">
            <el-button type="primary" plain disabled>User Management (coming soon)</el-button>
            <el-button type="success" plain disabled>Role Management (coming soon)</el-button>
            <el-button type="warning" plain disabled>Permission Management (coming soon)</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { useUserStore } from '@/store/modules/user'

const userStore = useUserStore()
</script>

<style lang="scss" scoped>
.dashboard {
  h2 {
    color: #303133;
  }
}
</style>
