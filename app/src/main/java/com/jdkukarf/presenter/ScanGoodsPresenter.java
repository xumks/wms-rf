package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AsnResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IScanGoodsView;

import java.util.List;

/**
 * Created by Jimmy on 2019/1/4.
 */

public class ScanGoodsPresenter extends BasePresenter {

    private IScanGoodsView iScanGoodsView;

    public ScanGoodsPresenter(IScanGoodsView iScanGoodsView) {
        this.iScanGoodsView = iScanGoodsView;
    }

    public void getWMSRF_RC_CheckAsnIsPalletize() {

        JSONObject jsonObject = new JSONObject();
        if(TextUtils.isEmpty(iScanGoodsView.getDeliveryNo())){
            jsonObject.put("asnNo", iScanGoodsView.getReceiptNo());
        }else {
            jsonObject.put("asnNo", "");
        }
        jsonObject.put("deliveryNo", iScanGoodsView.getDeliveryNo());
        jsonObject.put("funType", "2");

        HttpRequest.postString(ApiServer.WMSRF_RC_CheckAsnIsPalletize, jsonObject)
                .subscribe(new BaseObserver<String>(iScanGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iScanGoodsView.setReceiptNo(JSON.parseObject(body).getString("asnNo"));
                        if(!TextUtils.isEmpty(iScanGoodsView.getReceiptNo())){
                            iScanGoodsView.startNext();
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iScanGoodsView.setReceiptNo("");
                    }
                });

    }

    public void getRfReceiveDeliveryQuery() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iScanGoodsView.getDeliveryNo());

        HttpRequest.postString(ApiServer.RfReceiveDeliveryQuery, jsonObject)
                .subscribe(new BaseObserver<String>(iScanGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iScanGoodsView.setReceiptNo(JSON.parseObject(body).getString("asnNo"));
                        if(!TextUtils.isEmpty(iScanGoodsView.getReceiptNo())){
                            iScanGoodsView.startNext();
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        if (!TextUtils.isEmpty(t.getIsPull()) && TextUtils.equals("Y",t.getIsPull())) {
                            iScanGoodsView.showMsg(R.string.PleaseGetOrder);
                            iScanGoodsView.setGetDeliveryNote(true);
                        }
                        iScanGoodsView.setReceiptNo("");
                        iScanGoodsView.requestFocus();
                    }
                });

    }

    public void getRfReceiveDeliveryNoteGetLogisticNo() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iScanGoodsView.getDeliveryNo());

        HttpRequest.postString(ApiServer.RfReceiveDeliveryNoteGetLogisticNo, jsonObject)
                .subscribe(new BaseObserver<String>(iScanGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iScanGoodsView.setReceiptNo(JSON.parseObject(body).getString("asnNo"));
                        if(!TextUtils.isEmpty(iScanGoodsView.getReceiptNo())){
                            iScanGoodsView.startNext();
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iScanGoodsView.setReceiptNo("");
                    }
                });

    }

    public void getWMSRF_RC_QueryAsnDetailByTraceIDOrSku() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iScanGoodsView.getReceiptNo());
        jsonObject.put("skuCode", Utils.getProductCode(iScanGoodsView.getSkuCode()));
        jsonObject.put("funType", "2");

        HttpRequest.postString(ApiServer.WMSRF_RC_QueryAsnDetailByTraceIDOrSku, jsonObject)
                .subscribe(new BaseObserver<String>(iScanGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<AsnResponseEntity> asnResponse = JSON.parseArray(
                                JSON.parseObject(body).getString("asnResponse"), AsnResponseEntity.class);
                        iScanGoodsView.startDetail(asnResponse.get(0));
                    }
                });

    }
}
