package com.example.prjbackend.domain;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class DrugStock {
    Long id;
    Long drugId;
    Integer currentStock;
    Integer minStock;
    Integer maxStock;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    Date lastUpdated;
}