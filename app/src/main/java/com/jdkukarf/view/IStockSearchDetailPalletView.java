package com.jdkukarf.view;

import com.jdkukarf.model.entity.QueryTrayingResponseEntity;

import java.util.List;

public interface IStockSearchDetailPalletView extends IBaseNetView {
    void showList(List<QueryTrayingResponseEntity.InvLotLocStockDetailBean> list);
}
