package com.jdkukarf.view;

public interface IExceptionTaskView extends IBaseNetView {

    String getPalletCode();

    void setPalletCode(String palletCode);

    void setAreaCode(String areaCode) ;
    String getAreaCode() ;

    void setLocCode(String locCode) ;
    String getLocCode() ;

    void setLogisticNo(String logisticNo) ;
    String getLogisticNo() ;

    void setReturnCode(int returnCode) ;
    int getReturnCode() ;

    void setReturnMessage(String returnMessage) ;
    String getReturnMessage() ;

    void setTaskLoadSequence(int taskLoadSequence) ;
    int getTaskLoadSequence() ;

    void setTaskType(String taskType) ;
    String getTaskType() ;

    void setToLocCode(String toLocCode) ;
    String getToLocCode() ;

    void setToZoneCode(String toZoneCode) ;
    String getToZoneCode() ;

    void setToZoneFloor(String toZoneFloor) ;
    String getToZoneFloor() ;

    void setTrayCode(String trayCode) ;
    String getTrayCode() ;

    void setZoneCode(String zoneCode) ;
    String getZoneCode() ;

    void setZoneFloor(String zoneFloor) ;
    String getZoneFloor() ;

    void cleanData();

    void requestFocus();

}
