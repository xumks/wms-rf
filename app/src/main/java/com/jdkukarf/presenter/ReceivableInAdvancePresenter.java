package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IReceivableInAdvanceView;

/**
 * Created by Jimmy on 2019/7/25.
 */

public class ReceivableInAdvancePresenter extends BasePresenter {

    private IReceivableInAdvanceView iReceivableInAdvanceView;

    public ReceivableInAdvancePresenter(IReceivableInAdvanceView iReceivableInAdvanceView) {
        this.iReceivableInAdvanceView = iReceivableInAdvanceView;
    }

    public void getRfQueryPreAsnHeader(final boolean isSatrt) {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iReceivableInAdvanceView.getDeliveryNo());//送货单号
        jsonObject.put("status", "00");//过滤状态，固定’00’

        HttpRequest.postString(ApiServer.RfQueryPreAsnHeader, jsonObject)
                .subscribe(new BaseObserver<String>(iReceivableInAdvanceView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        if (isSatrt) {
                            iReceivableInAdvanceView.startCaseJoin(body);
                        } else {
                            iReceivableInAdvanceView.setAsnNo(JSON.parseObject(body).getString("asnNo"));
                            iReceivableInAdvanceView.setBody(body);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iReceivableInAdvanceView.setAsnNo("");
                        iReceivableInAdvanceView.setBody("");
                        iReceivableInAdvanceView.setGetReceiveBill(true);
                        iReceivableInAdvanceView.requestFocus();
                    }
                });

    }

    public void getRfQueryPreReceiveAsn(final boolean isSatrt) {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iReceivableInAdvanceView.getDeliveryNo());//送货单号
        jsonObject.put("status", "00");//过滤状态，固定’00’

        HttpRequest.postString(ApiServer.RfQueryPreReceiveAsn, jsonObject)
                .subscribe(new BaseObserver<String>(iReceivableInAdvanceView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        if (isSatrt) {
                            iReceivableInAdvanceView.startOneReceive(body);
                        } else {
                            iReceivableInAdvanceView.setAsnNo(JSON.parseObject(body).getString("asnNo"));
                            iReceivableInAdvanceView.setBody(body);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iReceivableInAdvanceView.setAsnNo("");
                        iReceivableInAdvanceView.setBody("");
                    }
                });

    }

    /**
     * 获取订单
     */
    public void getRfReceiveDeliveryNoteGetLogisticNo() {

        if (TextUtils.isEmpty(iReceivableInAdvanceView.getDeliveryNo())) {
            iReceivableInAdvanceView.showMsg(R.string.DeliveryNoteNotEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iReceivableInAdvanceView.getDeliveryNo());

        HttpRequest.postString(ApiServer.RfReceiveDeliveryNoteGetLogisticNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceivableInAdvanceView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iReceivableInAdvanceView.setAsnNo(
                                JSON.parseObject(body).getString("asnNo"));
                        iReceivableInAdvanceView.showMsg(R.string.FetchSuccess);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });

    }
}
