package com.jdkukarf.view;

import com.jdkukarf.model.entity.ItemPutGoodsGoEntity;

import java.util.List;

public interface IPutGoodsTaskView extends IBaseNetView {

    String getPalletCode();

    void setPalletCode(String palletCode);

    String getLoadPort();

    void setLoadPort(String loadPort);

    void setItemPutGoodsGoEntities(List<ItemPutGoodsGoEntity> itemPutGoodsGoEntities);

    List<ItemPutGoodsGoEntity> getItemPutGoodsGoEntities( );

    public void setPlNum(int plNum);

    public int getPlNum();

    public void setQtyPkEa(int qtyPkEa);

    public int getQtyPkEa();

    public void setReturnCode(int returnCode);

    public int getReturnCode();

    public void setReturnMessage(String returnMessage);

    public String getReturnMessage();

    public void setVehicleNo(String vehicleNo);

    public String getVehicleNo();


    void finish();
}
