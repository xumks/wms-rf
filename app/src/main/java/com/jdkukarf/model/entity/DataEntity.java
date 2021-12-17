package com.jdkukarf.model.entity;

import java.util.List;

public class DataEntity extends BaseEntity {
    private int exeFlag;//0为用户名密码错误，1为登陆成功
    private String userCode;//用户编号
    private String userName;//用户名称
    private String message;//操作提示信息
    private String defaultWareHouseCode;//默认仓库编码
    private String defaultWareHouseName;//默认仓库名称
    private String defaultWareHouseId;//默认仓库id
    private String defaultAreaCode;//默认区域编码
    private String defaultAreaName;//默认区域名称
    private MenuRootEntity rootMenu;//功能菜单目录
    private String systemConfigs;//RF配置
    private List<UserWareHousesEntity> userWareHouses;//用户配置的仓库，当exeFlag返回值为0，该返回值为null，当返回值为1，返回该用户配置的仓库数组
    private List<String> replaceSku;

    public int getExeFlag() {
        return exeFlag;
    }

    public void setExeFlag(int exeFlag) {
        this.exeFlag = exeFlag;
    }

    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDefaultWareHouseCode() {
        return defaultWareHouseCode;
    }

    public void setDefaultWareHouseCode(String defaultWareHouseCode) {
        this.defaultWareHouseCode = defaultWareHouseCode;
    }

    public String getDefaultWareHouseName() {
        return defaultWareHouseName;
    }

    public void setDefaultWareHouseName(String defaultWareHouseName) {
        this.defaultWareHouseName = defaultWareHouseName;
    }

    public String getDefaultWareHouseId() {
        return defaultWareHouseId;
    }

    public void setDefaultWareHouseId(String defaultWareHouseId) {
        this.defaultWareHouseId = defaultWareHouseId;
    }

    public String getDefaultAreaCode() {
        return defaultAreaCode;
    }

    public void setDefaultAreaCode(String defaultAreaCode) {
        this.defaultAreaCode = defaultAreaCode;
    }

    public String getDefaultAreaName() {
        return defaultAreaName;
    }

    public void setDefaultAreaName(String defaultAreaName) {
        this.defaultAreaName = defaultAreaName;
    }

    public MenuRootEntity getRootMenu() {
        return rootMenu;
    }

    public void setRootMenu(MenuRootEntity rootMenu) {
        this.rootMenu = rootMenu;
    }

    public String getSystemConfigs() {
        return systemConfigs;
    }

    public void setSystemConfigs(String systemConfigs) {
        this.systemConfigs = systemConfigs;
    }

    public List<UserWareHousesEntity> getUserWareHouses() {
        return userWareHouses;
    }

    public void setUserWareHouses(List<UserWareHousesEntity> userWareHouses) {
        this.userWareHouses = userWareHouses;
    }

    public List<String> getReplaceSku() {
        return replaceSku;
    }

    public void setReplaceSku(List<String> replaceSku) {
        this.replaceSku = replaceSku;
    }
}
