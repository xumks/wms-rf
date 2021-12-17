package com.jdkukarf.view;

public interface IDeliverBlindView extends IBaseNetView {

    String getSoType();

    String getDef1();

    String getVehicleNo();

    String getDefCombobox1();

    String getDefCombobox2();

    String getDefCombobox3();

    void startDeliverBlindDetail(String hearderRequest);

    void playErrorSoundPool();
}
