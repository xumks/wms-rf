package com.jdkukarf.model.entity;

import java.util.Map;

/**
 * Created by 89005386 on 2019/1/10.
 */

public class SerialDetailRequest extends BaseEntity {

    public String soNo; //出库单号
    public String allocId; //分配ID
    public String serialNo; //序列号
    public String locCode; //库位
    public String def5; //规格
    public String def4; //货号
    public String isSerial; //是否序列号齐套商品
    public String skuCode; //商品代码
    public String skuName; //商品名称
    public String qtyUnpkEa; //任务拣货数据
    public String traceId; //跟踪号
    public String lotAtt05;//番号
    public String ownerCode;//货主
    private String parentSerialNo;//父序列号
    // 匹配到的待拣清单
    private Map<Integer, String> pickNoMap;

    public String getSoNo() {
        return soNo;
    }

    public void setSoNo(String soNo) {
        this.soNo = soNo;
    }

    public String getAllocId() {
        return allocId;
    }

    public void setAllocId(String allocId) {
        this.allocId = allocId;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getLocCode() {
        return locCode;
    }

    public void setLocCode(String locCode) {
        this.locCode = locCode;
    }

    public String getDef5() {
        return def5;
    }

    public void setDef5(String def5) {
        this.def5 = def5;
    }

    public String getDef4() {
        return def4;
    }

    public void setDef4(String def4) {
        this.def4 = def4;
    }

    public String getIsSerial() {
        return isSerial;
    }

    public void setIsSerial(String isSerial) {
        this.isSerial = isSerial;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getQtyUnpkEa() {
        return qtyUnpkEa;
    }

    public void setQtyUnpkEa(String qtyUnpkEa) {
        this.qtyUnpkEa = qtyUnpkEa;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getLotAtt05() {
        return lotAtt05;
    }

    public void setLotAtt05(String lotAtt05) {
        this.lotAtt05 = lotAtt05;
    }

    public String getOwnerCode() {
        return ownerCode;
    }

    public void setOwnerCode(String ownerCode) {
        this.ownerCode = ownerCode;
    }

    public String getParentSerialNo() {
        return parentSerialNo;
    }

    public void setParentSerialNo(String parentSerialNo) {
        this.parentSerialNo = parentSerialNo;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public Map<Integer, String> getPickNoMap() {
        return pickNoMap;
    }

    public void setPickNoMap(Map<Integer, String> pickNoMap) {
        this.pickNoMap = pickNoMap;
    }
}
