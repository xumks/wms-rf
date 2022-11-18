package com.jdkukarf.view;

import com.jdkukarf.model.entity.TransferDetailEntity;

import java.util.List;

public interface ITransferStandardView extends IBaseNetView {

    void goToSkuActivity(List<TransferDetailEntity> productList);

    void cleanData();

    void requestFocus();

    String getToLoc();

    String getFmLoc();

    String getSkuName();

    String getEbcuNameCn();

    String getToQtyUom();

    String getOwnerCode();

    void setReturnInfo(TransferDetailEntity entity);

    void fillData(TransferDetailEntity entity);
}
