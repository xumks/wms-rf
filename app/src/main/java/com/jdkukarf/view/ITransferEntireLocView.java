package com.jdkukarf.view;

import com.jdkukarf.model.entity.TransferDetailEntity;

import java.util.List;

public interface ITransferEntireLocView extends IBaseNetView {

    void goToLocDetail(List<TransferDetailEntity> detailEntityList);

    void setDetailEntityList(List<TransferDetailEntity> detailEntityList);

    String getFmLoc();

    String getToLoc();

    void cleanData();
}
