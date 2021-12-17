package com.jdkukarf.model.entity;


/**
 * Created by Jimmy on 2019-01-09.
 */

public class ProductionLotConfigEntity extends BaseEntity {

    private String  lotCode;//批次编号
    private String  lotTitle;//批次标签名称
    private String  lotType;//批次数据类型
    private String  isNeed;//是否必填
    private String  lotKey;//批次如果是下拉菜单，则存储其数据字典值
    private String  lotRFTitle;//批次RF标签
    private String  lotFormat;//批次格式
    private String  lotStatus;//批次状态

    public String getLotCode() {
        return lotCode;
    }

    public void setLotCode(String lotCode) {
        this.lotCode = lotCode;
    }

    public String getLotTitle() {
        return lotTitle;
    }

    public void setLotTitle(String lotTitle) {
        this.lotTitle = lotTitle;
    }

    public String getLotType() {
        return lotType;
    }

    public void setLotType(String lotType) {
        this.lotType = lotType;
    }

    public String getIsNeed() {
        return isNeed;
    }

    public void setIsNeed(String isNeed) {
        this.isNeed = isNeed;
    }

    public String getLotKey() {
        return lotKey;
    }

    public void setLotKey(String lotKey) {
        this.lotKey = lotKey;
    }

    public String getLotRFTitle() {
        return lotRFTitle;
    }

    public void setLotRFTitle(String lotRFTitle) {
        this.lotRFTitle = lotRFTitle;
    }

    public String getLotFormat() {
        return lotFormat;
    }

    public void setLotFormat(String lotFormat) {
        this.lotFormat = lotFormat;
    }

    public String getLotStatus() {
        return lotStatus;
    }

    public void setLotStatus(String lotStatus) {
        this.lotStatus = lotStatus;
    }


}
