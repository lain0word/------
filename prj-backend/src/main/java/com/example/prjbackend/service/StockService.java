package com.example.prjbackend.service;

import com.example.prjbackend.domain.DrugStock;
import com.example.prjbackend.domain.StockTransaction;
import com.example.prjbackend.mapper.StockMapper;
import com.example.prjbackend.common.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import com.example.prjbackend.domain.Drug;

@Service
public class StockService {
    @Autowired
    private StockMapper stockMapper;

    /**
     * 入库操作
     */
    @Transactional
    public AjaxResult addStock(Long drugId, Integer quantity, String operator, String remark) {
        try {
            // 验证输入参数
            if (drugId == null || quantity == null || quantity <= 0) {
                return AjaxResult.error("参数错误：请提供有效的药品ID和数量");
            }

            // 获取当前库存信息
            DrugStock currentStock = stockMapper.selectByDrugId(drugId);
            if (currentStock == null) {
                // 如果库存记录不存在，创建新的库存记录
                DrugStock newStock = new DrugStock();
                newStock.setDrugId(drugId);
                newStock.setCurrentStock(quantity);
                newStock.setMinStock(0);
                newStock.setMaxStock(9999);
                int result = stockMapper.addStock(newStock);
                if (result == 0) {
                    return AjaxResult.error("新增库存记录失败，药品ID：" + drugId);
                }
            } else {
                // 使用专门的方法更新库存数量
                int rowsAffected = stockMapper.updateStockQuantity(drugId, quantity);
                if (rowsAffected == 0) {
                    return AjaxResult.error("库存更新失败，可能是因为药品ID不存在。药品ID：" + drugId);
                }
            }

            // 记录交易历史
            StockTransaction transaction = new StockTransaction();
            transaction.setDrugId(drugId);
            transaction.setTransactionType("IN");
            transaction.setQuantity(quantity);
            transaction.setOperator(operator);
            transaction.setRemark(remark);
            int transactionResult = stockMapper.insertStockTransaction(transaction);
            if (transactionResult == 0) {
                return AjaxResult.error("入库交易记录添加失败");
            }

            return AjaxResult.success("入库成功");
        } catch (Exception e) {
            return AjaxResult.error("入库失败：" + e.getMessage());
        }
    }

    /**
     * 出库操作
     */
    @Transactional
    public AjaxResult removeStock(Long drugId, Integer quantity, String operator, String remark) {
        try {
            // 验证输入参数
            if (drugId == null || quantity == null || quantity <= 0) {
                return AjaxResult.error("参数错误：请提供有效的药品ID和数量");
            }

            // 获取当前库存信息
            DrugStock currentStock = stockMapper.selectByDrugId(drugId);
            if (currentStock == null) {
                return AjaxResult.error("库存记录不存在，药品ID：" + drugId);
            }

            // 检查库存数量是否为null
            Integer currentStockValue = currentStock.getCurrentStock();
            if (currentStockValue == null) {
                currentStockValue = 0; // 如果为null，设置为0
            }

            // 检查库存是否足够
            if (currentStockValue < quantity) {
                if (currentStockValue == 0) {
                    return AjaxResult.error("库存为零，无法出库。药品ID：" + drugId + "，当前库存：" + currentStockValue + "，请求出库：" + quantity);
                } else {
                    return AjaxResult.error("库存不足，无法完成出库。药品ID：" + drugId + "，当前库存：" + currentStockValue + "，请求出库：" + quantity);
                }
            }

            // 使用专门的方法更新库存数量（减少）
            int rowsAffected = stockMapper.updateStockQuantity(drugId, -quantity);
            if (rowsAffected == 0) {
                return AjaxResult.error("库存更新失败，可能是因为药品ID不存在。药品ID：" + drugId);
            }

            // 记录交易历史
            StockTransaction transaction = new StockTransaction();
            transaction.setDrugId(drugId);
            transaction.setTransactionType("OUT");
            transaction.setQuantity(quantity);
            transaction.setOperator(operator);
            transaction.setRemark(remark);
            int transactionResult = stockMapper.insertStockTransaction(transaction);
            if (transactionResult == 0) {
                return AjaxResult.error("交易记录添加失败");
            }

            return AjaxResult.success("出库成功");
        } catch (Exception e) {
            return AjaxResult.error("出库失败：" + e.getMessage());
        }
    }

