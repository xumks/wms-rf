package com.jdkukarf.view;

public interface IExceptionTaskCancelView extends IBaseNetView {
    String getSerialNo();

    String getPalletCode();

    String getPrepareGoodsLocation();

    void setPalletCode(String palletCode);

    void goToDetail();
}
