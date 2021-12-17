package com.jdkukarf.view;

public interface IPalletChangeView extends IBaseNetView {

    String getSerialNo();         //获取识别托盘控件的值

    String getPalletCode();       //获取托盘码控件的值

    void setSerialNo(String serialNo);

    void setPalletCode(String s);

    void startActivity(int code);

    void setButtons(boolean isEnable);//设置获取按钮是否可以点击

    void requestFocus(boolean isSerialNo);
}
