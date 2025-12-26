<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import router from './router'

document.title = "药品管理系统"
let user = ref(JSON.parse(localStorage.getItem("user")))

// 监听localStorage变化，以便在登录/登出时更新用户信息
const handleStorageChange = (e) => {
  if (e.key === 'user') {
    user.value = e.newValue ? JSON.parse(e.newValue) : null
  }
}

onMounted(() => {
  window.addEventListener('storage', handleStorageChange)
})

onUnmounted(() => {
  window.removeEventListener('storage', handleStorageChange)
})

// 监听user变化，以便重新计算角色
watch(user, () => {
  // 当user变化时，computed属性会自动重新计算
}, { deep: true })

const handleLogin = () => {
  localStorage.removeItem("user")
  user.value = null
  // 触发storage事件，以便其他标签页也能更新
  window.dispatchEvent(new StorageEvent('storage', {
    key: 'user',
    oldValue: JSON.stringify(user.value),
    newValue: null
  }))
  router.push('/Login')
}
const handleLogout = () => {
  handleLogin()
}

// 检查当前用户是否为管理员
const isAdmin = computed(() => {
  if (!user.value || !user.value.roles) {
    return false
  }
  return user.value.roles.some(role => role.role === 'ROLE_admin')
})

// 检查当前用户是否为普通用户
const isNormalUser = computed(() => {
  if (!user.value || !user.value.roles) {
    return false
  }
  return user.value.roles.some(role => role.role === 'ROLE_normal') && !isAdmin.value
})
</script>
<!-- 页面布局 -->
<template>
  <div class="common-layout">
    <el-container>
      <el-header>
        药品管理系统
        <div id="loginOut">
          <template v-if="user==null">
            <el-button link  
              @click="handleLogin"><img src="../public/img/login.png">登录</el-button> 
          </template>
          <template v-else>
             欢迎{{user.username}}<el-button link  
              @click="handleLogout"><img src="../public/img/logout.png">退出</el-button> 
          </template>
        </div>
      </el-header>
      <div class="common-layout">
        <el-container>
          <el-aside width="200px">
            <!-- 对所有用户开放的菜单项 -->
            <router-link to="/Register" class="nav-link module">用户注册</router-link> 
            
            <!-- 所有已登录用户都可以访问的菜单项 -->
            <router-link to="/Category" class="nav-link module" v-if="user && (isAdmin || isNormalUser)">类别管理</router-link> 
            <router-link to="/Drug" class="nav-link module" v-if="user && (isAdmin || isNormalUser)">药品管理</router-link>  
            
            <!-- 仅管理员可访问的菜单项 -->
            <router-link to="/user-management" class="nav-link module" v-if="isAdmin">用户管理</router-link>  
            <router-link to="/stock-management" class="nav-link module" v-if="isAdmin">库存管理</router-link>  
            <router-link to="/stock-inout" class="nav-link module" v-if="isAdmin">出入库记录</router-link>  
            <router-link to="/stock-report" class="nav-link module" v-if="isAdmin">库存报表</router-link>  
          </el-aside>
          <el-main><router-view /></el-main>
        </el-container>
      </div>
      <el-footer> Copyright © 2024 </el-footer>
    </el-container>
  </div>
</template>
 
<style scoped>
html, body {
  height: 100%;
  margin: 0; 
  font-family: 微软雅黑;
  background-color: var(--bg-base);
} 
.common-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.el-container {
  min-height: 100vh;
}
header, footer {
  width: 100%;
  height: 60px;
  background-color: var(--green-primary);
  text-align: center; 
  line-height: 60px;
  color: var(--white-primary); 
  position: relative;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  flex-shrink: 0;
}
#loginOut {
  position: absolute;
  right: 20px;
  top: 0;
}
#loginOut .el-button--text {
  background-color: transparent;
  color: var(--white-primary);
  font-size: 15px;
}
#loginOut img { 
  width: 15px; 
} 
aside {
  width: 200px; 
  background: var(--white-card);
  padding-top: 20px; 
  box-shadow: 2px 0 6px rgba(0,0,0,0.1);
  flex-shrink: 0;
} 
.module { 
  text-decoration: none; 
  background: var(--white-card);
  color: var(--text-primary);
  display: block;  
  margin: 8px auto;  
  width: 85%;
  height: 40px; 
  line-height: 40px; 
  text-align: center; 
  border-radius: 4px;
  border: 1px solid var(--border-base);
  transition: all 0.3s ease;
}
.module:hover {
    background-color: var(--green-light);
      color: var(--green-primary);
      border-color: var(--green-primary);  box-shadow: 0 4px 8px rgba(64, 158, 255, 0.2);
} 
.el-main {
  background-color: var(--bg-base);
  flex: 1;
  overflow: auto;
}
</style>
