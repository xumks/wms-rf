package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IQrCodePrintView;

/**
 * Created by Jimmy on 2019/7/26.
 */

public class QrCodePrintPresenter extends BasePresenter {

    private IQrCodePrintView iQrCodePrintView;

    public QrCodePrintPresenter(IQrCodePrintView iQrCodePrintView) {
        this.iQrCodePrintView = iQrCodePrintView;
    }

    public void getRfGetBillNoByQty() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("qty", iQrCodePrintView.getPrintNumber());

        HttpRequest.postString(ApiServer.RfGetBillNoByQty, jsonObject)
                .subscribe(new BaseObserver<String>(iQrCodePrintView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iQrCodePrintView.setData(body);
                    }

                });

    }
}
