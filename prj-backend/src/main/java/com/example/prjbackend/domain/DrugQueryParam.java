package com.example.prjbackend.domain;

import lombok.Data;

@Data
public class DrugQueryParam {
    Long catId;
    String name;
    String descp;
    Double price1;
    Double price2;
    Integer quantity1;
    Integer quantity2;

    public void setName(String name) {
        this.name = name;
        if("".equals(this.name)){
            this.name=null;
        }
    }

    public void setDescp(String descp) {
        this.descp = descp;
        if("".equals(this.descp)){
            this.descp=null;
        }
    }
}
