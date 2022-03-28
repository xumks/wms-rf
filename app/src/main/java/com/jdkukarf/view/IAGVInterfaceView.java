package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;

public interface IAGVInterfaceView extends IBaseNetView {

    String getSerialNo();

    String getPalletCode();

    String getInterCode();

    String getCurrentFloor();

    String getTargetLocation();

    void setSerialNo(String serialNo);

    void setPalletCode(String palletCode);

    void setCurrnetFoor(String currnetFoor);

    void setRecommendLocation(String recommendLocation);

    void cleanData();

    void requestFocus();

    void showList(QueryTrayingResponseEntity queryTrayingResponseEntity);

    void goToDetailPallet(JSONObject jsonObject);
}
