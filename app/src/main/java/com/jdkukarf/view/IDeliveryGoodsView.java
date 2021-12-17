package com.jdkukarf.view;

public interface IDeliveryGoodsView extends IBaseNetView {

    String getSoNo();

    void setQueryStatus(boolean status);

    void setOwnerName(String ownerName);

    void setShipmentAmount(String shipmentAmount);

    void cleanDate(boolean isAll);
}
