package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IReturnLocationPalletView;

public class ReturnLocationPalletPresenter extends BasePresenter {
    private IReturnLocationPalletView iReturnLocationPalletView;

    public ReturnLocationPalletPresenter(IReturnLocationPalletView iReturnLocationPalletView) {
        this.iReturnLocationPalletView = iReturnLocationPalletView;
    }

    public void querySoHeaderByLogisticNo() {
        if (TextUtils.isEmpty(iReturnLocationPalletView.getLoadingNo())) {
            iReturnLocationPalletView.showMsg(R.string.ScanOrEnterLoadNumber);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iReturnLocationPalletView.getLoadingNo());
        jsonObject.put("isTraying","Y");
        HttpRequest.postString(ApiServer.WMSRF_TL_querySoHeaderByLogisticNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReturnLocationPalletView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        Constants.BIGDATA = body;
                        iReturnLocationPalletView.goToDetail(JSON.parseObject(body));
                    }

                });

    }

}
