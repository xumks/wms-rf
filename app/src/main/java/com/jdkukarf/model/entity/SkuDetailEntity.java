package com.jdkukarf.model.entity;

/**
 * yuxueqing
 * 2022-03-01
 */
public class SkuDetailEntity extends BaseEntity {
    public String skuCode;//商品编码
    public String ownerCode;//货主编码
    public String modelNo; //番号
    public String workNo; //工单号
    public Double qty;//数量

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getOwnerCode() {
        return ownerCode;
    }

    public void setOwnerCode(String ownerCode) {
        this.ownerCode = ownerCode;
    }

    public String getModelNo() {
        return modelNo;
    }

    public void setModelNo(String modelNo) {
        this.modelNo = modelNo;
    }

    public String getWorkNo() {
        return workNo;
    }

    public void setWorkNo(String workNo) {
        this.workNo = workNo;
    }

    public Double getQty() {
        return qty;
    }

    public void setQty(Double qty) {
        this.qty = qty;
    }
}
