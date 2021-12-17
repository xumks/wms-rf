package com.jdkukarf.model.entity;

public class TransferDetailEntity extends BaseEntity {

    public Double qtyAdOut; //调整待减
    public Double qtyAdIn; //调整待增数
    public Double qtyTfIn; //转移代入
    public Double qtyTfOut; //转移代出
    public Double qtyQc; //待质检数
    public String ownerCode; //货主编码
    public String ownerName; //货主名称
    public String printUom; //单位
    public String cdprDesc; //单位描述
    public String skuCode; //商品代码
    public String skuName; //商品名称
    public String locCode; //库位
    public String lotNum; //批次
    public String traceId; //托盘
    public Integer qty; //数量
    public Integer qtyAvailable; //可用数
    public Integer qtyPrealloc; //预配数
    public Integer qtyAlloc; //分配数
    public Integer qtyHold; //冻结数
    public Integer qtyPk; //拣货数
    public Integer qtyPaOut; //上架待出
    public Integer qtyRpOut; //补货待出
    public Integer qtyMvOut; //移动待出
    public Integer qtyPaIn; //上架待入
    public Integer qtyRpIn;  //补货待入
    public Integer qtyMvIn; //移动待入
    public String lotAtt01; //批次属性01
    public String lotAtt02; //批次属性02
    public String lotAtt03; //批次属性03
    public String lotAtt04;  //批次属性04
    public String lotAtt05; //批次属性05
    public String lotAtt06; //批次属性06
    public String lotAtt07; //批次属性07
    public String lotAtt08; //批次属性08
    public String lotAtt09; //批次属性09
    public String lotAtt10; //批次属性10
    public String lotAtt11; //批次属性11
    public String lotAtt12; //批次属性06
    public String lotConfigs; //批次属性配置
    public String packageConfigs; //包装规格
    public String packCode; //包装代码
    public Integer qtyUom; //包装数量
    public String isAllowMv; //是否可移动
    public Double weight; //库存重量
    public String formatCode; //商品形态
    public Double skuWeight; //商品重量
    public Double avgWeight; //平均重量
    public String isSerial;
    public String isSerialLoc;
    public String isSerialLocAlloc;

    public Double getQtyAdOut() {
        return qtyAdOut;
    }

    public void setQtyAdOut(Double qtyAdOut) {
        this.qtyAdOut = qtyAdOut;
    }

    public Double getQtyAdIn() {
        return qtyAdIn;
    }

    public void setQtyAdIn(Double qtyAdIn) {
        this.qtyAdIn = qtyAdIn;
    }

    public Double getQtyTfIn() {
        return qtyTfIn;
    }

    public void setQtyTfIn(Double qtyTfIn) {
        this.qtyTfIn = qtyTfIn;
    }

    public Double getQtyTfOut() {
        return qtyTfOut;
    }

    public void setQtyTfOut(Double qtyTfOut) {
        this.qtyTfOut = qtyTfOut;
    }

    public Double getQtyQc() {
        return qtyQc;
    }

    public void setQtyQc(Double qtyQc) {
        this.qtyQc = qtyQc;
    }

    public String getOwnerCode() {
        return ownerCode;
    }

