package com.jdkukarf.model.entity;

public class GetQcQualityControlTreeParentIdEntity extends BaseEntity {

    /**
     * coding : 1
     * qualityControlTreeId : 23
     * qualityControlTreeName : 装车
     * qualityControlTreeParentId : 1
     */

    private String coding;
    private int qualityControlTreeId;
    private String qualityControlTreeName;
    private int qualityControlTreeParentId;

    public String getCoding() {
        return coding;
    }

    public void setCoding(String coding) {
        this.coding = coding;
    }

    public int getQualityControlTreeId() {
        return qualityControlTreeId;
    }

    public void setQualityControlTreeId(int qualityControlTreeId) {
        this.qualityControlTreeId = qualityControlTreeId;
    }

    public String getQualityControlTreeName() {
        return qualityControlTreeName;
    }

    public void setQualityControlTreeName(String qualityControlTreeName) {
        this.qualityControlTreeName = qualityControlTreeName;
    }

    public int getQualityControlTreeParentId() {
        return qualityControlTreeParentId;
    }

    public void setQualityControlTreeParentId(int qualityControlTreeParentId) {
        this.qualityControlTreeParentId = qualityControlTreeParentId;
    }
}
