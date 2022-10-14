package com.jdkukarf.view.interfaces;

import com.jdkukarf.view.IBaseNetView;

public interface IExceptionTaskCancelView extends IBaseNetView {
    String getSerialNo();

    String getPalletCode();

    String getPrepareGoodsLocation();

    void setPalletCode(String palletCode);

    void goToDetail();
}
