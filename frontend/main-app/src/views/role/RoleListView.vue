<template>
  <div class="role-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button type="primary" @click="handleCreateRole">
            <el-icon><Plus /></el-icon>
            新建角色
          </el-button>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="角色代码">
          <el-input v-model="searchForm.code" placeholder="请输入角色代码" />
        </el-form-item>
        <el-form-item label="角色名称">
          <el-input v-model="searchForm.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 角色列表 -->
      <el-table :data="roleList" style="width: 100%">
        <el-table-column prop="id" label="ID" width="180" />
        <el-table-column prop="code" label="角色代码" />
        <el-table-column prop="name" label="角色名称" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="isSystem" label="系统角色" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isSystem ? 'primary' : 'info'">
              {{ scope.row.isSystem ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEditRole(scope.row)">
              编辑
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              @click="handleDeleteRole(scope.row)"
              :disabled="scope.row.isSystem"
            >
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
    
    <!-- 新建/编辑角色对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑角色' : '新建角色'"
      width="500px"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="80px"
      >
        <el-form-item label="角色代码" prop="code">
          <el-input v-model="form.code" placeholder="请输入角色代码" :disabled="isEditing" />
        </el-form-item>
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请输入角色描述"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="系统角色" v-if="!isEditing">
          <el-switch v-model="form.isSystem" />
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
import { roleApi } from '@/api/role'
import type { Role, CreateRoleRequest, UpdateRoleRequest } from '@/types/role'

// 搜索表单
const searchForm = reactive({
  code: '',
  name: ''
})

// 分页信息
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 角色列表
const roleList = ref<Role[]>([])

// 对话框状态
const dialogVisible = ref(false)
const isEditing = ref(false)
const formRef = ref()

// 表单数据
const form = reactive({
  id: '',
  code: '',
  name: '',
  description: '',
  isSystem: false
})

// 表单验证规则
const rules = {
  code: [
    { required: true, message: '请输入角色代码', trigger: 'blur' },
    { min: 2, max: 50, message: '角色代码长度在2-50之间', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 100, message: '角色名称长度在2-100之间', trigger: 'blur' }
  ],
  description: [
    { max: 255, message: '描述长度不超过255位', trigger: 'blur' }
  ]
}

// 获取角色列表
const getRoles = async () => {
  try {
    const response = await roleApi.getRoles({
      page: pagination.page - 1,
      size: pagination.size,
      sort: 'createdAt,desc',
      code: searchForm.code,
      name: searchForm.name
    })
    roleList.value = response.data.data.content
    pagination.total = response.data.data.totalElements
  } catch (error) {
    ElMessage.error('获取角色列表失败')
    console.error('获取角色列表失败:', error)
  }
}

// 处理搜索
const handleSearch = () => {
  pagination.page = 1
  getRoles()
}

// 重置搜索
const resetSearch = () => {
  searchForm.code = ''
  searchForm.name = ''
  pagination.page = 1
  getRoles()
}

// 处理分页大小变化
const handleSizeChange = (size: number) => {
  pagination.size = size
  getRoles()
}

// 处理页码变化
const handleCurrentChange = (page: number) => {
  pagination.page = page
  getRoles()
}

// 处理新建角色
const handleCreateRole = () => {
  isEditing.value = false
  form.id = ''
  form.code = ''
  form.name = ''
  form.description = ''
  form.isSystem = false
  dialogVisible.value = true
}

// 处理编辑角色
const handleEditRole = (role: Role) => {
  isEditing.value = true
  form.id = role.id
  form.code = role.code
  form.name = role.name
  form.description = role.description
  form.isSystem = role.isSystem
  dialogVisible.value = true
}

// 处理删除角色
const handleDeleteRole = async (role: Role) => {
  if (role.isSystem) {
    ElMessage.warning('系统角色不能删除')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除该角色吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await roleApi.deleteRole(role.id)
    ElMessage.success('删除角色成功')
    getRoles()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除角色失败')
      console.error('删除角色失败:', error)
    }
  }
}

// 处理表单提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    if (isEditing.value) {
      // 编辑角色
      const updateData: UpdateRoleRequest = {
        name: form.name,
        description: form.description
      }
      
      await roleApi.updateRole(form.id, updateData)
      ElMessage.success('编辑角色成功')
    } else {
      // 新建角色
      const createData: CreateRoleRequest = {
        code: form.code,
        name: form.name,
        description: form.description,
        isSystem: form.isSystem
      }
      
      await roleApi.createRole(createData)
      ElMessage.success('新建角色成功')
    }
    
    dialogVisible.value = false
    getRoles()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
      console.error('操作失败:', error)
    }
  }
}

// 页面加载时获取角色列表
onMounted(() => {
  getRoles()
})
</script>

<style scoped>
.role-list-container {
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
