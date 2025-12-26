package com.example.prjbackend.mapper;

import com.example.prjbackend.domain.DrugStock;
import com.example.prjbackend.domain.StockTransaction;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface StockMapper {
    // DrugStock相关操作
    @Insert("insert into drug_stock(drug_id, current_stock, min_stock, max_stock) " +
            "values(#{drugId}, #{currentStock}, #{minStock}, #{maxStock})")
    int addStock(DrugStock stock);

    @Update("update drug_stock set current_stock=#{currentStock}, min_stock=#{minStock}, " +
            "max_stock=#{maxStock}, last_updated=NOW() where drug_id=#{drugId}")
    int updateDrugStock(DrugStock stock);

    @Select("select * from drug_stock where drug_id=#{drugId}")
    DrugStock selectByDrugId(Long drugId);

    @Select("select * from drug_stock")
    List<DrugStock> getAllStocks();

    @Select("SELECT ds.id, ds.drug_id as drugId, ds.current_stock as currentStock, ds.min_stock as minStock, ds.max_stock as maxStock, ds.last_updated as lastUpdated, d.name as name, d.price, d.photoUrl as photoUrl, c.name as categoryName " +
            "FROM drug_stock ds " +
            "LEFT JOIN drug d ON ds.drug_id = d.id " +
            "LEFT JOIN category c ON d.cat_id = c.id")
    List<Map<String, Object>> getStockInfoWithDrugAndCategory();

    @Select("<script>" +
            "SELECT ds.id, ds.drug_id as drugId, ds.current_stock as currentStock, ds.min_stock as minStock, ds.max_stock as maxStock, ds.last_updated as lastUpdated, d.name as name, d.price, d.photoUrl as photoUrl, c.name as categoryName " +
            "FROM drug_stock ds " +
            "LEFT JOIN drug d ON ds.drug_id = d.id " +
            "LEFT JOIN category c ON d.cat_id = c.id " +
            "<where>" +
            "<if test='params.catId != null and params.catId != 0'>AND c.id = #{params.catId}</if>" +
            "<if test='params.name != null and params.name != \"\"'>AND d.name LIKE CONCAT('%', #{params.name}, '%')</if>" +
            "<if test='params.price1 != null'>AND d.price &gt;= #{params.price1}</if>" +
            "<if test='params.price2 != null'>AND d.price &lt;= #{params.price2}</if>" +
            "<if test='params.stockStatus != null and params.stockStatus != \"\"'>" +
                "<choose>" +
                    "<when test='params.stockStatus == \"low\"'>AND ds.current_stock &lt;= ds.min_stock</when>" +
                    "<when test='params.stockStatus == \"high\"'>AND ds.current_stock &gt;= ds.max_stock</when>" +
                    "<otherwise>AND ds.current_stock &gt; ds.min_stock AND ds.current_stock &lt; ds.max_stock</otherwise>" +
                "</choose>" +
            "</if>" +
            "</where>" +
            "</script>")
    List<Map<String, Object>> getStockInfoWithDrugAndCategoryByParams(@Param("params") Map<String, Object> params);

    @Update("update drug_stock set current_stock=current_stock+#{quantity}, last_updated=NOW() where drug_id=#{drugId}")
    int updateStockQuantity(@Param("drugId") Long drugId, @Param("quantity") Integer quantity);

    // StockTransaction相关操作
    @Insert("insert into stock_transaction(drug_id, transaction_type, quantity, operator, remark, related_order) " +
            "values(#{drugId}, #{transactionType}, #{quantity}, #{operator}, #{remark}, #{relatedOrder})")
    int insertStockTransaction(StockTransaction transaction);

    @Select("select * from stock_transaction where drug_id=#{drugId} order by transaction_date desc")
    List<StockTransaction> getTransactionsByDrugId(Long drugId);

    @Select("select * from stock_transaction where transaction_type=#{type} order by transaction_date desc")
    List<StockTransaction> getTransactionsByType(String type);

    @Select("<script>" +
            "SELECT * FROM stock_transaction " +
            "<where>" +
            "<if test='params.drugId != null'>AND drug_id = #{params.drugId}</if>" +
            "<if test='params.transactionType != null and params.transactionType != \"\"'>AND transaction_type = #{params.transactionType}</if>" +
            "<if test='params.startDate != null'>AND transaction_date &gt;= #{params.startDate}</if>" +
            "<if test='params.endDate != null'>AND transaction_date &lt;= #{params.endDate}</if>" +
            "<if test='params.operator != null and params.operator != \"\"'>AND operator = #{params.operator}</if>" +
            "</where>" +
            "ORDER BY transaction_date DESC" +
            "</script>")
    List<StockTransaction> searchTransactions(@Param("params") Map<String, Object> params);
}