package com.jdkukarf.view;

import com.jdkukarf.model.entity.SerialDetailEntity;

import java.util.List;

public interface ILoadingGoodsDetailView extends IBaseNetView{
    String getLogisticNo();

    String getLocCode();

    String getSerialNo();

    List<Object> getAdapterData();

    void addAdapterData(SerialDetailEntity serialDetail);

    void finish();

    void playErrorSoundPool();
}
