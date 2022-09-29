package com.jdkukarf.model.entity;

import java.io.Serializable;

/**
 * Created by 89005386 on 2019/1/9.
 */

public class ReceiveGoodEntity implements Serializable {
    private String traceId;     //跟踪号
    private String asnNo;       //入库单号
    private String receiptNo;       //送货单号
    private String ownerCode;   //货主编号
    private String isScanPallet;   //是否扫描托盘码

    public String getIsScanPallet() {
        return isScanPallet;
    }

    public void setIsScanPallet(String isScanPallet) {
        this.isScanPallet = isScanPallet;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getAsnNo() {
        return asnNo;
    }

    public void setAsnNo(String asnNo) {
        this.asnNo = asnNo;
    }


    public String getReceiptNo() {
        return receiptNo;
    }

    public void setReceiptNo(String receiptNo) {
        this.receiptNo = receiptNo;
    }

    public String getOwnerCode() {
        return ownerCode;
    }

    public void setOwnerCode(String ownerCode) {
        this.ownerCode = ownerCode;
    }

    @Override
    public String toString() {
        return "ReceiveGoodEntity{" +
                "traceId='" + traceId + '\'' +
                ", asnNo='" + asnNo + '\'' +
                ", receiptNo='" + receiptNo + '\'' +
                ", ownerCode='" + ownerCode + '\'' +
                '}';
    }
}
