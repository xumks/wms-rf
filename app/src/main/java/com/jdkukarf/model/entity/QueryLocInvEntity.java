package com.jdkukarf.model.entity;

public class QueryLocInvEntity extends BaseEntity {

    /**
     * locationCode : 库位1
     * isFixedPickingLocation : Y
     * skuCode : 物料1
     * skuName : 商品名称1
     */

    private String locationCode;
    private String isFixedPickingLocation;
    private String skuCode;
    private String skuName;

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }

    public String getIsFixedPickingLocation() {
        return isFixedPickingLocation;
    }

    public void setIsFixedPickingLocation(String isFixedPickingLocation) {
        this.isFixedPickingLocation = isFixedPickingLocation;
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
}
