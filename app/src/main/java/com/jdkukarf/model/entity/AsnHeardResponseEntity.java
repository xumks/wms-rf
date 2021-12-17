package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/1/15.
 */

public class AsnHeardResponseEntity extends BaseEntity {

    private String asnNo;//入库单号
    private String ownerCode;//货主编码

    public String getAsnNo() {
        return asnNo;
    }

    public void setAsnNo(String asnNo) {
        this.asnNo = asnNo;
    }

    public String getOwnerCode() {
        return ownerCode;
    }

    public void setOwnerCode(String ownerCode) {
        this.ownerCode = ownerCode;
    }
}
