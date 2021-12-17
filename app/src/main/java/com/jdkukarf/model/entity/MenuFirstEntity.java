package com.jdkukarf.model.entity;

import com.jdkukarf.R;

import java.util.List;

/**
 * Created by Jimmy on 2019/6/5.
 */

public class MenuFirstEntity extends BaseEntity {

    private int isFolder;
    private List<MenuSecondEntity> subMenus;
    private String menuCode;
    private String menuName;
    private int seq;
    private String url;
    private String title;
    private int img = R.mipmap.home_order;
    private String status;
    private boolean isVisible = false;

    public int getIsFolder() {
        return isFolder;
    }

    public void setIsFolder(int isFolder) {
        this.isFolder = isFolder;
    }

    public List<MenuSecondEntity> getSubMenus() {
        return subMenus;
    }

    public void setSubMenus(List<MenuSecondEntity> subMenus) {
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

    public boolean isVisible() {
        return isVisible;
    }

    public void setVisible(boolean visible) {
        isVisible = visible;
    }
}
