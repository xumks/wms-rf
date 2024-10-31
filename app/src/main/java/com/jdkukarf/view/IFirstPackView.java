package com.jdkukarf.view;

/**
 * Created by Jimmy on 2019/7/26.
 */

public interface IFirstPackView extends IBaseNetView {

    String getLogisticNo();

    String getTvLoadingPort(); //获取装车口

    String getBody();

    void setEditTextEnable(boolean b);

    void setButtomEnable(boolean b);

    void setBody(String body);

    void startPackaging(String traceId);
}
