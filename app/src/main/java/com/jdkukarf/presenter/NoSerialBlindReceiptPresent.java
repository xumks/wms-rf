package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.INoSerialBlindReceiptView;

/**
 * Created by 89005386 on 2019/1/7.
 */

public class NoSerialBlindReceiptPresent extends BasePresenter {

    private INoSerialBlindReceiptView iNoSerialBlindReceiptView;
    private String traceId;                 //源跟踪号

    public NoSerialBlindReceiptPresent(INoSerialBlindReceiptView iNoSerialBlindReceiptView) {
        this.iNoSerialBlindReceiptView = iNoSerialBlindReceiptView;
    }

    //扫描序列号
    public void getRfQuerySkuByOwnerSku(Double qty) {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("workNo", Utils.getWorkCode(iNoSerialBlindReceiptView.getSerialNumber()));
        jsonObject.put("skuCode", Utils.getProductCode(iNoSerialBlindReceiptView.getSerialNumber()));
        jsonObject.put("qty", qty);

        HttpRequest.postString(ApiServer.RfQuerySkuByOwnerSku, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSerialBlindReceiptView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iNoSerialBlindReceiptView.addAdapterData(JSON.parseObject(body).getString("queryOwnerSkuDetails"));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSerialBlindReceiptView.playErrorSoundPool();
                        iNoSerialBlindReceiptView.requestFocus();
                    }
                });

    }

    //确认接口
    public void getRfSkuReceiveAsn() {

        if (iNoSerialBlindReceiptView.getAdapterData().size() == 0) {
            iNoSerialBlindReceiptView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("rfAsnDetailRequests", iNoSerialBlindReceiptView.getAdapterData());//序列号集合
        HttpRequest.postString(ApiServer.RfSkuReceiveAsn, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSerialBlindReceiptView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        traceId = jsonObject.getString("traceId");                 //源跟踪号
                        iNoSerialBlindReceiptView.setLocation(jsonObject.getString("locCode"));//推荐库位
                        iNoSerialBlindReceiptView.showMsg(R.string.SubmissionSuccessful);
                        iNoSerialBlindReceiptView.setViewEnabled(false);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSerialBlindReceiptView.playErrorSoundPool();
                    }
                });

    }

    //上架确认
    public void getRfExecPaTaskByTraceID() {

        if (TextUtils.isEmpty(iNoSerialBlindReceiptView.getGrounding())) {
            iNoSerialBlindReceiptView.showMsg(R.string.ShelfLocationCannotBeEmpty);
            return;
        }
        if (TextUtils.isEmpty(traceId)) {
            iNoSerialBlindReceiptView.showMsg(R.string.SourceTrackingNumberCannotBeEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", iNoSerialBlindReceiptView.getGrounding());     //上架库位
        jsonObject.put("traceId", traceId);                                      //源跟踪号
        HttpRequest.postString(ApiServer.RfExecPaTaskByTraceID, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSerialBlindReceiptView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iNoSerialBlindReceiptView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iNoSerialBlindReceiptView.cleanData();
                        iNoSerialBlindReceiptView.resetQtyMap();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSerialBlindReceiptView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iNoSerialBlindReceiptView.playErrorSoundPool();
                    }

                });
    }

    // 获取收货数量校验是否开启参数
    public void getCheckReceiveQtyParameter() {

        JSONObject jsonObject = new JSONObject();

        HttpRequest.postString(ApiServer.RfQueryCheckReceiveQtyParameter, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSerialBlindReceiptView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iNoSerialBlindReceiptView.checkReceiveQtyAndAddAdapterData(JSON.parseObject(body).getString("returnData"));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNoSerialBlindReceiptView.playErrorSoundPool();
                        iNoSerialBlindReceiptView.requestFocus();
                    }
                });
    }
}
