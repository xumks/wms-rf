package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.entity.StockLabelPrintEntity;

public interface IStockLabelDetailView extends IBaseNetView {
    String getSerialNo();

    String getPalletCode();

    void setView(JSONObject jsonObject);

    String getLogisticNo();

    String getTrayCode();

    String getQtyAll();

    void print(StockLabelPrintEntity.DetailListBean detailListBean);
}
