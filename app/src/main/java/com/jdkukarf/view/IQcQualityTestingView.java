package com.jdkukarf.view;

import com.jdkukarf.model.entity.GetQcQualityControlTreeParentIdEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.QcScanSerialNumberEntity;
import com.jdkukarf.model.entity.RfQcInspectionConfirmRequestEntity;

import java.util.List;

public interface IQcQualityTestingView extends IBaseNetView {
    String getWareHouse();                  //获取发生仓库

    String getSerialNumber();               //获取序列号的值

    void addSerialNumber(QcScanSerialNumberEntity qcScanSerialNumberEntity); //添加序列号

    void requestFocus();

    List<QcScanSerialNumberEntity> getSerialList();

    void cleanSerialInput();

    void showListSelectDialog(final List<ItemEntity> itemEntityList, String typeName);

    void gotoSelectWrongCode();

    String getQualityControlTreeId();

    String getQualityControlTreeParentId();

    void setWrongCodeEnable(boolean enable, GetQcQualityControlTreeParentIdEntity getQcQualityControlTreeParentIdEntity);

    RfQcInspectionConfirmRequestEntity getRequest();

    void cleanDatas();
}
