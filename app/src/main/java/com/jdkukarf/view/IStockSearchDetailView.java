package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.entity.StockSearchItemEntity;

import java.util.List;

public interface IStockSearchDetailView extends IBaseNetView {
    void goToDetailPallet(JSONObject jsonObject);

    void showList(List<StockSearchItemEntity> list);
}
