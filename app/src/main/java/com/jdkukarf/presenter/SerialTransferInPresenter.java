package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ISerialBlindReceiptView;
import com.jdkukarf.view.ISerialTransferInView;

/**
 * Created by Jimmy on 2019/4/23.
 */

public class SerialTransferInPresenter extends BasePresenter {

    private ISerialTransferInView iSerialTransferInView;

    public SerialTransferInPresenter(ISerialTransferInView iSerialTransferInView) {
        this.iSerialTransferInView = iSerialTransferInView;
    }

    public void getWMSRF_RC_QuerySelectBox() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", "SYS_WM_FLOOR_LEVEL");

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySelectBox, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialTransferInView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iSerialTransferInView.setItemData(JSON.parseArray(
                                JSON.parseObject(body).getString("rfSeleteDetail_Response"), ItemEntity.class));
                    }
                });
    }
}
