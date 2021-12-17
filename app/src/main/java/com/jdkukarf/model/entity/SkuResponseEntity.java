package com.jdkukarf.model.entity;

import java.util.ArrayList;

/**
 * Created by Jimmy on 2019/1/15.
 */

public class SkuResponseEntity extends BaseEntity {

    public String reserveCode;//上架库位指定规则
    public String paRule;//上架规则
    public String ownerCode; //货主编码
    public String ownerName;//货主名称
    public String skuCode;//商品编码
    public String skuName ;//商品名称
    public String packCode;//包装编码
    public String cdpaFormat;//包装规格
    public String isSerial;//是否序列号管理
    public double skuWeight;//商品重量
    /**
     * STANDARD：标品
     * NON_STANDARD_AVGWEIGHT：非标品-平均重
     * NON_STANDARD_WEIGHT：非标品-称重
     * BULK：散货
     **/
    public String formatCode;
    public int cdprTi ;
    public int cdprHi;
    public ArrayList<ProductionPackageConfigEntity> packageConfigs;//包装规格
    public ArrayList<ProductionLotConfigEntity> lotConfigs ;//批次属性配置

    public ArrayList<ProductionPackageConfigEntity> getPackageConfigs() {
        return packageConfigs;
    }

    public void setPackageConfigs(ArrayList<ProductionPackageConfigEntity> packageConfigs) {
        this.packageConfigs = packageConfigs;
    }

    public ArrayList<ProductionLotConfigEntity> getLotConfigs() {
        return lotConfigs;
    }

    public void setLotConfigs(ArrayList<ProductionLotConfigEntity> lotConfigs) {
        this.lotConfigs = lotConfigs;
    }

    public int getCdprTi() {
        return cdprTi;
    }

    public void setCdprTi(int cdprTi) {
        this.cdprTi = cdprTi;
    }

    public int getCdprHi() {
        return cdprHi;
    }

    public void setCdprHi(int cdprHi) {
        this.cdprHi = cdprHi;
    }

    public String getReserveCode() {
        return reserveCode;
    }

    public void setReserveCode(String reserveCode) {
        this.reserveCode = reserveCode;
    }

    public String getPaRule() {
        return paRule;
    }

    public void setPaRule(String paRule) {
        this.paRule = paRule;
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

    public String getIsSerial() {
        return isSerial;
    }

    public void setIsSerial(String isSerial) {
        this.isSerial = isSerial;
    }

    public double getSkuWeight() {
        return skuWeight;
    }

    public void setSkuWeight(double skuWeight) {
        this.skuWeight = skuWeight;
    }

    public String getFormatCode() {
        return formatCode;
    }

    public void setFormatCode(String formatCode) {
        this.formatCode = formatCode;
    }
}
