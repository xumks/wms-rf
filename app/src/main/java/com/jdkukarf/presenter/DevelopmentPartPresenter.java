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
import com.jdkukarf.view.IDevelopmentPartView;

public class DevelopmentPartPresenter extends BasePresenter {
    private IDevelopmentPartView iDevelopmentPartView;
    private String traceId;                 //源跟踪号

    public DevelopmentPartPresenter(IDevelopmentPartView iDevelopmentPartView) {
        this.iDevelopmentPartView = iDevelopmentPartView;
    }

    //扫描商品二维码
    public void getRfProductDevelopmentSku(Double qty) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("skuCode", Utils.getProductCode(iDevelopmentPartView.getGoods()));
        jsonObject.put("ownerCode", iDevelopmentPartView.getOwnerCode());
        jsonObject.put("qty", qty);

        HttpRequest.postString(ApiServer.RfProductDevelopmentSku, jsonObject)
                .subscribe(new BaseObserver<String>(iDevelopmentPartView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iDevelopmentPartView.addAdapterData(JSON.parseObject(body).getString("queryOwnerSkuDetails"));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDevelopmentPartView.playErrorSoundPool();
                        iDevelopmentPartView.requestFocus();
                    }
                });

    }

    //确认接口
    public void getRfProductDevelopmentAsn() {

        if (iDevelopmentPartView.getAdapterData().size() == 0) {
            iDevelopmentPartView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("rfAsnDetailRequests", iDevelopmentPartView.getAdapterData());//序列号集合
        HttpRequest.postString(ApiServer.RfProductDevelopmentAsn, jsonObject)
                .subscribe(new BaseObserver<String>(iDevelopmentPartView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        traceId = jsonObject.getString("traceId");                 //源跟踪号
                        iDevelopmentPartView.setLocation(jsonObject.getString("locCode"));//推荐库位
                        iDevelopmentPartView.showMsg(R.string.SubmissionSuccessful);
                        iDevelopmentPartView.setViewEnabled(false);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDevelopmentPartView.playErrorSoundPool();
                    }
                });

    }

    //上架确认
    public void getRfExecPaTaskByTraceID() {

        if (TextUtils.isEmpty(iDevelopmentPartView.getGrounding())) {
            iDevelopmentPartView.showMsg(R.string.ShelfLocationCannotBeEmpty);
            return;
        }
        if (TextUtils.isEmpty(traceId)) {
            iDevelopmentPartView.showMsg(R.string.SourceTrackingNumberCannotBeEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", iDevelopmentPartView.getGrounding());     //上架库位
        jsonObject.put("traceId", traceId);                                      //源跟踪号
        HttpRequest.postString(ApiServer.RfExecPaTaskByTraceID, jsonObject)
                .subscribe(new BaseObserver<String>(iDevelopmentPartView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iDevelopmentPartView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iDevelopmentPartView.cleanData();
                    }

                });
    }

}
