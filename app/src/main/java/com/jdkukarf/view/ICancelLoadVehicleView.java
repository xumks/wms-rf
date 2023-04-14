package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;

public interface ICancelLoadVehicleView extends IBaseNetView {

    String getSerialNo();

    String getPalletCode();

    String getLoadingNo();

    String getAppointNo();

    void setSerialNo(String serialNo);

    void setPalletCode(String palletCode);

    void setLoadingNo(String loadingNo);

    void setAppointNo(String appointNo);

    void cleanData();

    void requestFocus();

    void showList(QueryTrayingResponseEntity queryTrayingResponseEntity, String title);

    void goToDetail(JSONObject jsonObject);

    String getName();

    void playErrorSoundPool();
}
