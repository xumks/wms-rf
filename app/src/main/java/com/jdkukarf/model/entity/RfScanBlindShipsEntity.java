package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/4/2.
 */

public class RfScanBlindShipsEntity extends BaseEntity {

    private String serialNo; //序列号
    private String skuCode; //商品
    private String modelNo;//番号
    private String lotNum;//批号
    private String LocCode;  //库位
    private String pSerial;  //父件序列号
    private String lotNo;  //批次号
    private String ownerCode;  //货主
    private String logisticNo; //物流单号
    private String sourceSystem; //序列号来源。U9、MES

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getModelNo() {
        return modelNo;
    }

    public void setModelNo(String modelNo) {
        this.modelNo = modelNo;
    }

    public String getLotNum() {
        return lotNum;
    }

    public void setLotNum(String lotNum) {
        this.lotNum = lotNum;
    }

    public String getLocCode() {
        return LocCode;
    }

    public void setLocCode(String locCode) {
        LocCode = locCode;
    }

    public String getpSerial() {
        return pSerial;
    }

    public void setpSerial(String pSerial) {
        this.pSerial = pSerial;
    }

    public String getLotNo() {
        return lotNo;
    }

    public void setLotNo(String lotNo) {
        this.lotNo = lotNo;
    }

    public String getOwnerCode() {
        return ownerCode;
    }

    public void setOwnerCode(String ownerCode) {
        this.ownerCode = ownerCode;
    }

    public String getLogisticNo() {
        return logisticNo;
    }

    public void setLogisticNo(String logisticNo) {
        this.logisticNo = logisticNo;
    }

    public String getSourceSystem() {
        return sourceSystem;
    }

    public void setSourceSystem(String sourceSystem) {
        this.sourceSystem = sourceSystem;
    }
}
