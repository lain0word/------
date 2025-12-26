import axios from "../utils/request"

// 获取库存信息
export function getStockInfo(drugId) {
    return axios.get(`/stock/${drugId}`)
}

// 获取所有库存信息
export function getAllStocks(params) {
    return axios.get("/stock", { params: params })
}

// 入库操作
export function addStock(data) {
    return axios.post("/stock/in", data)
}

// 出库操作
export function removeStock(data) {
    return axios.post("/stock/out", data)
}

// 销售确认操作
export function confirmSale(data) {
    return axios.post("/stock/confirm-sale", data)
}

// 获取交易记录
export function getTransactionHistory(drugId) {
    return axios.get(`/stock/transactions`, { params: { drugId } })
}

// 搜索交易记录
export function searchTransactions(params) {
    return axios.get("/stock/transactions", { params: params })
}

// 获取库存警报
export function getStockAlerts() {
    return axios.get("/stock/alerts")
}

// 获取库存预警统计
export function getStockAlertStats() {
    return axios.get("/stock/alert-stats")
}

// 获取库存汇总统计
export function getStockSummary() {
    return axios.get("/stock/summary")
}

// 获取库存趋势数据
export function getStockTrends(params) {
    return axios.get("/stock/trends", { params: params })
}