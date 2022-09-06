package com.jdkukarf.view;

import com.jdkukarf.model.entity.EsCompany;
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

    /**
     * 初始化仓库下拉列表
     *
     * @param itemEntityList
     */
//    void initWhSelectData(ArrayList<ItemEntity> itemEntityList);

    /**
     * 初始化基地下拉列表
     *
     * @param esCompanyList
     */
    void initBaseSelectData(ArrayList<EsCompany> esCompanyList);

    /**
     * 默认选中当前基地
     */
    void setDefaultBase();
}
