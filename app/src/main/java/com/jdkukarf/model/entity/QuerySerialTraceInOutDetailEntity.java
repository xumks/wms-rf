package com.jdkukarf.model.entity;

import java.io.Serializable;

public class QuerySerialTraceInOutDetailEntity implements Serializable {

    private String orderNo; //单号
    private String operator1;  //类型in为采集人，out为拣货
    private String operatTime1;  //时间
    private String operator2;  //类型in为上架人，out为发货
    private String operatTime2;  //时间
    private String customer; //供应商
    private String type; //类型（in，out）

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getOperator1() {
        return operator1;
    }

    public void setOperator1(String operator1) {
        this.operator1 = operator1;
    }

    public String getOperatTime1() {
        return operatTime1;
    }

    public void setOperatTime1(String operatTime1) {
        this.operatTime1 = operatTime1;
    }

    public String getOperator2() {
        return operator2;
    }

    public void setOperator2(String operator2) {
        this.operator2 = operator2;
    }

    public String getOperatTime2() {
        return operatTime2;
    }

    public void setOperatTime2(String operatTime2) {
        this.operatTime2 = operatTime2;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
