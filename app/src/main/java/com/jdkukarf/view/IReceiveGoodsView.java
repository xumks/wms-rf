package com.jdkukarf.view;

public interface IReceiveGoodsView extends IBaseNetView {

    String getReceiveBill();         //获取送货单号控件的值

    String getWarehouseBill();       //获取入库单号控件的值

    void setWarehouseBill(String s);

    void startActivity(int code);

    void setGetReceiveBill(boolean isEnable);//设置获取按钮是否可以点击

    void requestFocus();
}
