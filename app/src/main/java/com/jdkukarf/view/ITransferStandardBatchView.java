package com.jdkukarf.view;

import com.jdkukarf.model.entity.SkuDetailResponseEntity;

import java.util.List;

public interface ITransferStandardBatchView extends IBaseNetView {

    void goToSkuActivity(String skuDetails);

    void requestFocus();

    String getToLoc();

    String getFmLoc();

    String getSkuName();

    String getToQtyUom();

    List<Object> getAdapterData();

    List<SkuDetailResponseEntity> getMoreOwnerResponse();

    void cleanData();

    void setSkuDetailResponse(String body);

}
