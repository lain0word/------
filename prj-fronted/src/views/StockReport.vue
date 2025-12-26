<template>
    <div>
      <h2>库存报表与统计</h2>
      
      <!-- 统计摘要卡片 -->
      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="4">
          <el-card class="stat-card total-stock">
            <div class="stat-content">
              <div class="stat-number">{{ summary.totalStock || 0 }}</div>
              <div class="stat-label">总库存</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="stat-card low-stock">
            <div class="stat-content">
              <div class="stat-number">{{ summary.lowStockCount || 0 }}</div>
              <div class="stat-label">低库存商品</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="stat-card normal-stock">
            <div class="stat-content">
              <div class="stat-number">{{ summary.normalStockCount || 0 }}</div>
              <div class="stat-label">正常库存商品</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="stat-card high-stock">
            <div class="stat-content">
              <div class="stat-number">{{ summary.highStockCount || 0 }}</div>
              <div class="stat-label">高库存商品</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="stat-card total-items">
            <div class="stat-content">
              <div class="stat-number">{{ summary.totalCount || 0 }}</div>
              <div class="stat-label">商品总数</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="stat-card refresh-btn">
            <div class="stat-content" @click="refreshAllData">
              <div class="stat-icon">🔄</div>
              <div class="stat-label">刷新数据</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 趋势分析查询条件 -->
      <el-form :model="trendQuery" :inline="true" label-width="80px" style="margin-bottom: 20px;">
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="trendQuery.startDate"
            type="date"
            placeholder="选择开始日期"
            value-format="YYYY-MM-DD">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="trendQuery.endDate"
            type="date"
            placeholder="选择结束日期"
            value-format="YYYY-MM-DD">
          </el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchTrendData">查询趋势</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 趋势数据表格 -->
      <el-card style="margin-bottom: 20px;">
        <template #header>
          <div class="card-header">
            <span>库存趋势分析</span>
          </div>
        </template>
        <el-table :data="trendTableData" style="width: 100%">
          <el-table-column prop="date" label="日期" width="120" />
          <el-table-column prop="in" label="入库数量" width="120" />
          <el-table-column prop="out" label="出库数量" width="120" />
          <el-table-column label="净变化" width="120">
            <template #default="scope">
              <span :style="{ color: scope.row.net >= 0 ? 'green' : 'red' }">
                {{ scope.row.net }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
      
      <!-- 库存排行 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>库存量排行（前10）</span>
              </div>
            </template>
            <el-table :data="stockRanking" style="width: 100%">
              <el-table-column label="排名" width="60">
                <template #default="scope">
                  <span>{{ scope.$index + 1 }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="药品名称" />
              <el-table-column prop="currentStock" label="库存量" />
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>低库存预警（前10）</span>
              </div>
            </template>
            <el-table :data="lowStockItems" style="width: 100%">
              <el-table-column label="排名" width="60">
                <template #default="scope">
                  <span>{{ scope.$index + 1 }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="药品名称" />
              <el-table-column prop="currentStock" label="当前库存" />
              <el-table-column prop="minStock" label="最低库存" />
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </template>
  
  <script setup>
  import * as StockService from "../api/Stock"; 
  import { ref, onMounted, nextTick } from "vue"; 
  import { ElMessage } from 'element-plus';
  
  // 统计摘要
  let summary = ref({
    totalStock: 0,
    lowStockCount: 0,
    normalStockCount: 0,
    highStockCount: 0,
    totalCount: 0
  });
  
  // 趋势查询参数
  let trendQuery = ref({
    startDate: '',
    endDate: ''
  });
  
  // 趋势数据
  let trendData = ref({});
  let trendTableData = ref([]);
  
  // 排行数据
  let stockRanking = ref([]);
  let lowStockItems = ref([]);
  
  // 获取汇总统计
  const fetchSummary = () => {
    StockService.getStockSummary().then(resp => {
      if (resp.data.code === 200) {
        summary.value = resp.data.data || {
          totalStock: 0,
          lowStockCount: 0,
          normalStockCount: 0,
          highStockCount: 0,
          totalCount: 0
        };
      }
    }).catch(error => {
      console.error('获取汇总统计失败:', error);
      ElMessage.error('获取汇总统计失败');
    });
  };
  
  // 获取趋势数据
  const fetchTrendData = () => {
    StockService.getStockTrends(trendQuery.value).then(resp => {
      if (resp.data.code === 200) {
        trendData.value = resp.data.data || {};
        // 将趋势数据转换为表格格式
        trendTableData.value = Object.keys(trendData.value).map(date => {
          const dayData = trendData.value[date];
          const inCount = dayData.in || 0;
          const outCount = dayData.out || 0;
          return {
            date: date,
            in: inCount,
            out: outCount,
            net: inCount - outCount
          };
        });
      }
    }).catch(error => {
      console.error('获取趋势数据失败:', error);
      ElMessage.error('获取趋势数据失败');
    });
  };
  
  // 获取排行数据
  const fetchRankingData = () => {
    StockService.getAllStocks({ pageNum: 1, pageSize: 10000 }).then(resp => {
      if (resp.data.code === 200) {
        const allStocks = resp.data.rows || [];
        
        // 按库存量排序（前10）
        stockRanking.value = [...allStocks]
          .sort((a, b) => b.currentStock - a.currentStock)
          .slice(0, 10)
          .map(item => ({
            name: item.name,
            currentStock: item.currentStock
          }));
        
        // 低库存商品（前10）
        lowStockItems.value = [...allStocks]
          .filter(item => item.currentStock <= item.minStock)
          .sort((a, b) => a.currentStock - b.currentStock)
          .slice(0, 10)
          .map(item => ({
            name: item.name,
            currentStock: item.currentStock,
            minStock: item.minStock
          }));
      }
    }).catch(error => {
      console.error('获取排行数据失败:', error);
      ElMessage.error('获取排行数据失败');
    });
  };
  
  // 刷新所有数据
  const refreshAllData = () => {
    fetchSummary();
    fetchTrendData();
    fetchRankingData();
    ElMessage.success('数据已刷新');
  };
  
  // 组件挂载时获取数据
  onMounted(() => {
    fetchSummary();
    fetchTrendData();
    fetchRankingData();
  });
  </script>
  
  <style scoped>
  .stat-card {
    text-align: center;
    cursor: pointer;
    transition: all 0.3s;
  }
  
  .stat-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  }
  
  .stat-content {
    padding: 15px 0;
  }
  
  .stat-number {
    font-size: 24px;
    font-weight: bold;
    margin-bottom: 5px;
  }
  
  .stat-label {
    font-size: 14px;
    color: #606266;
  }
  
  .stat-icon {
    font-size: 24px;
    margin-bottom: 5px;
  }
  
  .total-stock {
    border-top: 4px solid #52c41a;
  }
  
  .low-stock {
    border-top: 4px solid #f5222d;
  }
  
  .normal-stock {
    border-top: 4px solid #1890ff;
  }
  
  .high-stock {
    border-top: 4px solid #fa8c16;
  }
  
  .total-items {
    border-top: 4px solid #722ed1;
  }
  
  .refresh-btn {
    border-top: 4px solid #13c2c2;
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  </style>