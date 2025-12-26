package com.example.prjbackend.service;

import com.example.prjbackend.domain.Drug;
import com.example.prjbackend.domain.DrugDetail;
import com.example.prjbackend.domain.DrugQueryParam;
import com.example.prjbackend.mapper.DrugMapper;
import com.example.prjbackend.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DrugServiceImpl implements DrugService {

    @Autowired
    private DrugMapper drugMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<Drug> findAll() {
        return drugMapper.findAll();
    }

    @Override
    public List<Drug> findByParam(DrugQueryParam param) {
        return drugMapper.findByParam(param);
    }

    @Override
    public DrugDetail findById(Long id) {
        Drug drug = drugMapper.findById(id);
        if (drug == null) {
            return null;
        }
        DrugDetail detail = new DrugDetail();
        detail.setId(drug.getId());
        detail.setName(drug.getName());
        detail.setPhotoUrl(drug.getPhotoUrl());
        detail.setPrice(drug.getPrice());
        detail.setDescp(drug.getDescp());
        detail.setReleaseDate(drug.getReleaseDate());
        detail.setCatId(drug.getCatId());
        detail.setQuantity(drug.getQuantity());
        if (drug.getCatId() != null) {
            detail.setCategoryName(categoryMapper.findById(drug.getCatId().intValue()).getName());
        }
        return detail;
    }

    @Override
    public int add(Drug drug) {
        return drugMapper.add(drug);
    }

    @Override
    public int update(Drug drug) {
        return drugMapper.update(drug);
    }

    @Override
    public int delete(Long id) {
        return drugMapper.delete(id);
    }

    @Override
    public boolean purchaseDrug(Long drugId, Integer quantity, String username) {
        // 获取当前药品信息
        Drug drug = drugMapper.findById(drugId);
        if (drug == null) {
            return false; // 药品不存在
        }

        // 检查库存是否足够
        if (drug.getQuantity() < quantity) {
            return false; // 库存不足
        }

        // 更新库存数量
        drug.setQuantity(drug.getQuantity() - quantity);
        int result = drugMapper.update(drug);

        return result > 0;
    }
}
