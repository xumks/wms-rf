package com.jdkukarf.view;

import java.util.List;

public interface ISerialSapBlindReceiptDetailView extends IBaseNetView {

    String getFloor();

    String getSerialNumber();               //获取序列号控件的值

    String getGrounding();                  //获取上架库位控件的值

    List<Object> getAdapterData();

    void setLocation(String locCode);

    void playErrorSoundPool();

    void cleanData();

    void setViewEnabled(boolean b);

    void addAdapterData(String ownerCode, String ownerName, String serialNum);

    String getOrderType();
}
