package com.example.prjbackend.controller;

import com.example.prjbackend.common.core.controller.BaseController;
import com.example.prjbackend.common.core.domain.AjaxResult;
import com.example.prjbackend.common.core.page.TableDataInfo;
import com.example.prjbackend.domain.Category;
import com.example.prjbackend.domain.Drug;
import com.example.prjbackend.domain.DrugDetail;
import com.example.prjbackend.domain.DrugQueryParam;
import com.example.prjbackend.service.CategoryService;
import com.example.prjbackend.service.DrugService;
import com.example.prjbackend.utils.security.JwtUtil;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@CrossOrigin
@RestController
@RequestMapping("/drug")
public class DrugController extends BaseController {
    @Autowired
    DrugService drugService;

    @GetMapping
    public TableDataInfo list(DrugQueryParam param){
        startPage();
        List<Drug> list=drugService.findByParam(param);
        return getDataByPage(list);
    }

    @PostMapping("/upload")  // /drug/upload
    public String uploadPhoto(MultipartFile file) throws IOException { // a.jpg
        String ext = "."+FilenameUtils.getExtension(file.getOriginalFilename());
        String pre=UUID.randomUUID().toString().replace("-","");
        String filePath="../photo/"+pre+ext; // 8312312409AD....292.jpg
        FileUtils.copyInputStreamToFile(file.getInputStream(),new File(filePath));
        return filePath.replace("..","");
    }
    @PostMapping
    public AjaxResult add(@RequestBody Drug drug){
        return toAjax(drugService.add(drug));
    }

    @PutMapping
    public AjaxResult edit(@RequestBody Drug drug){
        return toAjax(drugService.update(drug));
    }

    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids){
        int totalDeleted = 0;
        for (Long id : ids) {
            totalDeleted += drugService.delete(id);
        }
        return toAjax(totalDeleted);
    }
    
    @PostMapping("/purchase")
    public AjaxResult purchase(@RequestParam Long drugId, @RequestParam(defaultValue = "1") Integer quantity, @RequestHeader("Authorization") String token) {
        try {
            // 验证token
            String username = JwtUtil.getUsernameFromToken(token.replace("Bearer ", ""));
            if (username == null) {
                return AjaxResult.error("无效的令牌");
            }
            
            // 执行购买操作
            boolean success = drugService.purchaseDrug(drugId, quantity, username);
            if (success) {
                return AjaxResult.success("购买成功");
            } else {
                return AjaxResult.error("购买失败，可能是库存不足");
            }
        } catch (Exception e) {
            return AjaxResult.error("购买过程中发生错误: " + e.getMessage());
        }
    }
}
