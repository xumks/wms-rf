package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/1/18.
 */

public class SkuCodeEntity extends BaseEntity {

    public String traceId;  //跟踪号
    public String isSerial;  //是否序列号，Y跳到序列号收货页面，否跳到商品收货页面

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getIsSerial() {
        return isSerial;
    }

    public void setIsSerial(String isSerial) {
        this.isSerial = isSerial;
    }
}
