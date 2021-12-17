package com.jdkukarf.view;

import com.jdkukarf.model.entity.TransferProductEntity;

import java.util.List;

public interface ITransferByVirtualSerialNoView extends IBaseNetView {

    void goToProductList();

    void addProduct(TransferProductEntity productEntity);

    List<TransferProductEntity> getProductList();

    String getSerialNo();

    String getToLoc();

    void cleanView();

    void cleanData();

    void playErrorSoundPool();
}
