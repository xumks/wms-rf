package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IInventTrackingBySerialNoView;

public class InventoryTrackingBySerialNoPresenter extends BasePresenter {

    private IInventTrackingBySerialNoView iInventTrackingBySerialNoView;

    public InventoryTrackingBySerialNoPresenter(IInventTrackingBySerialNoView iInventTrackingBySerialNoView) {
        this.iInventTrackingBySerialNoView = iInventTrackingBySerialNoView;
    }

    public void queryBySerialNo() {

        if (TextUtils.isEmpty(iInventTrackingBySerialNoView.getSerialNo())) {
            iInventTrackingBySerialNoView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            return;
        }
        iInventTrackingBySerialNoView.cleanDate();

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(iInventTrackingBySerialNoView.getSerialNo()));
        jsonObject.put("skuCode", Utils.getProductCode(iInventTrackingBySerialNoView.getSerialNo()));
        jsonObject.put("modelNo", Utils.getModelNo(iInventTrackingBySerialNoView.getSerialNo()));
        HttpRequest.postString(ApiServer.querySerialTraceAZ, jsonObject)
                .subscribe(new BaseObserver<String>(iInventTrackingBySerialNoView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iInventTrackingBySerialNoView.setViewData(body);
                        iInventTrackingBySerialNoView.setQueryStatus(true);
                    }

                });
    }

    public void confirmTracking() {
        if (TextUtils.isEmpty(iInventTrackingBySerialNoView.getSerialNo())) {
            iInventTrackingBySerialNoView.showMsg(R.string.EnterDeliveryOrderNumber);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(iInventTrackingBySerialNoView.getSerialNo()));
        jsonObject.put("modelNo", iInventTrackingBySerialNoView.getModelNo());
        jsonObject.put("skuCode", Utils.getProductCode(iInventTrackingBySerialNoView.getSerialNo()));
        HttpRequest.postString(ApiServer.querySerialTraceInOutAZ, jsonObject)
                .subscribe(new BaseObserver<String>(iInventTrackingBySerialNoView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iInventTrackingBySerialNoView.goToTrackingList(body);
                    }

                });

    }

}
