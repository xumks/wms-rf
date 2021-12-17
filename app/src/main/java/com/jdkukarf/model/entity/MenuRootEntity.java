package com.jdkukarf.model.entity;

import java.util.List;

/**
 * Created by Jimmy on 2019/6/5.
 */

public class MenuRootEntity extends BaseEntity {

    private int isFolder;
    private List<MenuFirstEntity> subMenus;
    private String menuCode;
    private String menuName;
    private int seq;
    private String url;

    public int getIsFolder() {
        return isFolder;
    }

    public void setIsFolder(int isFolder) {
        this.isFolder = isFolder;
    }

    public List<MenuFirstEntity> getSubMenus() {
        return subMenus;
    }

    public void setSubMenus(List<MenuFirstEntity> subMenus) {
        this.subMenus = subMenus;
    }

    public String getMenuCode() {
        return menuCode;
    }

    public void setMenuCode(String menuCode) {
        this.menuCode = menuCode;
    }

    public String getMenuName() {
        return menuName;
    }

    public void setMenuName(String menuName) {
        this.menuName = menuName;
    }

    public int getSeq() {
        return seq;
    }

    public void setSeq(int seq) {
        this.seq = seq;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
