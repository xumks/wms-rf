package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;

public interface IStockSearchView extends IBaseNetView{
    int getSelectTab();

    String getContent();
    void setContent(String content);

    void goToDetail(JSONObject jsonObject);
    void goToTrayDetail(JSONObject jsonObject);

    String getSerialNo();

    void playErrorSoundPool();

    void playSuccessfulSoundPool();
}
