package com.example.prjbackend.domain;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class StockTransaction {
    Long id;
    Long drugId;
    String transactionType;
    Integer quantity;
    String operator;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    Date transactionDate;
    String remark;
    String relatedOrder;
}