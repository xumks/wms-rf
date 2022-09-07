package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;

import java.util.List;

public interface IPutGoodsGoView extends IBaseNetView {

    String getPalletCode();

    String getLoadPort();

    void setPalletCode(String palletCode);

    void setLoadPort(String loadPort);

    void setBody(String body);

    void setItemData(List<ItemEntity> itemEntity);

    void cleanData();

    void requestFocus();

    void showList(QueryTrayingResponseEntity queryTrayingResponseEntity);

    void goToDetailPallet(JSONObject jsonObject);

    void setBtnNextEnable(boolean b);

    void setBtnConfirmEnable(boolean b);

    String getLoadPortName();
}
