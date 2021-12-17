package com.jdkukarf.model.entity;


/**
 * Created by Jimmy on 2019-01-09.
 */


public class ProductionPackageConfigEntity extends BaseEntity {

    private String packageCode;//包装代码
    private String packageName;//包装名称
    private int containerValue;//包装对应数量

    public String getPackageCode() {
        return packageCode;
    }

    public void setPackageCode(String packageCode) {
        this.packageCode = packageCode;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public int getContainerValue() {
        return containerValue;
    }

    public void setContainerValue(int containerValue) {
        this.containerValue = containerValue;
    }
}
