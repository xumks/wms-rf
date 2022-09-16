package com.jdkukarf.model.entity;

import java.util.List;

/**
 * Created by Jimmy on 2019/8/13.
 */

public class ItemPutGoodsGoEntity extends BaseEntity {

    private int adjustOrder;
    private int iSel=0;
    private String appointNo;
    private String cdcmType;
    private String ebcdNameCn;
    private String traceId;
    private String loadPort;
    private String logisticNo;

    public void setAdjustOrder(int adjustOrder) {
        this.adjustOrder = adjustOrder;
    }

    public int getAdjustOrder() {
        return adjustOrder;
    }

    public void setAppointNo(String appointNo) {
        this.appointNo = appointNo;
    }

    public String getAppointNo() {
        return appointNo;
    }

    public void setCdcmType(String cdcmType) {
        this.cdcmType = cdcmType;
    }

    public String getCdcmType() {
        return cdcmType;
    }

    public void setEbcdNameCn(String ebcdNameCn) {
        this.ebcdNameCn = ebcdNameCn;
    }

    public String getEbcdNameCn() {
        return ebcdNameCn;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setLoadPort(String loadPort) {
        this.loadPort = loadPort;
    }

    public String getLoadPort() {
        return loadPort;
    }

    public void setLogisticNo(String logisticNo) {
        this.logisticNo = logisticNo;
    }

    public String getLogisticNo() {
        return logisticNo;
    }

    public int getiSel() {
        return iSel;
    }

    public void setiSel(int iSel) {
        this.iSel = iSel;
    }
}

