<template>
    <div>
      <h2>药品库存管理</h2> 
      <!-- 查询表单：分类catId，名称name，价格区间price1~price2 -->
      <el-form :model="queryParams" :inline="true" label-width="60px"> 
        <el-form-item label="分类" >
          <el-select v-model="queryParams.catId" placeholder="请选择分类" style="width: 120px">
              <el-option v-for="item in listCategory"
                :key="item.id" :label="item.name" :value="item.id" >
              </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="queryParams.name" placeholder="请输入名称" style="width: 120px"
            @keyup.enter.native="handleQuery" />
        </el-form-item> 
        <el-form-item label="价格">
          <el-input v-model="queryParams.price1" placeholder="最低价" style="width: 70px" 
            @keyup.enter.native="handleQuery"/> ~
          <el-input v-model="queryParams.price2" placeholder="最高价" style="width: 70px" 
            @keyup.enter.native="handleQuery"/>
        </el-form-item> 
        <el-form-item label="库存状态">
          <el-select v-model="queryParams.stockStatus" placeholder="库存状态" style="width: 120px">
            <el-option label="正常" value="normal"></el-option>
            <el-option label="低库存" value="low"></el-option>
            <el-option label="高库存" value="high"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-row>
        <el-button type="primary" @click="checkStockAlerts">检查库存警报</el-button>
      </el-row>
      
      <!-- 列表 -->
      <el-table style="min-height:400px" v-loading="loading" :data="list"
          @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="60" align="center" />
        <el-table-column label="ID" align="left" prop="id" v-if="false" />
        <el-table-column align="left" label="图片" width="60">
            <template #default="scope">
                <img style="width:60px;height:50px" :src="baseURL + scope.row.photoUrl">
            </template>
        </el-table-column>
        <el-table-column label="药品名称" align="left" prop="name" width="150"  />
        <el-table-column label="所属类别" align="left" prop="categoryName" width="100"  />
        <el-table-column label="单价" align="left" prop="price" width="80"  />
        <el-table-column label="当前库存" align="center" prop="currentStock" width="100">
          <template #default="scope">
            <el-tag :type="getStockStatus(scope.row.currentStock, scope.row.minStock, scope.row.maxStock)">
              {{ scope.row.currentStock }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最低库存" align="center" prop="minStock" width="100"  />
        <el-table-column label="最高库存" align="center" prop="maxStock" width="100"  />
        <el-table-column label="最后更新" prop="lastUpdated" width="150"  :formatter="dateFormat" />
        <el-table-column label="操作" width="200" align="center">
            <template #default="scope">  
                <el-button type="primary" 
                @click="openInOutDialog(scope.row)">入库/出库</el-button>
                <el-button type="success" 
                @click="viewTransactions(scope.row)">查看记录</el-button>
            </template>
        </el-table-column>
      </el-table> 
      <!-- 分页 -->
      <el-row type="flex" justify="center" align="middle"> 
        <el-pagination  
          :current-page="queryParams.pageNum"
          :page-size="queryParams.pageSize"
          :total="total" 
          :pager-count="7"  
          style="text-align: center;margin-top: 20px;"
          layout="jumper, prev, pager, next, total"
          @current-change="handleCurrentChange" />
      </el-row>

      <!-- 入库出库对话框 -->
      <el-dialog v-model="inOutDialogVisible" :title="inOutDialogTitle" width="400">
        <el-form :model="inOutForm" label-width="80px">
          <el-form-item label="药品名称">
            <el-input v-model="selectedDrug.name" disabled />
          </el-form-item>
          <el-form-item label="操作类型">
            <el-select v-model="inOutForm.transactionType" placeholder="请选择操作类型">
              <el-option label="入库" value="IN"></el-option>
              <el-option label="出库" value="OUT"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="数量">
            <el-input-number v-model="inOutForm.quantity" :min="1" :max="9999" />
          </el-form-item>
          <el-form-item label="操作员">
            <el-input v-model="inOutForm.operator" placeholder="请输入操作员" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="inOutForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
          </el-form-item>
          <el-form-item>
            <el-button @click="inOutDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="confirmInOut">确认</el-button>
          </el-form-item>
        </el-form>
      </el-dialog>

      <!-- 库存警报对话框 -->
      <el-dialog v-model="alertDialogVisible" title="库存警报详情" width="800">
        <!-- 预警统计卡片 -->
        <el-card class="box-card" style="margin-bottom: 20px;">
          <div class="card-content">
            <div class="stat-item">
              <div class="stat-number">{{ alertStats.lowStockCount }}</div>
              <div class="stat-label">低库存商品</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">{{ alertStats.highStockCount }}</div>
              <div class="stat-label">高库存商品</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">{{ alertStats.totalCount }}</div>
              <div class="stat-label">预警总数</div>
            </div>
          </div>
        </el-card>
        
        <!-- 预警列表 -->
        <el-table :data="alertList" style="width: 100%">
          <el-table-column prop="drugId" label="药品ID" width="80" />
          <el-table-column prop="name" label="药品名称" width="150" />
          <el-table-column prop="currentStock" label="当前库存" width="100" />
          <el-table-column prop="minStock" label="最低库存" width="100" />
          <el-table-column prop="maxStock" label="最高库存" width="100" />
          <el-table-column label="预警类型" width="100">
            <template #default="scope">
              <el-tag 
                :type="scope.row.alertType === 'LOW_STOCK' ? 'danger' : 'warning'"
                effect="dark">
                {{ scope.row.alertType === 'LOW_STOCK' ? '低库存' : '高库存' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="alertMessage" label="预警信息" width="150" />
          <el-table-column label="操作" width="150" align="center">
            <template #default="scope">
              <el-button 
                v-if="scope.row.alertType === 'LOW_STOCK'" 
                type="primary" 
                size="small"
                @click="confirmSale(scope.row)"
                :disabled="!canPerformSale">
                销售确认
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <template #footer>
          <el-button @click="alertDialogVisible = false">关闭</el-button>
        </template>
      </el-dialog>
    </div>
  </template>
  
  <script setup>
  import * as StockService from "../api/Stock"; 
  import * as CategoryService from "../api/Category"; 
  import { reactive, ref, onMounted, computed } from "vue"; 
  import { ElMessage,ElMessageBox } from 'element-plus';
  
  //列表操作变量
  let baseURL=process.env.BASE_API  //在图片显示时URL=后端baseURL + row.photoURL
  let list=ref([]) //列表对象
  let loading=ref(true) //列表上的遮罩层开关 <el-table v-loading="loading" ... 
  let total=ref(0)  // 总行数
  let queryParams=ref({ //查询参数
      pageNum: 1,
      pageSize: 5,
      name: null,
      catId: 0,  //分类id
      price1:null,
      price2:null,
      stockStatus: null
  })
  
  //初始化分类列表
  let listCategory=ref([])  //分类列表
  CategoryService.list(ref({pageNum: 1, pageSize: 10000,}) ).then(resp => { //list()来自api/category.js 
        listCategory.value = resp.data.rows 
        listCategory.value.unshift({id:0, name:'请选择',descp:'',}) 
  }); 
  
  /** 查询库存列表 */
  function getList() { 
      loading.value = true; //打开遮罩层
      StockService.getAllStocks(queryParams.value).then(resp => { //获取库存信息
        list.value = resp.data.rows
        total.value = resp.data.total
        loading.value = false; //关闭遮罩层 
      }).catch(error => {
        console.error('获取库存列表失败:', error);
        loading.value = false;
      });
  }
  
  /** 分页控件上单击页码 */
  const handleCurrentChange=(val)=>{
    queryParams.value.pageNum=val
    getList()
  }
  
  //查询表单 
  /** 搜索操作 */
  const handleQuery=()=>{
    queryParams.value.pageNum = 1;
    getList()
  }
  
  /** 重置操作 */
  const resetQuery=()=>{
    queryParams.value.name=null
    queryParams.value.catId=0
    queryParams.value.price1=null
    queryParams.value.price2=null  
    queryParams.value.stockStatus=null
    handleQuery();
  }
  
  /** 格式化日期：YY-MM-DD */
  const dateFormat=(row,col)=>{
    let date=row[col.property]
    if(date == undefined) return '';
    if(typeof date === 'string') {
      return date.substring(0, 19);
    } else if(date instanceof Date) {
      // 如果是Date对象，格式化为字符串
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      const seconds = String(date.getSeconds()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
    } else {
      // 如果是时间戳或其他格式，尝试转换
      const dateObj = new Date(date);
      if(isNaN(dateObj.getTime())) {
        return '';
      }
      const year = dateObj.getFullYear();
      const month = String(dateObj.getMonth() + 1).padStart(2, '0');
      const day = String(dateObj.getDate()).padStart(2, '0');
      const hours = String(dateObj.getHours()).padStart(2, '0');
      const minutes = String(dateObj.getMinutes()).padStart(2, '0');
      const seconds = String(dateObj.getSeconds()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
    }
  }

  // 入库出库功能
  let inOutDialogVisible = ref(false);
  let inOutDialogTitle = ref('');
  let inOutForm = ref({
    transactionType: 'IN',
    quantity: 1,
    operator: '',
    remark: ''
  });
  let selectedDrug = ref({});
  
  // 打开入库出库对话框
  const openInOutDialog = (drug) => {
    selectedDrug.value = drug;
    inOutDialogTitle.value = `${drug.name} - 入库/出库`;
    inOutForm.value = {
      transactionType: 'IN',
      quantity: 1,
      operator: '',
      remark: ''
    };
    inOutDialogVisible.value = true;
  };

  // 确认入库出库操作
  const confirmInOut = () => {
    if (!inOutForm.value.operator) {
      ElMessage.warning('请输入操作员');
      return;
    }
    
    if (inOutForm.value.transactionType === 'IN') {
      StockService.addStock({
        drugId: selectedDrug.value.drugId || selectedDrug.value.id,
        quantity: inOutForm.value.quantity,
        operator: inOutForm.value.operator,
        remark: inOutForm.value.remark
      }).then(resp => {
        if (resp.data.code === 200) {
          ElMessage.success('入库成功');
          inOutDialogVisible.value = false;
          getList(); // 重新获取列表
        } else {
          ElMessage.error(resp.data.msg || '入库失败');
        }
      }).catch(error => {
        console.error('入库失败:', error);
        ElMessage.error('入库失败');
      });
    } else {
      StockService.removeStock({
        drugId: selectedDrug.value.drugId || selectedDrug.value.id,
        quantity: inOutForm.value.quantity,
        operator: inOutForm.value.operator,
        remark: inOutForm.value.remark
      }).then(resp => {
        if (resp.data.code === 200) {
          ElMessage.success('出库成功');
          inOutDialogVisible.value = false;
          getList(); // 重新获取列表
        } else {
          ElMessage.error(resp.data.msg || '出库失败');
        }
      }).catch(error => {
        console.error('出库失败:', error);
        ElMessage.error('出库失败');
      });
    }
  };

  // 库存状态颜色标识
  const getStockStatus = (current, min, max) => {
    if (current <= min) {
      return 'danger'; // 低库存 - 红色
    } else if (current >= max) {
      return 'warning'; // 高库存 - 黄色
    } else {
      return 'success'; // 正常 - 绿色
    }
  };

  // 查看交易记录
  const viewTransactions = (drug) => {
    // 这里可以导航到交易记录页面，或弹出交易记录对话框
    window.open(`#/stock-transactions?drugId=${drug.id}`, '_blank');
    ElMessage.info('正在跳转到交易记录页面');
  };

  // 检查库存警报
  let alertDialogVisible = ref(false);
  let alertList = ref([]);
  let alertStats = ref({
    lowStockCount: 0,
    highStockCount: 0,
    totalCount: 0
  });

  // 计算属性：检查当前用户是否可以执行销售操作
  const canPerformSale = computed(() => {
    const userStr = localStorage.getItem('user');
    if (userStr) {
      const user = JSON.parse(userStr);
      // 检查用户角色是否包含管理员权限
      if (user.roles && Array.isArray(user.roles)) {
        return user.roles.some(role => role.role === 'ROLE_admin');
      }
    }
    return false;
  });
  
  const checkStockAlerts = () => {
    // 同时获取预警详情和统计信息
    StockService.getStockAlerts().then(resp => {
      if (resp.data.code === 200) {
        // 尝试从后端获取更详细的预警信息
        const detailedAlerts = resp.data.data.map(item => {
          // 从当前列表中获取药品名称
          const drug = list.value.find(p => p.id === item.drugId);
          return {
            ...item,
            name: drug ? drug.name : '未知药品'
          };
        });
        alertList.value = detailedAlerts;
        alertDialogVisible.value = true;
      } else {
        ElMessage.error('获取库存警报失败');
      }
    }).catch(error => {
      console.error('获取库存警报失败:', error);
      ElMessage.error('获取库存警报失败');
    });
    
    // 获取统计信息
    StockService.getStockAlertStats().then(resp => {
      if (resp.data.code === 200) {
        alertStats.value = resp.data.data || {
          lowStockCount: 0,
          highStockCount: 0,
          totalCount: 0
        };
      }
    }).catch(error => {
      console.error('获取库存预警统计失败:', error);
    });
  };

  // 销售确认功能
  const confirmSale = (alertItem) => {
    ElMessageBox.prompt('请输入销售数量:', '销售确认', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputPattern: /^\d+$/,
      inputErrorMessage: '请输入有效的数字',
      inputValue: 1
    }).then(({ value }) => {
      const quantity = parseInt(value);
      if (quantity <= 0) {
        ElMessage.error('销售数量必须大于0');
        return;
      }
      
      if (quantity > alertItem.currentStock) {
        ElMessage.error('销售数量不能超过当前库存');
        return;
      }

      // 获取当前登录用户名
      const userStr = localStorage.getItem('user');
      let operator = 'system';
      if (userStr) {
        const user = JSON.parse(userStr);
        operator = user.username;
      }

      // 调用销售确认API
      StockService.confirmSale({
        drugId: alertItem.drugId,
        quantity: quantity,
        operator: operator,
        remark: '销售确认'
      }).then(resp => {
        if (resp.data.code === 200) {
          ElMessage.success('销售确认成功');
          // 关闭对话框并刷新列表
          alertDialogVisible.value = false;
          getList();
        } else {
          ElMessage.error(resp.data.msg || '销售确认失败');
        }
      }).catch(error => {
        console.error('销售确认失败:', error);
        ElMessage.error(error.response?.data?.msg || error.message || '销售确认失败');
      });
    }).catch(() => {
      // 用户取消操作
    });
  };

  // 选择行处理
  let ids=ref([])
  const handleSelectionChange=(selection)=>{
    ids=selection.map(row=>row.id)
  }

  // 页面加载时获取数据
  onMounted(() => {
    getList();
  });
  </script>
  
  <style scoped>
  .avatar-uploader .el-upload {
    border: 1px dashed var(--border-base); 
    border-radius: 4px;
    cursor: pointer; 
    position: relative; 
    overflow: hidden;  
  }
  .avatar-uploader .el-upload:hover { 
    border-color: var(--green-primary); 
  }
  .avatar-uploader-icon {
    font-size: 18px; 
    color: var(--text-placeholder); 
    width: 130px;
    height: 130px; 
    line-height: 130px; 
    text-align: center; 
  }
  .avatar { 
    width: 130px; 
    height: 130px; 
  }
  
  .card-content {
    display: flex;
    justify-content: space-around;
  }
  
  .stat-item {
    text-align: center;
  }
  
  .stat-number {
    font-size: 24px;
    font-weight: bold;
    color: var(--green-primary);
  }
  
  .stat-label {
    font-size: 14px;
    color: var(--text-regular);
    margin-top: 5px;
  }
  
  .box-card {
    width: 100%;
  }
</style>