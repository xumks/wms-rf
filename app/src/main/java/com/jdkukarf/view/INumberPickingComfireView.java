package com.jdkukarf.view;

import com.jdkukarf.model.entity.SerialDetailRequest;

public interface INumberPickingComfireView extends IBaseNetView {

    void initView();

    String getSerialNumber();         //得到序列号输入框的值

    String getPickingNumber();       //得到提货号输入框的值

    String getSoNo();

    String getLogisticNo();

    String getWaveNo();

    SerialDetailRequest getSerialDetail();

    void setViewData(SerialDetailRequest item);

    void setCounts(SerialDetailRequest item);

    void setPallets(String pallets);

    void scanSerialDetail(String skuCode);

    void scanSerialDetailAll(String body);

    void numberPickingSuccessfully();

    void playErrorSoundPool();

    long getTime();

    void setTime(long time);

    String getTrayCode();

    void requestFocus();

    void print(String printTemplate);

    void printNotSerial(String body);

    void setPrintData(String body);

    void printZZMB();
}
