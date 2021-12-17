package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/5/23.
 */

public class SkuDetailsEntity extends BaseEntity {

    private String code;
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