    public void setOwnerCode(String ownerCode) {
        this.ownerCode = ownerCode;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getPrintUom() {
        return printUom;
    }

    public void setPrintUom(String printUom) {
        this.printUom = printUom;
    }

    public String getCdprDesc() {
        return cdprDesc;
    }

    public void setCdprDesc(String cdprDesc) {
        this.cdprDesc = cdprDesc;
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

    public String getLocCode() {
        return locCode;
    }

    public void setLocCode(String locCode) {
        this.locCode = locCode;
    }

    public String getLotNum() {
        return lotNum;
    }

    public void setLotNum(String lotNum) {
        this.lotNum = lotNum;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public Integer getQty() {
        return qty;
    }

    public void setQty(Integer qty) {
        this.qty = qty;
    }

    public Integer getQtyAvailable() {
        return qtyAvailable;
    }

    public void setQtyAvailable(Integer qtyAvailable) {
        this.qtyAvailable = qtyAvailable;
    }

    public Integer getQtyPrealloc() {
        return qtyPrealloc;
    }

    public void setQtyPrealloc(Integer qtyPrealloc) {
        this.qtyPrealloc = qtyPrealloc;
    }

    public Integer getQtyAlloc() {
        return qtyAlloc;
    }

    public void setQtyAlloc(Integer qtyAlloc) {
        this.qtyAlloc = qtyAlloc;
    }

    public Integer getQtyHold() {
        return qtyHold;
    }

    public void setQtyHold(Integer qtyHold) {
        this.qtyHold = qtyHold;
    }

    public Integer getQtyPk() {
        return qtyPk;
    }

    public void setQtyPk(Integer qtyPk) {
        this.qtyPk = qtyPk;
    }

    public Integer getQtyPaOut() {
        return qtyPaOut;
    }

    public void setQtyPaOut(Integer qtyPaOut) {
        this.qtyPaOut = qtyPaOut;
    }

    public Integer getQtyRpOut() {
        return qtyRpOut;
    }

    public void setQtyRpOut(Integer qtyRpOut) {
        this.qtyRpOut = qtyRpOut;
    }

    public Integer getQtyMvOut() {
        return qtyMvOut;
    }

    public void setQtyMvOut(Integer qtyMvOut) {
        this.qtyMvOut = qtyMvOut;
    }

    public Integer getQtyPaIn() {
        return qtyPaIn;
    }

    public void setQtyPaIn(Integer qtyPaIn) {
        this.qtyPaIn = qtyPaIn;
    }

    public Integer getQtyRpIn() {
        return qtyRpIn;
    }

    public void setQtyRpIn(Integer qtyRpIn) {
        this.qtyRpIn = qtyRpIn;
    }

    public Integer getQtyMvIn() {
        return qtyMvIn;
    }

    public void setQtyMvIn(Integer qtyMvIn) {
        this.qtyMvIn = qtyMvIn;
    }

    public void setQtyUom(Integer qtyUom) {
        this.qtyUom = qtyUom;
    }

    public Integer getQtyUom() {
        return qtyUom;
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

    public String getPackCode() {
        return packCode;
    }

    public void setPackCode(String packCode) {
        this.packCode = packCode;
    }

    public String getIsAllowMv() {
        return isAllowMv;
    }

    public void setIsAllowMv(String isAllowMv) {
        this.isAllowMv = isAllowMv;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public String getFormatCode() {
        return formatCode;
    }

    public void setFormatCode(String formatCode) {
        this.formatCode = formatCode;
    }

    public Double getSkuWeight() {
        return skuWeight;
    }

    public void setSkuWeight(Double skuWeight) {
        this.skuWeight = skuWeight;
    }

    public Double getAvgWeight() {
        return avgWeight;
    }

    public void setAvgWeight(Double avgWeight) {
        this.avgWeight = avgWeight;
    }

    public String getIsSerial() {
        return isSerial;
    }

    public void setIsSerial(String isSerial) {
        this.isSerial = isSerial;
    }

    public String getLotConfigs() {
        return lotConfigs;
    }

    public void setLotConfigs(String lotConfigs) {
        this.lotConfigs = lotConfigs;
    }

    public String getPackageConfigs() {
        return packageConfigs;
    }

    public void setPackageConfigs(String packageConfigs) {
        this.packageConfigs = packageConfigs;
    }

    public String getIsSerialLoc() {
        return isSerialLoc;
    }

    public void setIsSerialLoc(String isSerialLoc) {
        this.isSerialLoc = isSerialLoc;
    }

    public String getIsSerialLocAlloc() {
        return isSerialLocAlloc;
    }

    public void setIsSerialLocAlloc(String isSerialLocAlloc) {
        this.isSerialLocAlloc = isSerialLocAlloc;
    }
}
