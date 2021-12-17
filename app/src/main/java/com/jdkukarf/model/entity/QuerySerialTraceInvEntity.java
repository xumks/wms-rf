package com.jdkukarf.model.entity;

import java.io.Serializable;

public class QuerySerialTraceInvEntity implements Serializable {

    private String type;//操作类型
    private String orderNo; //订单号
    private String time;//操作时间

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