    /**
     * 销售确认操作
     */
    @Transactional
    public AjaxResult confirmSale(Long drugId, Integer quantity, String operator, String remark) {
        try {
            // 验证输入参数
            if (drugId == null || quantity == null || quantity <= 0) {
                return AjaxResult.error("参数错误：请提供有效的药品ID和数量");
            }

            // 获取当前库存信息
            DrugStock currentStock = stockMapper.selectByDrugId(drugId);
            if (currentStock == null) {
                return AjaxResult.error("库存记录不存在，药品ID：" + drugId);
            }

            // 检查库存数量是否为null
            Integer currentStockValue = currentStock.getCurrentStock();
            if (currentStockValue == null) {
                currentStockValue = 0; // 如果为null，设置为0
            }

            // 检查库存是否足够
            if (currentStockValue < quantity) {
                if (currentStockValue == 0) {
                    return AjaxResult.error("库存为零，无法确认销售。药品ID：" + drugId + "，当前库存：" + currentStockValue + "，请求确认：" + quantity);
                } else {
                    return AjaxResult.error("库存不足，无法完成销售确认。药品ID：" + drugId + "，当前库存：" + currentStockValue + "，请求确认：" + quantity);
                }
            }

            // 使用专门的方法更新库存数量（减少）
            int rowsAffected = stockMapper.updateStockQuantity(drugId, -quantity);
            if (rowsAffected == 0) {
                return AjaxResult.error("库存更新失败，可能是因为药品ID不存在。药品ID：" + drugId);
            }

            // 记录交易历史
            StockTransaction transaction = new StockTransaction();
            transaction.setDrugId(drugId);
            transaction.setTransactionType("OUT");
            transaction.setQuantity(quantity);
            transaction.setOperator(operator);
            transaction.setRemark(remark != null ? remark : "销售确认");
            transaction.setRelatedOrder("SALE_" + System.currentTimeMillis()); // 生成销售订单号
            int transactionResult = stockMapper.insertStockTransaction(transaction);
            if (transactionResult == 0) {
                return AjaxResult.error("销售交易记录添加失败");
            }

            return AjaxResult.success("销售确认成功");
        } catch (Exception e) {
            return AjaxResult.error("销售确认失败：" + e.getMessage());
        }
    }

    /**
     * 获取库存信息
     */
    public DrugStock getStockInfo(Long drugId) {
        return stockMapper.selectByDrugId(drugId);
    }

    /**
     * 获取所有库存信息
     */
    public List<DrugStock> getAllStocks() {
        return stockMapper.getAllStocks();
    }

    /**
     * 获取库存信息（包含药品和类别信息）
     */
    public List<Map<String, Object>> getStockInfoWithDrugAndCategory() {
        return stockMapper.getStockInfoWithDrugAndCategory();
    }

    /**
     * 根据参数获取库存信息（包含药品和类别信息）
     */
    public List<Map<String, Object>> getStockInfoWithDrugAndCategoryByParams(Map<String, Object> params) {
        return stockMapper.getStockInfoWithDrugAndCategoryByParams(params);
    }

    /**
     * 获取交易历史
     */
    public List<StockTransaction> getTransactionHistory(Long drugId) {
        return stockMapper.getTransactionsByDrugId(drugId);
    }

