<template> 
  <div class="login-container">
    <el-form :rules="loginRules" ref="loginForm" :model="user" class="login-form"
      label-width="120px">
      <h2>用户登录</h2>
      <el-form-item label="用户" prop="username">
        <el-input v-model="user.username" autocomplete="off"></el-input>
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input type="password" v-model="user.password" autocomplete="off"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="login" class="login-btn">登录</el-button>
      </el-form-item>
      <div class="register-link">
        没有账号？<router-link to="/Register">立即注册</router-link>
      </div>
    </el-form>
  </div>
</template>
<script setup>
import * as UserService from "../../api/User"; 
import { ElMessage  } from 'element-plus';
import {  ref } from "vue"; 
import router from '../../router'
  
const user=ref({})  //与el-form中:model值同名，user.username、user.password
let loginForm = ref({}) //与el-form中ref值同名

const loginRules= {
  username:[{ required: true, message: '请输入用户名', trigger: ['submit'] }],  //prop="username"
  password:[{ required: true, message: '请输入密码', trigger: ['submit'] }],    //prop="password"
}
 
function login(){ 
    loginForm.value.validate((valid) => {
        if(!valid) {
            ElMessage.warning('登录数据有问题，请先修正')
            return false
        }else{ //登录
            UserService.login(user).then(resp=>{  
                console.log(resp) //在控制台观察响应数据resp中Token值
                if(resp.data.code==200){                          
                    ElMessage.success("登录成功！")  //可转其他组件，如/Welcome 
                    localStorage.setItem("user",JSON.stringify(resp.data.data)) 
                    //router.push('/')  // Home.vue   <router-view>
                    location.href="/"  // 重新访问 http：//localhost:8080/  index.html main.js  App.vue->bind <div #app>
                }else{
                    // ElMessage( { message: '登录，失败！', type: 'error', duration:12000});
                    ElMessage( { message: resp.data.msg, type: 'error', duration:12000});
                }                
            }).catch(error=>{ 
                if(error.response){ 
                   ElMessage( { message: '登录，异常！', type: 'error', duration:12000}); 
                } 
            }) 
        }//else
    }) 
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 120px);
  background-color: var(--bg-base);
  padding: 20px;
  flex: 1;
}

.login-form {
  background: var(--white-card);
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px var(--border-lighter);
  width: 400px;
  max-width: 90%;
  border: 1px solid var(--border-base);
}

.login-form h2 {
  text-align: center;
  margin-bottom: 20px;
  color: var(--text-primary);
  font-weight: 600;
}

.login-btn {
  width: 100%;
  margin-top: 10px;
}

.register-link {
  text-align: center;
  margin-top: 20px;
  color: var(--text-regular);
}

.register-link a {
  color: var(--green-primary);
  text-decoration: none;
}

.register-link a:hover {
  color: var(--green-hover);
  text-decoration: underline;
}
</style>