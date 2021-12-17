package com.jdkukarf.model.entity;

import java.util.List;

public class RfQcInspectionConfirmRequestEntity {

    /**
     * cargoLoadingDoor :
     * defectCode :
     * defectDetail :
     * happenWarehouse :
     * inspectionResults :
     * inspectionType :
     * riskOwner :
     * serials : [{"itemNo":"","number":"","productionFactory":"","skuCode":"","specifications":"","subSerialNo":""}]
     */

    private String cargoLoadingDoor;//装车口
    private String defectCode;//缺陷代码
    private String defectDetail;//质检细则
    private String happenWarehouse;//发生仓库
    private String inspectionResults;//质检结果
    private String inspectionType;//质检类型
    private String riskOwner;//不良责任人
    private List<QcScanSerialNumberEntity> serials;//序列号

    public String getCargoLoadingDoor() {
        return cargoLoadingDoor;
    }

    public void setCargoLoadingDoor(String cargoLoadingDoor) {
        this.cargoLoadingDoor = cargoLoadingDoor;
    }

    public String getDefectCode() {
        return defectCode;
    }

    public void setDefectCode(String defectCode) {
        this.defectCode = defectCode;
    }

    public String getDefectDetail() {
        return defectDetail;
    }

    public void setDefectDetail(String defectDetail) {
        this.defectDetail = defectDetail;
    }

    public String getHappenWarehouse() {
        return happenWarehouse;
    }

    public void setHappenWarehouse(String happenWarehouse) {
        this.happenWarehouse = happenWarehouse;
    }

    public String getInspectionResults() {
        return inspectionResults;
    }

    public void setInspectionResults(String inspectionResults) {
        this.inspectionResults = inspectionResults;
    }

    public String getInspectionType() {
        return inspectionType;
    }

    public void setInspectionType(String inspectionType) {
        this.inspectionType = inspectionType;
    }

    public String getRiskOwner() {
        return riskOwner;
    }

    public void setRiskOwner(String riskOwner) {
        this.riskOwner = riskOwner;
    }

    public List<QcScanSerialNumberEntity> getSerials() {
        return serials;
    }

    public void setSerials(List<QcScanSerialNumberEntity> serials) {
        this.serials = serials;
    }
}
