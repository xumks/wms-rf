package com.jdkukarf.view;

import com.jdkukarf.model.entity.AsnResponseEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;

import java.util.List;

public interface IScanGoodsDetailView extends IBaseNetView {

    AsnResponseEntity getAsnResponse();

    List<Object> getAdapterData();

    double getPlanWeight();

    double getQtyRcvEa();

    String getToLoc();

    String getToId();

    String getLotAtt05();

    String getLotAtt06();

    String getSerialNo();

    void scanGoodsSuccessfully();

    void addAdapterData(SerialDetailEntity serialDetail);

    void updateView();

    void initDataView(AsnResponseEntity asnResponse);
}
