package com.jdkukarf.model.entity;

public class GetLocBySaleOrderEntity {
    private String piNo;
    private String locCode;
    private String num;

    public void setPiNo(String piNo) {
        this.piNo = piNo;
    }

    public String getPiNo() {
        return piNo;
    }

    public void setLocCode(String locCode) {
        this.locCode = locCode;
    }

    public String getLocCode() {
        return locCode;
    }

    public String getNum() {
        return num;
    }

    public void setNum(String num) {
        this.num = num;
    }
}
