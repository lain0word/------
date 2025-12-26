<template>
  <div class="purchase-container">
    <h2>购买药品</h2>
    <div class="drug-list">
      <el-card 
        v-for="drug in drugList" 
        :key="drug.id" 
        class="drug-item"
        :body-style="{ padding: '20px' }"
      >
        <div class="drug-info">
          <div class="drug-image">
            <img :src="drug.photoUrl" :alt="drug.name" />
          </div>
          <div class="drug-details">
            <h3>{{ drug.name }}</h3>
            <p class="drug-desc">{{ drug.descp }}</p>
            <p class="drug-price">价格: ¥{{ drug.price }}</p>
            <p class="drug-stock">库存: {{ drug.quantity }}</p>
            <el-button 
              type="primary" 
              :disabled="drug.quantity <= 0"
              @click="purchaseDrug(drug)"
              class="purchase-btn"
            >
              购买
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDrugList } from '../api/Drug'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as DrugApi from '../api/Drug'

const drugList = ref([])

// 获取药品列表
const loadDrugList = async () => {
  try {
    const response = await getDrugList()
    if (response.data.code === 200) {
      drugList.value = response.data.data
    } else {
      ElMessage.error('获取药品列表失败: ' + response.data.msg)
    }
  } catch (error) {
    console.error('获取药品列表失败:', error)
    ElMessage.error('获取药品列表失败')
  }
}

// 购买药品
const purchaseDrug = (drug) => {
  if (drug.quantity <= 0) {
    ElMessage.warning('该药品库存不足，无法购买')
    return
  }

  ElMessageBox.confirm(
    `确定要购买 ${drug.name} 吗？价格: ¥${drug.price}`,
    '确认购买',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      // 这里需要调用后端的购买接口
      const response = await DrugApi.purchaseDrug({ drugId: drug.id, quantity: 1 })
      if (response.data.code === 200) {
        ElMessage.success('购买成功！')
        // 重新加载药品列表以更新库存
        loadDrugList()
      } else {
        ElMessage.error(response.data.msg || '购买失败')
      }
    } catch (error) {
      console.error('购买失败:', error)
      ElMessage.error(error.response?.data?.msg || error.message || '购买失败')
    }
  }).catch(() => {
    // 用户取消购买
  })
}

onMounted(() => {
  loadDrugList()
})
</script>

<style scoped>
.purchase-container {
  padding: 20px;
  background-color: var(--bg-base);
  min-height: calc(100vh - 120px);
}

.purchase-container h2 {
  margin-bottom: 20px;
  color: var(--text-primary);
}

.drug-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.drug-item {
  border: 1px solid var(--border-base);
  border-radius: 8px;
  transition: box-shadow 0.3s ease;
}

.drug-item:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.drug-info {
  display: flex;
}

.drug-image {
  flex: 0 0 120px;
  margin-right: 20px;
}

.drug-image img {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 4px;
}

.drug-details {
  flex: 1;
}

.drug-details h3 {
  margin: 0 0 10px 0;
  color: var(--text-primary);
}

.drug-desc {
  color: var(--text-secondary);
  margin: 5px 0;
}

.drug-price {
  color: var(--red-primary);
  font-weight: bold;
  margin: 5px 0;
}

.drug-stock {
  color: var(--text-regular);
  margin: 5px 0;
}

.purchase-btn {
  margin-top: 10px;
}
</style>