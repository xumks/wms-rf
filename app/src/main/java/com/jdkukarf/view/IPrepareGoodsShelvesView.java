package com.jdkukarf.view;

import com.jdkukarf.model.entity.QueryTrayingResponseEntity;

public interface IPrepareGoodsShelvesView extends IBaseNetView {

    String getSerialNo();

    String getPalletCode();

    String getPrepareGoodsLocation();

    void setSerialNo(String serialNo);

    void setPalletCode(String palletCode);

    void cleanData();

    void requestFocus();

    void showList(QueryTrayingResponseEntity queryTrayingResponseEntity);
}
