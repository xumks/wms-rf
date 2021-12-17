package com.jdkukarf.model.entity;

public class LoadingRecordEntity extends BaseEntity {

    public String flag;//标识：1  开始装车 ,2 装车中 ,3 装车完成
    public String vehicleNo;//车牌号
    public String fmLdTime;//装车开始时间
    public String toLdTime;//装车完成时间

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public String getVehicleNo() {
        return vehicleNo;
    }

    public void setVehicleNo(String vehicleNo) {
        this.vehicleNo = vehicleNo;
    }

    public String getFmLdTime() {
        return fmLdTime;
    }

    public void setFmLdTime(String fmLdTime) {
        this.fmLdTime = fmLdTime;
    }

    public String getToLdTime() {
        return toLdTime;
    }

    public void setToLdTime(String toLdTime) {
        this.toLdTime = toLdTime;
    }
}
