package com.jdkukarf.view;

import com.jdkukarf.model.entity.ItemEntity;

import java.util.List;

public interface INumberPickingView extends IBaseNetView {

    String getOutBill();            //获取入库单号输入框的值

    String getLogisticNo();

    String getLoadPort();

    String getWaveNo();

    void selectAll();

    void setBody(String body);

    void setItemData(List<ItemEntity> itemEntity);

    void setBtnNextEnable(boolean b);

    void setBtnConfirmEnable(boolean b);

}
