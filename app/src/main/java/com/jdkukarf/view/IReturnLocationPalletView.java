package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;

public interface IReturnLocationPalletView extends IBaseNetView{
    String getLoadingNo();

    void goToDetail(JSONObject jsonObject);
}
