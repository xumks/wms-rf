package com.jdkukarf.model.entity;

public class CompleteLoadingEntity extends BaseEntity{
    private String carNo;
    private String moveInWhCode;
    private String loadNo;

    public String getCarNo() {
        return carNo;
    }

    public void setCarNo(String carNo) {
        this.carNo = carNo;
    }

    public String getMoveInWhCode() {
        return moveInWhCode;
    }

    public void setMoveInWhCode(String moveInWhCode) {
        this.moveInWhCode = moveInWhCode;
    }

    public String getLoadNo() {
        return loadNo;
    }

    public void setLoadNo(String loadNo) {
        this.loadNo = loadNo;
    }
}
