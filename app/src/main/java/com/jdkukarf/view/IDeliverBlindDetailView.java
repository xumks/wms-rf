package com.jdkukarf.view;

import com.jdkukarf.model.entity.RfScanBlindShipsEntity;

import java.util.List;

public interface IDeliverBlindDetailView extends IBaseNetView {

    String getLogisticNo();

    String getHearderRequest();

    String getSerialNunber();

    List<Object> getAdapterData();

    void addAdapterData(RfScanBlindShipsEntity rfScanBlindShipsEntity);

    void removeAdapterData(String serialNo);

    void playErrorSoundPool();

    void finish();
}
