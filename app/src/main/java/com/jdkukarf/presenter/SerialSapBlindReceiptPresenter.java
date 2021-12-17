package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ISerialSapBlindReceiptView;

/**
 * Created by Jimmy on 2019/4/23.
 */

public class SerialSapBlindReceiptPresenter extends BasePresenter {

    private ISerialSapBlindReceiptView iSerialSapBlindReceiptView;

    public SerialSapBlindReceiptPresenter(ISerialSapBlindReceiptView iSerialBlindReceiptView) {
        this.iSerialSapBlindReceiptView = iSerialBlindReceiptView;
    }

    public void getWMSRF_RC_QuerySelectBox() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", "SYS_WM_FLOOR_LEVEL");

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySelectBox, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialSapBlindReceiptView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iSerialSapBlindReceiptView.setItemData(JSON.parseArray(
                                JSON.parseObject(body).getString("rfSeleteDetail_Response"), ItemEntity.class));
                    }
                });
    }
}
