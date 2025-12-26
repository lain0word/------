package com.example.prjbackend.service;

import com.example.prjbackend.domain.Drug;
import com.example.prjbackend.domain.DrugDetail;
import com.example.prjbackend.domain.DrugQueryParam;

import java.util.List;

public interface DrugService {
    List<Drug> findAll();
    List<Drug> findByParam(DrugQueryParam param);
    DrugDetail findById(Long id);
    int add(Drug drug);
    int update(Drug drug);
    int delete(Long id);
    boolean purchaseDrug(Long drugId, Integer quantity, String username);
}