package com.jdkukarf.view;

import java.util.List;

public interface IDevelopmentSerialView extends IBaseNetView{
    void requestFocus();

    String getGoods();

    void addAdapterData(String queryOwnerSkuDetails);

    void playErrorSoundPool();

    List<Object> getAdapterData();

    void setLocation(String locCode);

    void setViewEnabled(boolean b);

    String getGrounding();

    void cleanData();

    String getOwnerCode();
}
