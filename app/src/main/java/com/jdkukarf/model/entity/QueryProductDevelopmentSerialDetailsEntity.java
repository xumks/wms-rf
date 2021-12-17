package com.jdkukarf.model.entity;

/**
 * Created by Lillian on 2020/11/19.
 */

public class QueryProductDevelopmentSerialDetailsEntity extends BaseEntity {
    private int jobId ;//主键
    private String lotNum; //批次
    private String modelNo;//番号
    private String ownerCode;//货主编码
    private String ownerName;//货主名称
    private Double qty;//数量
    private String rcvLineNo ;  //收货行号
    private String serialNo ; //序列号
    private String workNo; //工单号
    private String skuCode;//商品编码
    private String reserveCode;//上架库位指定规则
    private String costCenterCode;
    
    private String paRule;//上架规则
    private String packCode;//包装编码
    private String lotAtt05; //番号
    private String lotAtt06 ;//批号
    private String transitionNum;//(05)流水号，仅用于前端校验


    private String costCenterName;

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public String getLotNum() {
        return lotNum;
    }

    public void setLotNum(String lotNum) {
        this.lotNum = lotNum;
    }

    public String getModelNo() {
        return modelNo;
    }

    public void setModelNo(String modelNo) {
        this.modelNo = modelNo;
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

    public Double getQty() {
        return qty;
    }

    public void setQty(Double qty) {
        this.qty = qty;
    }

    public String getRcvLineNo() {
        return rcvLineNo;
    }

    public void setRcvLineNo(String rcvLineNo) {
        this.rcvLineNo = rcvLineNo;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getWorkNo() {
        return workNo;
    }

    public void setWorkNo(String workNo) {
        this.workNo = workNo;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getReserveCode() {
        return reserveCode;
    }

    public void setReserveCode(String reserveCode) {
        this.reserveCode = reserveCode;
    }

    public String getCostCenterCode() {
        return costCenterCode;
    }

    public void setCostCenterCode(String costCenterCode) {
        this.costCenterCode = costCenterCode;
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

    public String getTransitionNum() {
        return transitionNum;
    }

    public void setTransitionNum(String transitionNum) {
        this.transitionNum = transitionNum;
    }

    public String getCostCenterName() {
        return costCenterName;
    }

    public void setCostCenterName(String costCenterName) {
        this.costCenterName = costCenterName;
    }
}
