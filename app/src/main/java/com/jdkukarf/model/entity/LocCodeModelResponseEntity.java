package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/1/15.
 */

public class LocCodeModelResponseEntity extends BaseEntity {

    public String locType ; //库位类型
    public String locCode ; //库位编码
    public String zoneCode ; //库区

    public String getLocType() {
        return locType;
    }

    public void setLocType(String locType) {
        this.locType = locType;
    }

    public String getLocCode() {
        return locCode;
    }

    public void setLocCode(String locCode) {
        this.locCode = locCode;
    }

    public String getZoneCode() {
        return zoneCode;
    }

    public void setZoneCode(String zoneCode) {
        this.zoneCode = zoneCode;
    }
}
