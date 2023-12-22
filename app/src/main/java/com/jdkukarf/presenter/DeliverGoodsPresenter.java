package com.jdkukarf.presenter;

import android.text.TextUtils;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IDeliveryGoodsView;

public class DeliverGoodsPresenter extends BasePresenter {

    private IDeliveryGoodsView iDeliveryGoodsView;

    public DeliverGoodsPresenter(IDeliveryGoodsView iDeliveryGoodsView) {
        this.iDeliveryGoodsView = iDeliveryGoodsView;
    }

    public void confirmDelivery() {
        if (TextUtils.isEmpty(iDeliveryGoodsView.getSoNo())) {
            iDeliveryGoodsView.showMsg(R.string.EnterDeliveryOrderNumber);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soNo", iDeliveryGoodsView.getSoNo());
        HttpRequest.postString(ApiServer.saveShipment, jsonObject)
                .subscribe(new BaseObserver<String>(iDeliveryGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iDeliveryGoodsView.cleanDate(true);
                    }

                });

    }

    public void querySoNo() {

        if (TextUtils.isEmpty(iDeliveryGoodsView.getSoNo())) {
            iDeliveryGoodsView.showMsg(R.string.EnterDeliveryOrderNumber);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soNo", iDeliveryGoodsView.getSoNo());
        HttpRequest.postString(ApiServer.queryShipment, jsonObject)
                .subscribe(new BaseObserver<String>(iDeliveryGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iDeliveryGoodsView.setOwnerName(JSON.parseObject(body).getString("ownerName"));
                        iDeliveryGoodsView.setShipmentAmount(JSON.parseObject(body).getString("shipmentAmount"));
                        iDeliveryGoodsView.setQueryStatus(true);
                    }

                });
    }

}
