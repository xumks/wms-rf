package com.jdkukarf.model.entity;

public class QcScanSerialNumberEntity extends BaseEntity {

    /**
     * itemNo : sdsada
     * number : 23
     * productionFactory : 12f
     * realSerialNumber : 1232131/1
     * skuCode : 283232*sds
     * skuName : 杯子
     * specifications : 撒大苏打
     */

    private String itemNo;
    private String number;
    private String productionFactory;
    private String realSerialNumber;
    private String skuCode;
    private String skuName;
    private String specifications;

    public String getItemNo() {
        return itemNo;
    }

    public void setItemNo(String itemNo) {
        this.itemNo = itemNo;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getProductionFactory() {
        return productionFactory;
    }

    public void setProductionFactory(String productionFactory) {
        this.productionFactory = productionFactory;
    }

    public String getRealSerialNumber() {
        return realSerialNumber;
    }

    public void setRealSerialNumber(String realSerialNumber) {
        this.realSerialNumber = realSerialNumber;
    }


    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public String getSpecifications() {
        return specifications;
    }

    public void setSpecifications(String specifications) {
        this.specifications = specifications;
    }
}
