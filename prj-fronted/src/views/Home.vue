<template> 
  <div class="home-container">
    <h1 class="welcome-title">欢迎使用药品管理系统</h1>
    <p class="welcome-subtitle">便捷高效的药品销售与库存管理解决方案</p>
  </div>
</template>
  
<script setup> 
</script>
  
<style scoped>
.home-container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 100%;
  padding: 20px;
  background-color: var(--bg-base);
  text-align: center;
}

.welcome-title {
  font-size: 2.5rem;
  color: var(--green-primary);
  margin-bottom: 1rem;
  font-weight: 600;
}

.welcome-subtitle {
  font-size: 1.2rem;
  color: var(--text-regular);
  margin-bottom: 2rem;
}
</style>
  