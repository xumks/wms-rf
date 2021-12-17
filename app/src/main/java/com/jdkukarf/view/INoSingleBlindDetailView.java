package com.jdkukarf.view;

import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.entity.SkuResponseEntity;

import java.util.List;

public interface INoSingleBlindDetailView extends IBaseNetView{

    void cleanViewData();

    String getWorkNo();

    String getOwnerCode();

    String getSkuCode();

    String getLocCode();

    String getAsnNo();

    String getSerialNo();

    String getTraceId();

    String getUomCode();

    String getQtyAsnEa();

    String getQtyRcvEa();

    String getRcvWeight();

    String getSkuWeight();

    String getLotAtt05();

    String getLotAtt06();

    List<Object> getAdapterData();

    SkuResponseEntity getSkuResponse();

    void addAdapterData(SerialDetailEntity serialDetail);

    void setSkuResponse(SkuResponseEntity skuResponseEntity);

    void noSingleBlindSuccessfully();
}
