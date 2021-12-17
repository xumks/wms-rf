package com.jdkukarf.view;

import com.jdkukarf.model.entity.AsnResponseEntity;

public interface IScanGoodsView extends IBaseNetView {

    String getDeliveryNo();

    String getReceiptNo();

    String getSkuCode();

    void setReceiptNo(String asnNo);

    void startNext();

    void startDetail(AsnResponseEntity asnResponse);

    void setGetDeliveryNote(boolean isEnable);//设置获取按钮是否可以点击

    void requestFocus();
}
