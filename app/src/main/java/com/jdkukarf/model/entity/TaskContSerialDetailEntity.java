package com.jdkukarf.model.entity;

public class TaskContSerialDetailEntity extends BaseEntity {

    public String taskCountSerialId ;//盘点任务序列ID
    public String skuCode ;//商品编码
    public String serialNo ;//序列号
    public String def4 ; //货号
    public String countResult ; //前端缓存用作记录盘点状态盘点结果(字段COUNT_RESULT)：//MATCH 匹配//PROFIT 盘盈//LOSS 盘亏//LOCERROR 库位有误
    public String locCode ;//库位
    public String ownerCode ;//货主编码
    public String lotNum ;//批次号
    public String traceId ;//跟踪号

    public String getTaskCountSerialId() {
        return taskCountSerialId;
    }

    public void setTaskCountSerialId(String taskCountSerialId) {
        this.taskCountSerialId = taskCountSerialId;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getDef4() {
        return def4;
    }

    public void setDef4(String def4) {
        this.def4 = def4;
    }

    public String getCountResult() {
        return countResult;
    }

    public void setCountResult(String countResult) {
        this.countResult = countResult;
    }

    public String getLocCode() {
        return locCode;
    }

    public void setLocCode(String locCode) {
        this.locCode = locCode;
    }

    public String getOwnerCode() {
        return ownerCode;
    }

    public void setOwnerCode(String ownerCode) {
        this.ownerCode = ownerCode;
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
}
