package com.jdkukarf.model.entity;

public class TransferProductEntity extends BaseEntity {

    private String formatCode;  //商品形态
    private String ownerCode; //货主编码
    private String ownerName; //货主
    private String modifierLoginName;
    private String cdpaFormat; //包装规名称
    private String toUom; //单位
    private String parentSkuCode; //父件商品
    private String skuName; //商品名称
    private String modifierUserNameCn;
    private String creatorUserNameCn;
    private String locCode; //库位
    private String packCode; //包装规格
    private String lotAtt01;
    private String lotAtt02;
    private String lotAtt03;
    private String lotAtt04;
    private String lotAtt05;
    private String lotAtt06;
    private String lotAtt07;
    private String lotAtt08;
    private String lotAtt09;
    private String lotAtt10;
    private String creatorLoginName;
    private String traceId; //跟踪号
    private String lotNum; //批次号
    private double weight; //重量
    private double mvWeight; //移动重量
    private String isSerialLoc; //是否序列号库位管理
    private String serialNo; //序列号
    private String parentSerialNo;  //父件序列号
    private String lotAtt12;
    private String skuCode;
    private String lotAtt11;
    private String status;
    private String toLoc;
    private String toTraceId;
    private String mvStatus ;  //移库状态 0：正常，1：虚拟
//    private Date  modifyTime;
//    private Date createTime;

    public String getFormatCode() {
        return formatCode;
    }

    public void setFormatCode(String formatCode) {
        this.formatCode = formatCode;
    }

    public String getOwnerCode() {
        return ownerCode;
    }

    public void setOwnerCode(String ownerCode) {
        this.ownerCode = ownerCode;
    }

    public String getModifierLoginName() {
        return modifierLoginName;
    }

    public void setModifierLoginName(String modifierLoginName) {
        this.modifierLoginName = modifierLoginName;
    }

    public String getCdpaFormat() {
        return cdpaFormat;
    }

    public void setCdpaFormat(String cdpaFormat) {
        this.cdpaFormat = cdpaFormat;
    }

    public String getToUom() {
        return toUom;
    }

    public void setToUom(String toUom) {
        this.toUom = toUom;
    }

    public String getParentSkuCode() {
        return parentSkuCode;
    }

    public void setParentSkuCode(String parentSkuCode) {
        this.parentSkuCode = parentSkuCode;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public String getModifierUserNameCn() {
        return modifierUserNameCn;
    }

    public void setModifierUserNameCn(String modifierUserNameCn) {
        this.modifierUserNameCn = modifierUserNameCn;
    }

    public String getCreatorUserNameCn() {
        return creatorUserNameCn;
    }

    public void setCreatorUserNameCn(String creatorUserNameCn) {
        this.creatorUserNameCn = creatorUserNameCn;
    }

    public String getLocCode() {
        return locCode;
    }

    public void setLocCode(String locCode) {
        this.locCode = locCode;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getPackCode() {
        return packCode;
    }

    public void setPackCode(String packCode) {
        this.packCode = packCode;
    }

    public String getLotAtt01() {
        return lotAtt01;
    }

    public void setLotAtt01(String lotAtt01) {
        this.lotAtt01 = lotAtt01;
    }

    public String getLotAtt02() {
        return lotAtt02;
    }

    public void setLotAtt02(String lotAtt02) {
        this.lotAtt02 = lotAtt02;
    }

    public String getLotAtt03() {
        return lotAtt03;
    }

    public void setLotAtt03(String lotAtt03) {
        this.lotAtt03 = lotAtt03;
    }

    public String getLotAtt04() {
        return lotAtt04;
    }

    public void setLotAtt04(String lotAtt04) {
        this.lotAtt04 = lotAtt04;
    }

    public String getLotAtt05() {
        return lotAtt05;
    }

    public void setLotAtt05(String lotAtt05) {
        this.lotAtt05 = lotAtt05;
    }

    public String getLotAtt06() {
        return lotAtt06;
    }

    public void setLotAtt06(String lotAtt06) {
        this.lotAtt06 = lotAtt06;
    }

    public String getLotAtt07() {
        return lotAtt07;
    }

    public void setLotAtt07(String lotAtt07) {
        this.lotAtt07 = lotAtt07;
    }

    public String getLotAtt08() {
        return lotAtt08;
    }

    public void setLotAtt08(String lotAtt08) {
        this.lotAtt08 = lotAtt08;
    }

    public String getLotAtt09() {
        return lotAtt09;
    }

    public void setLotAtt09(String lotAtt09) {
        this.lotAtt09 = lotAtt09;
    }

    public String getLotAtt10() {
        return lotAtt10;
    }

    public void setLotAtt10(String lotAtt10) {
        this.lotAtt10 = lotAtt10;
    }

    public String getCreatorLoginName() {
        return creatorLoginName;
    }

    public void setCreatorLoginName(String creatorLoginName) {
        this.creatorLoginName = creatorLoginName;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getLotNum() {
        return lotNum;
    }

    public void setLotNum(String lotNum) {
        this.lotNum = lotNum;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String getIsSerialLoc() {
        return isSerialLoc;
    }

    public void setIsSerialLoc(String isSerialLoc) {
        this.isSerialLoc = isSerialLoc;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getParentSerialNo() {
        return parentSerialNo;
    }

    public void setParentSerialNo(String parentSerialNo) {
        this.parentSerialNo = parentSerialNo;
    }

    public String getLotAtt12() {
        return lotAtt12;
    }

    public void setLotAtt12(String lotAtt12) {
        this.lotAtt12 = lotAtt12;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getLotAtt11() {
        return lotAtt11;
    }

    public void setLotAtt11(String lotAtt11) {
        this.lotAtt11 = lotAtt11;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getToLoc() {
        return toLoc;
    }

    public void setToLoc(String toLoc) {
        this.toLoc = toLoc;
    }

    public String getToTraceId() {
        return toTraceId;
    }

    public void setToTraceId(String toTraceId) {
        this.toTraceId = toTraceId;
    }

    public String getMvStatus() {
        return mvStatus;
    }

    public void setMvStatus(String mvStatus) {
        this.mvStatus = mvStatus;
    }

    public double getMvWeight() {
        return mvWeight;
    }

    public void setMvWeight(double mvWeight) {
        this.mvWeight = mvWeight;
    }
}
