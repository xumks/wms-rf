package com.jdkukarf.model.entity;

/**
 * Created by Lillian on 2020/11/19.
 */

public class QueryProductDevelopmentSkuDetailsEntity extends BaseEntity {

    public String skuCode;//商品编码
    public String ownerCode;//货主编码
    public String reserveCode;//上架库位指定规则
    public String paRule;//上架规则
    public String packCode;//包装编码
    public String lotAtt05; //番号
    public String lotAtt06 ;//批号
    public String workNo; //工单号
    public Double qty;//数量

    public String transitionNum;//(05)流水号，仅用于前端校验


    private String costCenterCode;

    private String costCenterName;

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getOwnerCode() {
        return ownerCode;
    }

    public void setOwnerCode(String ownerCode) {
        this.ownerCode = ownerCode;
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

    public String getPackCode() {
        return packCode;
    }

    public void setPackCode(String packCode) {
        this.packCode = packCode;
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

    public String getWorkNo() {
        return workNo;
    }

    public void setWorkNo(String workNo) {
        this.workNo = workNo;
    }

    public Double getQty() {
        return qty;
    }

    public void setQty(Double qty) {
        this.qty = qty;
    }

    public String getTransitionNum() {
        return transitionNum;
    }

    public void setTransitionNum(String transitionNum) {
        this.transitionNum = transitionNum;
    }

    public String getCostCenterCode() {
        return costCenterCode;
    }

    public void setCostCenterCode(String costCenterCode) {
        this.costCenterCode = costCenterCode;
    }

    public String getCostCenterName() {
        return costCenterName;
    }

    public void setCostCenterName(String costCenterName) {
        this.costCenterName = costCenterName;
    }
}