    /**
     * 搜索交易记录
     */
    public List<StockTransaction> searchTransactions(String type, String startDate, String endDate, String operator, Long drugId) {
        // 创建参数Map
        java.util.HashMap<String, Object> params = new java.util.HashMap<>();
        if (type != null && !type.isEmpty()) {
            params.put("transactionType", type);
        }
        if (startDate != null && !startDate.isEmpty()) {
            params.put("startDate", startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            params.put("endDate", endDate + " 23:59:59");
        }
        if (operator != null && !operator.isEmpty()) {
            params.put("operator", operator);
        }
        if (drugId != null) {
            params.put("drugId", drugId);
        }
        
        return stockMapper.searchTransactions(params);
    }

    /**
     * 检查库存警报
     */
    public AjaxResult checkStockAlert() {
        List<DrugStock> allStocks = stockMapper.getAllStocks();
        java.util.List<java.util.Map<String, Object>> alertStocks = new java.util.ArrayList<>();
        
        for (DrugStock stock : allStocks) {
            // 检查stock对象及其属性是否为空
            if (stock != null && stock.getCurrentStock() != null && stock.getMinStock() != null && stock.getMaxStock() != null) {
                if (stock.getCurrentStock() <= stock.getMinStock()) {
                    // 低库存警报
                    java.util.Map<String, Object> alertInfo = new java.util.HashMap<>();
                    alertInfo.put("id", stock.getId());
                    alertInfo.put("drugId", stock.getDrugId());
                    alertInfo.put("currentStock", stock.getCurrentStock());
                    alertInfo.put("minStock", stock.getMinStock());
                    alertInfo.put("maxStock", stock.getMaxStock());
                    alertInfo.put("alertType", "LOW_STOCK");
                    alertInfo.put("alertMessage", "库存低于最低警戒线");
                    alertStocks.add(alertInfo);
                } else if (stock.getCurrentStock() >= stock.getMaxStock()) {
                    // 高库存警报
                    java.util.Map<String, Object> alertInfo = new java.util.HashMap<>();
                    alertInfo.put("id", stock.getId());
                    alertInfo.put("drugId", stock.getDrugId());
                    alertInfo.put("currentStock", stock.getCurrentStock());
                    alertInfo.put("minStock", stock.getMinStock());
                    alertInfo.put("maxStock", stock.getMaxStock());
                    alertInfo.put("alertType", "HIGH_STOCK");
                    alertInfo.put("alertMessage", "库存达到最高限制");
                    alertStocks.add(alertInfo);
                }
            }
        }
        
        return AjaxResult.success("库存警报检查完成", alertStocks);
    }
    
    /**
     * 获取库存预警统计
     */
    public AjaxResult getStockAlertStats() {
        List<DrugStock> allStocks = stockMapper.getAllStocks();
        int lowStockCount = 0;
        int highStockCount = 0;
        
        for (DrugStock stock : allStocks) {
            // 检查stock对象及其属性是否为空
            if (stock != null && stock.getCurrentStock() != null && stock.getMinStock() != null && stock.getMaxStock() != null) {
                if (stock.getCurrentStock() <= stock.getMinStock()) {
                    lowStockCount++;
                } else if (stock.getCurrentStock() >= stock.getMaxStock()) {
                    highStockCount++;
                }
            }
        }
        
        java.util.Map<String, Integer> stats = new java.util.HashMap<>();
        stats.put("lowStockCount", lowStockCount);
        stats.put("highStockCount", highStockCount);
        stats.put("totalCount", lowStockCount + highStockCount);
        
        return AjaxResult.success("库存预警统计", stats);
    }

    /**
     * 验证库存操作
     */
    public boolean validateStockOperation(Long drugId, Integer quantity, String operationType) {
        if (drugId == null || quantity == null || quantity <= 0) {
            return false;
        }

        if ("OUT".equals(operationType)) {
            DrugStock currentStock = stockMapper.selectByDrugId(drugId);
            if (currentStock == null || currentStock.getCurrentStock() < quantity) {
                return false;
            }
        }

        return true;
    }
    
    /**
     * 获取库存汇总统计
     */
    public AjaxResult getStockSummary() {
        List<DrugStock> allStocks = stockMapper.getAllStocks();
        int totalStock = 0;
        int lowStockCount = 0;
        int normalStockCount = 0;
        int highStockCount = 0;
        
        for (DrugStock stock : allStocks) {
            // 检查stock对象及其属性是否为空
            if (stock != null && stock.getCurrentStock() != null) {
                totalStock += stock.getCurrentStock();
                if (stock.getMinStock() != null && stock.getCurrentStock() <= stock.getMinStock()) {
                    lowStockCount++;
                } else if (stock.getMaxStock() != null && stock.getCurrentStock() >= stock.getMaxStock()) {
                    highStockCount++;
                } else {
                    normalStockCount++;
                }
            }
        }
        
        java.util.Map<String, Object> summary = new java.util.HashMap<>();
        summary.put("totalStock", totalStock);
        summary.put("lowStockCount", lowStockCount);
        summary.put("normalStockCount", normalStockCount);
        summary.put("highStockCount", highStockCount);
        summary.put("totalCount", allStocks.size());
        
        return AjaxResult.success("库存汇总统计", summary);
    }
    
    /**
     * 获取库存趋势数据（按时间统计出入库数量）
     */
    public AjaxResult getStockTrends(String startDate, String endDate) {
        // 搜索交易记录
        java.util.HashMap<String, Object> params = new java.util.HashMap<>();
        if (startDate != null && !startDate.isEmpty()) {
            params.put("startDate", startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            params.put("endDate", endDate + " 23:59:59");
        }
        
        List<StockTransaction> transactions = stockMapper.searchTransactions(params);
        
        // 按日期统计出入库数量
        java.util.Map<String, java.util.Map<String, Integer>> trends = new java.util.TreeMap<>();
        
        for (StockTransaction transaction : transactions) {
            // 检查transaction对象及其属性是否为空
            if (transaction != null && transaction.getTransactionDate() != null) {
                String date = new java.text.SimpleDateFormat("yyyy-MM-dd").format(transaction.getTransactionDate()); // 提取日期部分
                trends.putIfAbsent(date, new java.util.HashMap<>());
                java.util.Map<String, Integer> dayData = trends.get(date);
                
                if (dayData != null && transaction.getQuantity() != null) {
                    if ("IN".equals(transaction.getTransactionType())) {
                        dayData.put("in", dayData.getOrDefault("in", 0) + transaction.getQuantity());
                    } else if ("OUT".equals(transaction.getTransactionType())) {
                        dayData.put("out", dayData.getOrDefault("out", 0) + transaction.getQuantity());
                    }
                }
            }
        }
        
        return AjaxResult.success("库存趋势数据", trends);
    }
}