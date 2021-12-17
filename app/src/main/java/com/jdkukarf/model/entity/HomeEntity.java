package com.jdkukarf.model.entity;

/**
 * Created by sinoservices on 2018-11-13.
 */

public class HomeEntity extends BaseEntity {

    private String title;
    private int img;
    private String status;
    private Class startClass;

    public HomeEntity(String title, int img, Class startClass) {
        this.title = title;
        this.img = img;
        this.startClass = startClass;
    }

    public HomeEntity(String title, int img, String status) {
        this.title = title;
        this.img = img;
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getImg() {
        return img;
    }

    public void setImg(int img) {
        this.img = img;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Class getStartClass() {
        return startClass;
    }

    public void setStartClass(Class startClass) {
        this.startClass = startClass;
    }
}
