package com.jdkukarf.view;

import com.jdkukarf.model.entity.QueryTrayingResponseEntity;

import java.util.List;

public interface ICancelLoadVehicleDetailView extends IBaseNetView {
    String getName();

    void showList(List<QueryTrayingResponseEntity.InvLotLocStockDetailBean> list);

    String getPalletCode();

    void successChangeView();
}
