package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;

public interface IStockSearchView extends IBaseNetView {
    int getSelectTab();

    String getContent();

    void setContent(String content);

    void goToDetail(JSONObject jsonObject);

    String getSerialNo();

    void playErrorSoundPool();

    void playSuccessfulSoundPool();

    /**
     * 调整到托盘详情
     *
     * @param jsonObject
     */
    void goToDetailPallet(JSONObject jsonObject);

    /**
     * 获取预约单号
     *
     * @return
     */
    String getAppointNo();
}
