<template>
  <div class="project-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>项目管理</span>
          <el-button type="primary" @click="handleCreateProject">
            <el-icon><Plus /></el-icon>
            新建项目
          </el-button>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目代码">
          <el-input v-model="searchForm.code" placeholder="请输入项目代码" />
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.name" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 项目列表 -->
      <el-table :data="projectList" style="width: 100%">
        <el-table-column prop="id" label="ID" width="180" />
        <el-table-column prop="code" label="项目代码" />
        <el-table-column prop="name" label="项目名称" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="subAppEntry" label="子应用入口" />
        <el-table-column prop="activeRule" label="激活规则" />
        <el-table-column prop="enabled" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.enabled ? 'success' : 'danger'">
              {{ scope.row.enabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEditProject(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDeleteProject(scope.row.id)">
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
    
    <!-- 新建/编辑项目对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑项目' : '新建项目'"
      width="600px"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
      >
        <el-form-item label="项目代码" prop="code">
          <el-input v-model="form.code" placeholder="请输入项目代码" :disabled="isEditing" />
        </el-form-item>
        <el-form-item label="项目名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请输入项目描述"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="子应用入口" prop="subAppEntry">
          <el-input v-model="form.subAppEntry" placeholder="请输入子应用入口地址" />
        </el-form-item>
        <el-form-item label="激活规则" prop="activeRule">
          <el-input v-model="form.activeRule" placeholder="请输入激活规则" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.enabled" />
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
import { projectApi } from '@/api/project'
import type { Project, CreateProjectRequest, UpdateProjectRequest } from '@/types/project'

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

// 项目列表
const projectList = ref<Project[]>([])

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
  subAppEntry: '',
  activeRule: '',
  enabled: true
})

// 表单验证规则
const rules = {
  code: [
    { required: true, message: '请输入项目代码', trigger: 'blur' },
    { min: 2, max: 50, message: '项目代码长度在2-50之间', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入项目名称', trigger: 'blur' },
    { min: 2, max: 100, message: '项目名称长度在2-100之间', trigger: 'blur' }
  ],
  subAppEntry: [
    { required: true, message: '请输入子应用入口地址', trigger: 'blur' }
  ],
  activeRule: [
    { required: true, message: '请输入激活规则', trigger: 'blur' }
  ]
}

// 获取项目列表
const getProjects = async () => {
  try {
    const response = await projectApi.getProjects({
      page: pagination.page - 1,
      size: pagination.size,
      sort: 'createdAt,desc',
      code: searchForm.code,
      name: searchForm.name
    })
    projectList.value = response.data.data.content
    pagination.total = response.data.data.totalElements
  } catch (error) {
    ElMessage.error('获取项目列表失败')
    console.error('获取项目列表失败:', error)
  }
}

// 处理搜索
const handleSearch = () => {
  pagination.page = 1
  getProjects()
}

// 重置搜索
const resetSearch = () => {
  searchForm.code = ''
  searchForm.name = ''
  pagination.page = 1
  getProjects()
}

// 处理分页大小变化
const handleSizeChange = (size: number) => {
  pagination.size = size
  getProjects()
}

// 处理页码变化
const handleCurrentChange = (page: number) => {
  pagination.page = page
  getProjects()
}

// 处理新建项目
const handleCreateProject = () => {
  isEditing.value = false
  form.id = ''
  form.code = ''
  form.name = ''
  form.description = ''
  form.subAppEntry = ''
  form.activeRule = ''
  form.enabled = true
  dialogVisible.value = true
}

// 处理编辑项目
const handleEditProject = (project: Project) => {
  isEditing.value = true
  form.id = project.id
  form.code = project.code
  form.name = project.name
  form.description = project.description
  form.subAppEntry = project.subAppEntry
  form.activeRule = project.activeRule
  form.enabled = project.enabled
  dialogVisible.value = true
}

// 处理删除项目
const handleDeleteProject = async (id: string) => {
  try {
    await ElMessageBox.confirm('确定要删除该项目吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await projectApi.deleteProject(id)
    ElMessage.success('删除项目成功')
    getProjects()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除项目失败')
      console.error('删除项目失败:', error)
    }
  }
}

// 处理表单提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    if (isEditing.value) {
      // 编辑项目
      const updateData: UpdateProjectRequest = {
        name: form.name,
        description: form.description,
        subAppEntry: form.subAppEntry,
        activeRule: form.activeRule,
        enabled: form.enabled
      }
      
      await projectApi.updateProject(form.id, updateData)
      ElMessage.success('编辑项目成功')
    } else {
      // 新建项目
      const createData: CreateProjectRequest = {
        code: form.code,
        name: form.name,
        description: form.description,
        subAppEntry: form.subAppEntry,
        activeRule: form.activeRule,
        enabled: form.enabled
      }
      
      await projectApi.createProject(createData)
      ElMessage.success('新建项目成功')
    }
    
    dialogVisible.value = false
    getProjects()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
      console.error('操作失败:', error)
    }
  }
}

// 页面加载时获取项目列表
onMounted(() => {
  getProjects()
})
</script>

<style scoped>
.project-list-container {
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
