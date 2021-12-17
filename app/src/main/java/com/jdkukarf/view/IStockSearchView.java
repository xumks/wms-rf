package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;

public interface IStockSearchView extends IBaseNetView{
    int getSelectTab();

    String getContent();

    void goToDetail(JSONObject jsonObject);
}
