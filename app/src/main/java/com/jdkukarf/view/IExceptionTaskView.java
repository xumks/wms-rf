package com.jdkukarf.view;

public interface IExceptionTaskView extends IBaseNetView {

    String getPalletCode();

    String getTrayCode();

    void setPalletCode(String palletCode);

    void setTrayCode(String trayCode);

    void cleanData();

    void requestFocus();

}
