package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/1/15.
 */

public class OwnerDetailResponseEntity extends BaseEntity {

    public String pmCode ;   //货主编码
    public String ebcuNameCn ;  //货主名称
    public String ebcuNameEn ;  //u9id
    public String costCenterCode ;  //成本中心编码
    public String costCenterName ;  //成本中心名称

    public String getPmCode() {
        return pmCode;
    }

    public void setPmCode(String pmCode) {
        this.pmCode = pmCode;
    }

    public String getEbcuNameCn() {
        return ebcuNameCn;
    }

    public void setEbcuNameCn(String ebcuNameCn) {
        this.ebcuNameCn = ebcuNameCn;
    }

    public String getEbcuNameEn() {
        return ebcuNameEn;
    }

    public void setEbcuNameEn(String ebcuNameEn) {
        this.ebcuNameEn = ebcuNameEn;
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
