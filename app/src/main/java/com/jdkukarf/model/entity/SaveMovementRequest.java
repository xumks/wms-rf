package com.jdkukarf.model.entity;

public class SaveMovementRequest {
    //货主编码，必填
    public String ownerCode;
    //货主名，必填
    public String ebcuNameCn;
    //商品编码，必填
    public String skuCode;
    //商品名，必填
    public String skuName;
    //包装规格，必填
    public String packCode;
    //
    public String cdpaFormat;
    //源库位，必填
    public String fmLoc;
    //源跟踪号，必填
    public String fmTraceId;
    //源数量，必填
    public double fmQty;
    //目标库位，必填
    public String toLoc;
    //目标跟踪号，必填
    public String toTraceId; //为空默认*
    //移动数量EA，必填
    public double toQty;
    //目标移动数量UOM，必填
    public double toQtyUom;
    //目标移动单位，必填
    public String toUom;
    //目标移动单位描述
    public String toUomDesc;
    //数量
    public String cdprQuantity;
    //批次号，必填
    public String lotNum;
    //批次属性01
    public String lotAtt01;
    //批次属性02
    public String lotAtt02;
    //批次属性03
    public String lotAtt03;
    //批次属性04
    public String lotAtt04;
    //批次属性05
    public String lotAtt05;
    //批次属性06
    public String lotAtt06;
    //批次属性07
    public String lotAtt07;
    //批次属性08
    public String lotAtt08;
    //批次属性09
    public String lotAtt09;
    //批次属性10
    public String lotAtt10;
    //批次属性11
    public String lotAtt11;
    //批次属性06
    public String lotAtt12;
    //可用数
    public String availablenum;
    //是否可移动
    public String isAllowMv;
    // 库存重量，必填
    public Double mvWeight;

    public String getOwnerCode() {
        return ownerCode;
    }

    public void setOwnerCode(String ownerCode) {
        this.ownerCode = ownerCode;
    }

    public String getEbcuNameCn() {
        return ebcuNameCn;
    }

    public void setEbcuNameCn(String ebcuNameCn) {
        this.ebcuNameCn = ebcuNameCn;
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

    public String getPackCode() {
        return packCode;
    }

    public void setPackCode(String packCode) {
        this.packCode = packCode;
    }

    public String getCdpaFormat() {
        return cdpaFormat;
    }

    public void setCdpaFormat(String cdpaFormat) {
        this.cdpaFormat = cdpaFormat;
    }

    public String getFmLoc() {
        return fmLoc;
    }

    public void setFmLoc(String fmLoc) {
        this.fmLoc = fmLoc;
    }

    public String getFmTraceId() {
        return fmTraceId;
    }

    public void setFmTraceId(String fmTraceId) {
        this.fmTraceId = fmTraceId;
    }

    public double getFmQty() {
        return fmQty;
    }

    public void setFmQty(double fmQty) {
        this.fmQty = fmQty;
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

    public double getToQty() {
        return toQty;
    }

    public void setToQty(double toQty) {
        this.toQty = toQty;
    }

    public double getToQtyUom() {
        return toQtyUom;
    }

    public void setToQtyUom(double toQtyUom) {
        this.toQtyUom = toQtyUom;
    }

    public String getToUom() {
        return toUom;
    }

    public void setToUom(String toUom) {
        this.toUom = toUom;
    }

    public String getToUomDesc() {
        return toUomDesc;
    }

    public void setToUomDesc(String toUomDesc) {
        this.toUomDesc = toUomDesc;
    }

    public String getCdprQuantity() {
        return cdprQuantity;
    }

    public void setCdprQuantity(String cdprQuantity) {
        this.cdprQuantity = cdprQuantity;
    }

    public String getLotNum() {
        return lotNum;
    }

    public void setLotNum(String lotNum) {
        this.lotNum = lotNum;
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

    public String getLotAtt11() {
        return lotAtt11;
    }

    public void setLotAtt11(String lotAtt11) {
        this.lotAtt11 = lotAtt11;
    }

    public String getLotAtt12() {
        return lotAtt12;
    }

    public void setLotAtt12(String lotAtt12) {
        this.lotAtt12 = lotAtt12;
    }

    public String getAvailablenum() {
        return availablenum;
    }

    public void setAvailablenum(String availablenum) {
        this.availablenum = availablenum;
    }

    public String getIsAllowMv() {
        return isAllowMv;
    }

    public void setIsAllowMv(String isAllowMv) {
        this.isAllowMv = isAllowMv;
    }

    public Double getMvWeight() {
        return mvWeight;
    }

    public void setMvWeight(Double mvWeight) {
        this.mvWeight = mvWeight;
    }
}
