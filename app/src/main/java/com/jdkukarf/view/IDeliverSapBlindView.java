package com.jdkukarf.view;

import com.jdkukarf.model.entity.ItemEntity;

import java.util.ArrayList;

public interface IDeliverSapBlindView extends IBaseNetView {

    String getSoType();

    String getDef1();

    String getVehicleNo();

    String getDefCombobox1();

    String getDefCombobox2();

    String getDefCombobox3();

    void startDeliverBlindDetail(String hearderRequest);

    void playErrorSoundPool();

    String getSubOrderType();

    String getMoveType();

    String getCostCenter();

    String getMoveInWhCode();

    String getMoveOutWhCode();

    String initSelectData(String cfgKey, ArrayList<ItemEntity> itemEntityList);
}
