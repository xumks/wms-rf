package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/1/17.
 */

public class RfSeleteDetailEntity extends BaseEntity{

    public String code;//编码
    public String name;//名称
    //O代表非必填，R代表必填，F代表隐藏
    public int isNeed;//项目是否必填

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

    public int getIsNeed() {
        return isNeed;
    }

    public void setIsNeed(int isNeed) {
        this.isNeed = isNeed;
    }
}
