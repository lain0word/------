import axios from "../utils/request"

export function login(user){ 
    return axios.post("/user/login",user.value)
}

export function register(user){
    // 用户注册时不需要.value包装
    return axios.post("/user/register", user)
}

export function isValidToken(token){
    return axios.get("/user/token/isValid",{params:{token:token}})
}

// 用户管理相关API
export function getAllUsers(){
    return axios.get("/user/list")
}

export function updateUserRole(userId, isAdmin){
    return axios.put(`/user/${userId}/role`, { isAdmin: isAdmin })
}

export function getUserById(userId){
    return axios.get(`/user/${userId}`)
}
