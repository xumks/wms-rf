package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;

public interface IAGVInterfaceView extends IBaseNetView {

    String getSerialNo();

    String getPalletCode();

    String getInterCode();

    String getCurrentFloor();

    String getTargetLocation();

    public void setAreaCode(String areaCode) ;


    public String getAreaCode() ;

    public void setLocCode(String locCode) ;

    public String getLocCode() ;

    public void setReturnCode(int returnCode) ;

    public int getReturnCode() ;

    public void setReturnMessage(String returnMessage) ;

    public String getReturnMessage() ;

    public void setTaskLoadSequence(int taskLoadSequence) ;

    public int getTaskLoadSequence() ;

    public void setToLocCode(String toLocCode) ;

    public String getToLocCode() ;

    public void setToZoneCode(String toZoneCode) ;

    public String getToZoneCode() ;

    public void setToZoneFloor(String toZoneFloor) ;

    public String getToZoneFloor() ;

    public void setZoneCode(String zoneCode) ;

    public String getZoneCode() ;

    public void setZoneFloor(String zoneFloor) ;

    public String getZoneFloor() ;

    public String getLogisticNo() ;

    public void setLogisticNo(String logisticNo) ;

    void setSerialNo(String serialNo);

    void setPalletCode(String palletCode);

    void setCurrnetFoor(String currnetFoor);

    void setRecommendLocation(String recommendLocation);

    void cleanData();

    void requestFocus();

    void showList(QueryTrayingResponseEntity queryTrayingResponseEntity);

    void goToDetailPallet(JSONObject jsonObject);
}
