package com.jdkukarf.view;

import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.entity.SkuDetailEntity;

import java.util.List;

public interface ILoadingGoodsDetailView extends IBaseNetView{
    String getLogisticNo();

    String getLocCode();

    String getSerialNo();

    List<Object> getAdapterData();

    void addAdapterData(SerialDetailEntity serialDetail);

    void addAdapterData(SkuDetailEntity skuDetailEntity);

    void finish();

    void playErrorSoundPool();

    // 获取上个页面传过来的装车号
    String getLdNo();

    // 获取装车数
    String getQty();

    void setQty(Integer qty);

    void enableQty();

    void disableQty();

    // 收货数框是否可用状态
    boolean getQtyIsEnable();
}
