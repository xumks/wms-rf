package com.jdkukarf.view;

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
}
