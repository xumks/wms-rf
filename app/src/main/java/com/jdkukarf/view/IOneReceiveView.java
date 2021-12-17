package com.jdkukarf.view;

import java.util.List;

/**
 * Created by Jimmy on 2019/7/26.
 */

public interface IOneReceiveView extends IBaseNetView {

    void playErrorSoundPool();

    void requestFocus();

    String getSerialNumber();

    String getToLoc();

    String getAsnNo();

    String getOwnerCode();

    List<Object> getAdapterData();

    void setLocCode(String locCode);

    void cleanView();
}
