package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;

import java.util.List;

public interface IPrintLocView extends IBaseNetView {

    String getSerialNumber();               //获取序列号控件的值

    List<Object> getAdapterData();

    void playErrorSoundPool();

    void cleanData();

    void setViewEnabled(boolean b);

    void addAdapterData(JSONObject resultJsonObject);

    void print(JSONObject resultJsonObject);
}
