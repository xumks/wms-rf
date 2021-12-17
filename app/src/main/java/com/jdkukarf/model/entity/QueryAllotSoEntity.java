package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/1/18.
 */

public class QueryAllotSoEntity extends BaseEntity {

    public String toOwnerCode;//调入货主
    public String u9TowhCode;//调出货主
    public String u9WhCode;//调出存储地址

    public String getToOwnerCode() {
        return toOwnerCode;
    }

    public void setToOwnerCode(String toOwnerCode) {
        this.toOwnerCode = toOwnerCode;
    }

    public String getU9TowhCode() {
        return u9TowhCode;
    }

    public void setU9TowhCode(String u9TowhCode) {
        this.u9TowhCode = u9TowhCode;
    }

    public String getU9WhCode() {
        return u9WhCode;
    }

    public void setU9WhCode(String u9WhCode) {
        this.u9WhCode = u9WhCode;
    }
}
