package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/4/19.
 */

public class AsnDetailsEntity extends BaseEntity{

    public String asnNo; //入库单号
    public String def4; //货号
    public double qty; //需要扫描数量

    public String getAsnNo() {
        return asnNo;
    }

    public void setAsnNo(String asnNo) {
        this.asnNo = asnNo;
    }

    public String getDef4() {
        return def4;
    }

    public void setDef4(String def4) {
        this.def4 = def4;
    }

    public double getQty() {
        return qty;
    }

    public void setQty(double qty) {
        this.qty = qty;
    }
}
