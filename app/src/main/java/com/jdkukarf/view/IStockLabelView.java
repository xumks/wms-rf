package com.jdkukarf.view;

public interface IStockLabelView extends IBaseNetView {
    String getSerialNo();

    String getPalletCode();

    void setSerialNo(String serialNo);

    void setPalletCode(String palletCode);

    void goToDetail();
}
