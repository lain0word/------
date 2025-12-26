package com.example.prjbackend.controller;

import com.example.prjbackend.common.core.controller.BaseController;
import com.example.prjbackend.common.core.domain.AjaxResult;
import com.example.prjbackend.common.core.page.TableDataInfo;
import com.example.prjbackend.domain.DrugStock;
import com.example.prjbackend.domain.StockTransaction;
import com.example.prjbackend.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/stock")
public class StockController extends BaseController {
    @Autowired
    private StockService stockService;

    /**
     * 获取指定药品的库存信息
     */
    @GetMapping("/{drugId}")
    public AjaxResult getStockInfo(@PathVariable Long drugId) {
        DrugStock stockInfo = stockService.getStockInfo(drugId);
        if (stockInfo != null) {
            return AjaxResult.success(stockInfo);
        } else {
            return AjaxResult.error("未找到库存信息");
        }
    }

    /**
     * 获取所有库存信息
     */
    @GetMapping
    public TableDataInfo getAllStocks(
        @RequestParam(required = false) Long catId,
        @RequestParam(required = false) String name,
        @RequestParam(required = false) Double price1,
        @RequestParam(required = false) Double price2,
        @RequestParam(required = false) String stockStatus,
        @RequestParam(defaultValue = "1") Integer pageNum,
        @RequestParam(defaultValue = "10") Integer pageSize) {
        
        // 构建查询参数Map
        java.util.Map<String, Object> params = new java.util.HashMap<>();
        if (catId != null && catId != 0) {
            params.put("catId", catId);
        }
        if (name != null && !name.trim().isEmpty()) {
            params.put("name", name);
        }
        if (price1 != null) {
            params.put("price1", price1);
        }
        if (price2 != null) {
            params.put("price2", price2);
        }
        if (stockStatus != null && !stockStatus.trim().isEmpty()) {
            params.put("stockStatus", stockStatus);
        }
        
        startPage();
        List<Map<String, Object>> list = stockService.getStockInfoWithDrugAndCategoryByParams(params);
        return getDataByPage(list);
    }

    /**
     * 入库操作
     */
    @PostMapping("/in")
    public AjaxResult addStock(@RequestBody StockTransaction transaction) {
        return stockService.addStock(
            transaction.getDrugId(), 
            transaction.getQuantity(), 
            transaction.getOperator(), 
            transaction.getRemark()
        );
    }

    /**
     * 出库操作
     */
    @PostMapping("/out")
    public AjaxResult removeStock(@RequestBody StockTransaction transaction) {
        return stockService.removeStock(
            transaction.getDrugId(), 
            transaction.getQuantity(), 
            transaction.getOperator(), 
            transaction.getRemark()
        );
    }

    /**
     * 销售确认操作
     */
    @PostMapping("/confirm-sale")
    public AjaxResult confirmSale(@RequestBody StockTransaction transaction) {
        return stockService.confirmSale(
            transaction.getDrugId(), 
            transaction.getQuantity(), 
            transaction.getOperator(), 
            transaction.getRemark()
        );
    }

    /**
     * 获取交易记录
     */
    @GetMapping("/transactions")
    public TableDataInfo getTransactionHistory(
        @RequestParam(required = false) Long drugId,
        @RequestParam(required = false) String type,
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate,
        @RequestParam(required = false) String operator
    ) {
        startPage();
        List<StockTransaction> list = stockService.searchTransactions(type, startDate, endDate, operator, drugId);
        return getDataByPage(list);
    }

    /**
     * 获取库存警报
     */
    @GetMapping("/alerts")
    public AjaxResult getStockAlerts() {
        return stockService.checkStockAlert();
    }
    
    /**
     * 获取库存预警统计
     */
    @GetMapping("/alert-stats")
    public AjaxResult getStockAlertStats() {
        return stockService.getStockAlertStats();
    }
    
    /**
     * 获取库存汇总统计
     */
    @GetMapping("/summary")
    public AjaxResult getStockSummary() {
        return stockService.getStockSummary();
    }
    
    /**
     * 获取库存趋势数据
     */
    @GetMapping("/trends")
    public AjaxResult getStockTrends(
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate) {
        return stockService.getStockTrends(startDate, endDate);
    }
}