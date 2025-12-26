<template>
  <div class="user-management">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
        </div>
      </template>
      
      <!-- 用户列表表格 -->
      <el-table :data="userList" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="用户ID" width="80" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column label="当前角色" width="150">
          <template #default="scope">
            <el-tag :type="scope.row.isAdmin ? 'danger' : 'primary'">
              {{ scope.row.isAdmin ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="active" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.active ? 'success' : 'info'">
              {{ scope.row.active ? '激活' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-switch
              v-model="scope.row.isAdmin"
              active-text="管理员"
              inactive-text="普通用户"
              @change="handleRoleChange(scope.row)"
              :disabled="scope.row.id === currentUserId"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllUsers, updateUserRole } from '../api/User'

// 响应式数据
const userList = ref([])
const loading = ref(false)
const currentUserId = ref(null)

// 获取当前用户ID
const getCurrentUserId = () => {
  const user = JSON.parse(localStorage.getItem('user'))
  if (user) {
    currentUserId.value = user.id
  }
}

// 获取用户列表
const fetchUserList = async () => {
  loading.value = true
  try {
    const response = await getAllUsers()
    if (response.data.code === 200) {
      userList.value = response.data.data.map(user => ({
        ...user,
        isAdmin: user.roles && user.roles.some(role => role.role === 'ROLE_admin')
      }))
    } else {
      ElMessage.error(response.data.msg || '获取用户列表失败')
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

// 处理角色变更
const handleRoleChange = async (user) => {
  const action = user.isAdmin ? '分配管理员权限' : '撤销管理员权限'
  
  try {
    await ElMessageBox.confirm(
      `确定要${action}给用户 "${user.username}" 吗？`,
      '权限设置',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    const response = await updateUserRole(user.id, user.isAdmin)
    if (response.data.code === 200) {
      ElMessage.success(response.data.msg || `${action}成功`)
      // 重新获取用户列表以确保数据同步
      await fetchUserList()
    } else {
      // 如果操作失败，恢复开关状态
      user.isAdmin = !user.isAdmin
      ElMessage.error(response.data.msg || `${action}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      // 如果操作失败，恢复开关状态
      user.isAdmin = !user.isAdmin
      console.error('更新用户角色失败:', error)
      ElMessage.error(`${action}失败`)
    } else {
      // 用户取消操作，恢复开关状态
      user.isAdmin = !user.isAdmin
    }
  }
}

// 组件挂载时执行
onMounted(() => {
  getCurrentUserId()
  fetchUserList()
})
</script>

<style scoped>
.user-management {
  padding: 20px;
}

.box-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  font-size: 18px;
}

.el-table {
  margin-top: 20px;
}

.el-switch {
  --el-switch-on-color: #f56c6c;
  --el-switch-off-color: #409eff;
}
</style>