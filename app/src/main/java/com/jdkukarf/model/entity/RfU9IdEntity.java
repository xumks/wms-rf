package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/4/2.
 */

public class RfU9IdEntity extends BaseEntity {

    private String code; //调入货主编码
    private String name;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
