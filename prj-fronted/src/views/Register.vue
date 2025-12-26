<template>
  <div class="register-container">
    <div class="register-form">
      <h2>用户注册</h2>
      <el-form :model="registerForm" :rules="rules" ref="registerFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="registerForm.username" 
            placeholder="请输入用户名"
            :disabled="loading"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="registerForm.password" 
            type="password" 
            placeholder="请输入密码"
            :disabled="loading"
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input 
            v-model="registerForm.confirmPassword" 
            type="password" 
            placeholder="请再次输入密码"
            :disabled="loading"
          />
        </el-form-item>
        
        <!-- 管理员权限授予功能，仅在管理员登录时显示 -->
        <el-form-item label="权限设置" v-if="isAdmin">
          <el-checkbox v-model="registerForm.isAdmin" :disabled="loading">
            赋予管理员权限
          </el-checkbox>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            @click="submitForm" 
            :loading="loading" 
            class="submit-btn"
          >
            注册
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-link">
        已有账号？<router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import * as UserApi from '../api/User'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()

// 注册表单数据
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  isAdmin: false  // 新增：是否为管理员
})

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度应在3-20个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应在6-20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      }, 
      trigger: 'blur' 
    }
  ]
}

const registerFormRef = ref()
const loading = ref(false)
const isAdmin = ref(false)
const currentUser = ref(null)

// 检查当前用户是否为管理员
const checkAdminStatus = () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    currentUser.value = user
    // 检查用户角色
    if (user.roles && Array.isArray(user.roles)) {
      isAdmin.value = user.roles.some(role => role.role === 'ROLE_admin')
    } else {
      // 如果用户信息中没有角色信息，尝试从token获取
      isAdmin.value = false
    }
  }
}

// 提交注册表单
const submitForm = () => {
  registerFormRef.value.validate((valid) => {
    if (valid) {
      loading.value = true
      
      // 创建用于发送的用户对象
      const userToSend = {
        ...registerForm
      }
      delete userToSend.confirmPassword // 不发送确认密码字段
      
      UserApi.register(userToSend)
        .then(response => {
          if (response.data.code === 200) {
            ElMessage.success(response.data.msg || '注册成功')
            // 注册成功后跳转到登录页
            setTimeout(() => {
              router.push('/login')
            }, 1000)
          } else {
            ElMessage.error(response.data.msg || '注册失败')
          }
        })
        .catch(error => {
          console.error('注册失败:', error)
          ElMessage.error(error.response?.data?.msg || error.message || '注册失败')
        })
        .finally(() => {
          loading.value = false
        })
    } else {
      ElMessage.warning('请填写完整的注册信息')
      return false
    }
  })
}

onMounted(() => {
  checkAdminStatus()
})
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 120px);
  background-color: var(--bg-base);
  padding: 20px;
  flex: 1;
}

.register-form {
  background: var(--white-card);
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px var(--border-lighter);
  width: 400px;
  max-width: 90%;
  border: 1px solid var(--border-base);
}

.register-form h2 {
  text-align: center;
  margin-bottom: 20px;
  color: var(--text-primary);
  font-weight: 600;
}

.submit-btn {
  width: 100%;
  margin-top: 10px;
}

.admin-controls {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid var(--border-base);
}

.admin-controls h3 {
  color: var(--text-primary);
  margin-bottom: 15px;
}

.grant-admin-btn {
  width: 100%;
  margin-top: 10px;
}

.login-link {
  text-align: center;
  margin-top: 20px;
  color: var(--text-regular);
}

.login-link a {
  color: var(--green-primary);
  text-decoration: none;
}

.login-link a:hover {
  color: var(--green-hover);
  text-decoration: underline;
}
</style>
