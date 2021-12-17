package com.jdkukarf.view;

import com.jdkukarf.model.entity.RfScanBlindShipsEntity;

import java.util.List;

public interface IDeliverSapBlindDetailView extends IBaseNetView {

    String getLogisticNo();

    String getHearderRequest();

    String getSerialNunber();

    List<Object> getAdapterData();

    void addAdapterData(RfScanBlindShipsEntity rfScanBlindShipsEntity);

    void playErrorSoundPool();

    void finish();

    void removeAdapterData(String serialNo);
}
