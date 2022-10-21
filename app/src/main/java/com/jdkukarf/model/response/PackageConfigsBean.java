package com.jdkukarf.model.response;

import java.io.Serializable;

/**
 * Created by jonny on 2022-09-20
 * 单位实体类
 */
public class PackageConfigsBean implements Serializable {
    /**
     * packageCode : EA
     * containerValue : 1
     * packageName : 件
     */

    private String packageCode;
    private int containerValue;
    private String packageName;

    public String getPackageCode() {
        return packageCode;
    }

    public void setPackageCode(String packageCode) {
        this.packageCode = packageCode;
    }

    public int getContainerValue() {
        return containerValue;
    }

    public void setContainerValue(int containerValue) {
        this.containerValue = containerValue;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }
}
