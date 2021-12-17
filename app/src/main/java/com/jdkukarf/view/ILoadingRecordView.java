package com.jdkukarf.view;

public interface ILoadingRecordView extends IBaseNetView{
    String getAppointNo();

    String getFlag();

    String getFmLdTime();

    String getToLdTime();

    void setViewData(String body);

    void cleanView();
}
