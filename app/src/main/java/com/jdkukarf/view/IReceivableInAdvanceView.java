package com.jdkukarf.view;

/**
 * Created by Jimmy on 2019/7/25.
 */

public interface IReceivableInAdvanceView extends IBaseNetView {

    String getDeliveryNo();

    String getReceiptNo();

    void setBody(String body);

    void setAsnNo(String asnNo);

    void startCaseJoin(String body);

    void startOneReceive(String body);

    void setGetReceiveBill(boolean isEnable);

    void requestFocus();
}
