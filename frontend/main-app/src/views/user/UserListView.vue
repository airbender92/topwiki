<template>
  <div class="user-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="handleCreateUser">
            <el-icon><Plus /></el-icon>
            新建用户
          </el-button>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="searchForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 用户列表 -->
      <el-table :data="userList" style="width: 100%">
        <el-table-column prop="id" label="ID" width="180" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
              {{ scope.row.status === 'ACTIVE' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginAt" label="最后登录时间" width="180" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEditUser(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDeleteUser(scope.row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 新建/编辑用户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑用户' : '新建用户'"
      width="500px"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEditing" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="密码" :prop="isEditing ? '' : 'password'">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :disabled="isEditing"
          />
          <template #help>
            {{ isEditing ? '如需修改密码，请输入新密码' : '密码长度至少6位' }}
          </template>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="头像" prop="avatar">
          <el-input v-model="form.avatar" placeholder="请输入头像URL" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { userApi } from '@/api/user'
import type { User, CreateUserRequest, UpdateUserRequest } from '@/types/user'

// 搜索表单
const searchForm = reactive({
  username: '',
  email: ''
})

// 分页信息
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 用户列表
const userList = ref<User[]>([])

// 对话框状态
const dialogVisible = ref(false)
const isEditing = ref(false)
const formRef = ref()

// 表单数据
const form = reactive({
  id: '',
  username: '',
  email: '',
  password: '',
  nickname: '',
  avatar: ''
})

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度在3-50之间', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  nickname: [
    { max: 50, message: '昵称长度不超过50位', trigger: 'blur' }
  ]
}

// 获取用户列表
const getUsers = async () => {
  try {
    const response = await userApi.getUsers({
      page: pagination.page - 1,
      size: pagination.size,
      sort: 'createdAt,desc',
      username: searchForm.username,
      email: searchForm.email
    })
    userList.value = response.data.data.content
    pagination.total = response.data.data.totalElements
  } catch (error) {
    ElMessage.error('获取用户列表失败')
    console.error('获取用户列表失败:', error)
  }
}

// 处理搜索
const handleSearch = () => {
  pagination.page = 1
  getUsers()
}

// 重置搜索
const resetSearch = () => {
  searchForm.username = ''
  searchForm.email = ''
  pagination.page = 1
  getUsers()
}

// 处理分页大小变化
const handleSizeChange = (size: number) => {
  pagination.size = size
  getUsers()
}

// 处理页码变化
const handleCurrentChange = (page: number) => {
  pagination.page = page
  getUsers()
}

// 处理新建用户
const handleCreateUser = () => {
  isEditing.value = false
  form.id = ''
  form.username = ''
  form.email = ''
  form.password = ''
  form.nickname = ''
  form.avatar = ''
  dialogVisible.value = true
}

// 处理编辑用户
const handleEditUser = (user: User) => {
  isEditing.value = true
  form.id = user.id
  form.username = user.username
  form.email = user.email
  form.password = ''
  form.nickname = user.nickname
  form.avatar = user.avatar
  dialogVisible.value = true
}

// 处理删除用户
const handleDeleteUser = async (id: string) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await userApi.deleteUser(id)
    ElMessage.success('删除用户成功')
    getUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除用户失败')
      console.error('删除用户失败:', error)
    }
  }
}

// 处理表单提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    if (isEditing.value) {
      // 编辑用户
      const updateData: UpdateUserRequest = {
        email: form.email,
        nickname: form.nickname,
        avatar: form.avatar
      }
      if (form.password) {
        updateData.password = form.password
      }
      
      await userApi.updateUser(form.id, updateData)
      ElMessage.success('编辑用户成功')
    } else {
      // 新建用户
      const createData: CreateUserRequest = {
        username: form.username,
        email: form.email,
        password: form.password,
        nickname: form.nickname,
        avatar: form.avatar
      }
      
      await userApi.createUser(createData)
      ElMessage.success('新建用户成功')
    }
    
    dialogVisible.value = false
    getUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
      console.error('操作失败:', error)
    }
  }
}

// 页面加载时获取用户列表
onMounted(() => {
  getUsers()
})
</script>

<style scoped>
.user-list-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  width: 100%;
  display: flex;
  justify-content: flex-end;
}
</style>
