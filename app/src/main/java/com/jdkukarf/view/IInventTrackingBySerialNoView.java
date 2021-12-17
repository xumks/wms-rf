package com.jdkukarf.view;

public interface IInventTrackingBySerialNoView extends IBaseNetView {

    String getSerialNo();

    String getModelNo();//番号

    void setQueryStatus(boolean status); //判断查询结果是否可用

    void cleanDate();

    void goToTrackingList(String body);

    void setViewData(String body);
}
