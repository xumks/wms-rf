package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/4/23.
 */

public class UserWareHousesEntity extends BaseEntity {

    private String wareHouseName;
    private String wareHouseCode;
    private String wareHouseId;

    public String getWareHouseName() {
        return wareHouseName;
    }

    public void setWareHouseName(String wareHouseName) {
        this.wareHouseName = wareHouseName;
    }

    public String getWareHouseCode() {
        return wareHouseCode;
    }

    public void setWareHouseCode(String wareHouseCode) {
        this.wareHouseCode = wareHouseCode;
    }

    public String getWareHouseId() {
        return wareHouseId;
    }

    public void setWareHouseId(String wareHouseId) {
        this.wareHouseId = wareHouseId;
    }
}
