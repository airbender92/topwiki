<template>
  <div class="permission-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>权限管理</span>
          <el-button type="primary" @click="handleCreatePermission">
            <el-icon><Plus /></el-icon>
            新建权限
          </el-button>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="权限代码">
          <el-input v-model="searchForm.code" placeholder="请输入权限代码" />
        </el-form-item>
        <el-form-item label="权限名称">
          <el-input v-model="searchForm.name" placeholder="请输入权限名称" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 权限树 -->
      <el-tree
        :data="permissionTree"
        :props="defaultProps"
        node-key="id"
        default-expand-all
        @node-click="handleNodeClick"
      >
        <template #default="{ node, data }">
          <div class="tree-node-content">
            <span>{{ data.name }}</span>
            <span class="node-actions">
              <el-button type="primary" size="small" @click.stop="handleEditPermission(data)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click.stop="handleDeletePermission(data.id)">
                删除
              </el-button>
            </span>
          </div>
        </template>
      </el-tree>
    </el-card>
    
    <!-- 新建/编辑权限对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑权限' : '新建权限'"
      width="500px"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="80px"
      >
        <el-form-item label="权限代码" prop="code">
          <el-input v-model="form.code" placeholder="请输入权限代码" :disabled="isEditing" />
        </el-form-item>
        <el-form-item label="权限名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入权限名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请输入权限描述"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="父权限" prop="parentId">
          <el-select v-model="form.parentId" placeholder="请选择父权限">
            <el-option
              v-for="item in permissionOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="级别" prop="level">
          <el-input v-model.number="form.level" placeholder="请输入权限级别" />
        </el-form-item>
        <el-form-item label="路径" prop="path">
          <el-input v-model="form.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件" prop="component">
          <el-input v-model="form.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="form.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="隐藏">
          <el-switch v-model="form.hidden" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input v-model.number="form.sort" placeholder="请输入排序号" />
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
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { permissionApi } from '@/api/permission'
import type { Permission, CreatePermissionRequest, UpdatePermissionRequest } from '@/types/permission'

// 搜索表单
const searchForm = reactive({
  code: '',
  name: ''
})

// 权限树数据
const permissionTree = ref<Permission[]>([])

// 权限选项（用于父权限选择）
const permissionOptions = ref<{ id: string; name: string }[]>([])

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
  parentId: '',
  level: 1,
  path: '',
  component: '',
  icon: '',
  hidden: false,
  sort: 0
})

// 表单验证规则
const rules = {
  code: [
    { required: true, message: '请输入权限代码', trigger: 'blur' },
    { min: 2, max: 50, message: '权限代码长度在2-50之间', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入权限名称', trigger: 'blur' },
    { min: 2, max: 100, message: '权限名称长度在2-100之间', trigger: 'blur' }
  ],
  level: [
    { required: true, message: '请输入权限级别', trigger: 'blur' },
    { type: 'number', message: '权限级别必须是数字', trigger: 'blur' }
  ],
  sort: [
    { type: 'number', message: '排序号必须是数字', trigger: 'blur' }
  ]
}

// 树节点配置
const defaultProps = {
  children: 'childrenIds',
  label: 'name'
}

// 获取权限树
const getPermissionTree = async () => {
  try {
    const response = await permissionApi.getPermissionTree()
    permissionTree.value = response.data.data
  } catch (error) {
    ElMessage.error('获取权限树失败')
    console.error('获取权限树失败:', error)
  }
}

// 获取所有权限（用于父权限选择）
const getAllPermissions = async () => {
  try {
    const response = await permissionApi.getAllPermissions()
    permissionOptions.value = response.data.data.map((item: Permission) => ({
      id: item.id,
      name: item.name
    }))
  } catch (error) {
    ElMessage.error('获取权限列表失败')
    console.error('获取权限列表失败:', error)
  }
}

// 处理搜索
const handleSearch = () => {
  // 由于权限树已经加载了所有数据，这里可以在前端进行过滤
  // 实际项目中可能需要后端支持搜索
  ElMessage.info('搜索功能待实现')
}

// 重置搜索
const resetSearch = () => {
  searchForm.code = ''
  searchForm.name = ''
  getPermissionTree()
}

// 处理节点点击
const handleNodeClick = (data: Permission) => {
  console.log('点击了节点:', data)
}

// 处理新建权限
const handleCreatePermission = () => {
  isEditing.value = false
  form.id = ''
  form.code = ''
  form.name = ''
  form.description = ''
  form.parentId = ''
  form.level = 1
  form.path = ''
  form.component = ''
  form.icon = ''
  form.hidden = false
  form.sort = 0
  dialogVisible.value = true
}

// 处理编辑权限
const handleEditPermission = (permission: Permission) => {
  isEditing.value = true
  form.id = permission.id
  form.code = permission.code
  form.name = permission.name
  form.description = permission.description
  form.parentId = permission.parentId || ''
  form.level = permission.level
  form.path = permission.path
  form.component = permission.component
  form.icon = permission.icon
  form.hidden = permission.hidden
  form.sort = permission.sort
  dialogVisible.value = true
}

// 处理删除权限
const handleDeletePermission = async (id: string) => {
  try {
    await ElMessageBox.confirm('确定要删除该权限吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await permissionApi.deletePermission(id)
    ElMessage.success('删除权限成功')
    getPermissionTree()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除权限失败')
      console.error('删除权限失败:', error)
    }
  }
}

// 处理表单提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    if (isEditing.value) {
      // 编辑权限
      const updateData: UpdatePermissionRequest = {
        name: form.name,
        description: form.description,
        parentId: form.parentId,
        level: form.level,
        path: form.path,
        component: form.component,
        icon: form.icon,
        hidden: form.hidden,
        sort: form.sort
      }
      
      await permissionApi.updatePermission(form.id, updateData)
      ElMessage.success('编辑权限成功')
    } else {
      // 新建权限
      const createData: CreatePermissionRequest = {
        code: form.code,
        name: form.name,
        description: form.description,
        parentId: form.parentId,
        level: form.level,
        path: form.path,
        component: form.component,
        icon: form.icon,
        hidden: form.hidden,
        sort: form.sort
      }
      
      await permissionApi.createPermission(createData)
      ElMessage.success('新建权限成功')
    }
    
    dialogVisible.value = false
    getPermissionTree()
    getAllPermissions()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
      console.error('操作失败:', error)
    }
  }
}

// 页面加载时获取数据
onMounted(() => {
  getPermissionTree()
  getAllPermissions()
})
</script>

<style scoped>
.permission-list-container {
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

.tree-node-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.node-actions {
  display: flex;
  gap: 8px;
}

.dialog-footer {
  width: 100%;
  display: flex;
  justify-content: flex-end;
}
</style>
