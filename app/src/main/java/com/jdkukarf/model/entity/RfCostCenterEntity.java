package com.jdkukarf.model.entity;

public class RfCostCenterEntity extends BaseEntity {

    public RfCostCenterEntity(){

    }

    public RfCostCenterEntity(String costCenterCode, String costCenterName) {
        this.costCenterCode = costCenterCode;
        this.costCenterName = costCenterName;
    }

    private String costCenterCode;

    private String costCenterName;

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
