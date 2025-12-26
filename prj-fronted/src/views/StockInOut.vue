<template>
    <div>
      <h2>出入库记录</h2> 
      
      <!-- 交易记录表格 -->
      <el-table style="min-height:400px" v-loading="transactionLoading" :data="transactionList">
        <el-table-column label="ID" align="left" prop="id" width="80" />
        <el-table-column label="药品名称" align="left" prop="drugName" width="150" />
        <el-table-column label="操作类型" align="center" prop="transactionType" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.transactionType === 'IN' ? 'success' : 'danger'">
              {{ scope.row.transactionType === 'IN' ? '入库' : '出库' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="数量" align="center" prop="quantity" width="80" />
        <el-table-column label="操作员" align="center" prop="operator" width="100" />
        <el-table-column label="备注" align="center" prop="remark" width="200" />
        <el-table-column label="操作时间" prop="transactionDate" width="160" />
      </el-table> 
      
      <!-- 分页 -->
      <el-row type="flex" justify="center" align="middle"> 
        <el-pagination  
          :current-page="transactionQuery.pageNum"
          :page-size="transactionQuery.pageSize"
          :total="transactionTotal" 
          style="text-align: center;margin-top: 20px;"
          layout="jumper, prev, pager, next, total"
          @current-change="handleTransactionPageChange" />
      </el-row>
    </div>
  </template>
  
  <script setup>
  import * as StockService from "../api/Stock"; 
  import { ref, onMounted } from "vue"; 
  
  // 交易记录查询参数
  let transactionQuery = ref({
    pageNum: 1,
    pageSize: 10
  });
  
  // 交易记录列表
  let transactionList = ref([]);
  let transactionTotal = ref(0);
  let transactionLoading = ref(false);
  
  // 获取所有交易记录
  const getAllTransactions = () => {
    transactionLoading.value = true;
    
    // 准备查询参数
    const params = {
      pageNum: transactionQuery.value.pageNum,
      pageSize: transactionQuery.value.pageSize
    };
    
    StockService.searchTransactions(params).then(resp => {
      transactionList.value = resp.data.rows || [];
      transactionTotal.value = resp.data.total || 0;
      transactionLoading.value = false;
    }).catch(error => {
      console.error('获取交易记录失败:', error);
      transactionLoading.value = false;
    });
  };
  
  // 交易记录分页
  const handleTransactionPageChange = (val) => {
    transactionQuery.value.pageNum = val;
    getAllTransactions();
  };
  
  // 页面加载时获取数据
  onMounted(() => {
    getAllTransactions();
  });
  </script>
  
<style scoped>
</style>