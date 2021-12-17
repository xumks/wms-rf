package com.jdkukarf.model.entity;

import java.util.List;

public class QuerySkuLocInvEntity extends BaseEntity {

    /**
     * ownerName : 货主1
     * isFixedPickingLocation : Y
     * skuCode : 物料1
     * skuName : 商品名称1
     * locInvBeans : [{"locationCode":"库位编码1","locInv":1.2}]
     */

    private String ownerName;
    private String isFixedPickingLocation;
    private String skuCode;
    private String skuName;
    private List<LocInvBeansBean> locInvBeans;

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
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

    public List<LocInvBeansBean> getLocInvBeans() {
        return locInvBeans;
    }

    public void setLocInvBeans(List<LocInvBeansBean> locInvBeans) {
        this.locInvBeans = locInvBeans;
    }

    public static class LocInvBeansBean {
        /**
         * locationCode : 库位编码1
         * locInv : 1.2
         */

        private String locationCode;
        private String locInv;

        public String getLocationCode() {
            return locationCode;
        }

        public void setLocationCode(String locationCode) {
            this.locationCode = locationCode;
        }

        public String getLocInv() {
            return locInv;
        }

        public void setLocInv(String locInv) {
            this.locInv = locInv;
        }
    }
}
