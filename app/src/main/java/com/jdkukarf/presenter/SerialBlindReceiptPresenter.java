package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ISerialBlindReceiptView;

/**
 * Created by Jimmy on 2019/4/23.
 */

public class SerialBlindReceiptPresenter extends BasePresenter {

    private ISerialBlindReceiptView iSerialBlindReceiptView;

    public SerialBlindReceiptPresenter(ISerialBlindReceiptView iSerialBlindReceiptView) {
        this.iSerialBlindReceiptView = iSerialBlindReceiptView;
    }

    public void getWMSRF_RC_QuerySelectBox() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", "SYS_WM_FLOOR_LEVEL");

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySelectBox, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialBlindReceiptView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iSerialBlindReceiptView.setItemData(JSON.parseArray(
                                JSON.parseObject(body).getString("rfSeleteDetail_Response"), ItemEntity.class));
                    }
                });
    }
}
