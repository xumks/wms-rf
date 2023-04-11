package com.jdkukarf.view;

import java.util.List;

public interface IShelvesBySerialNoView extends IBaseNetView {

    String getSerialNo();

//    String getTraceId();

    String getLocCode();

    String getPaLoc();

//    void setTraceId(String traceId);

    void setLocCode(String locCode);

    void cleanDate();

    void requestFocus();

    void showAddConfirmDialog();

    void addAdapterData(String data);

    List<Object> getAdapterData();

    void playErrorSoundPool();
}
