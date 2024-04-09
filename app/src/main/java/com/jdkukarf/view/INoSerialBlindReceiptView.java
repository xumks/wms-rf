package com.jdkukarf.view;

import java.util.List;

public interface INoSerialBlindReceiptView extends IBaseNetView {

    String getSerialNumber();

    String getGrounding();

    List<Object> getAdapterData();

    void addAdapterData(String queryOwnerSkuDetails);

    void setLocation(String locCode);

    void playErrorSoundPool();

    void cleanData();

    void setViewEnabled(boolean b);

    void requestFocus();

    void resetQtyMap();

    void checkReceiveQtyAndAddAdapterData(String checkReceiveQtyParameter);
}
