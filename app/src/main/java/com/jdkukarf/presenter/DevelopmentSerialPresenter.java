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
import com.jdkukarf.view.IDevelopmentSerialView;

public class DevelopmentSerialPresenter extends BasePresenter {
    private IDevelopmentSerialView iDevelopmentSerialView;
    private String traceId;                 //源跟踪号

    public DevelopmentSerialPresenter(IDevelopmentSerialView iDevelopmentSerialView) {
        this.iDevelopmentSerialView = iDevelopmentSerialView;
    }

    //扫描商品二维码
    public void getRfResearchDevelopmentSerial() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(iDevelopmentSerialView.getGoods()));
        jsonObject.put("ownerCode", iDevelopmentSerialView.getOwnerCode());

        HttpRequest.postString(ApiServer.RfResearchDevelopmentSerial, jsonObject)
                .subscribe(new BaseObserver<String>(iDevelopmentSerialView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iDevelopmentSerialView.addAdapterData(body);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDevelopmentSerialView.playErrorSoundPool();
                        iDevelopmentSerialView.requestFocus();
                    }
                });

    }

    //确认接口
    public void getRfProductDevelopmentAsn() {

        if (iDevelopmentSerialView.getAdapterData().size() == 0) {
            iDevelopmentSerialView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialsDetails", iDevelopmentSerialView.getAdapterData());//序列号集合
        HttpRequest.postString(ApiServer.RfResearchDevelopmentRecevice, jsonObject)
                .subscribe(new BaseObserver<String>(iDevelopmentSerialView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        traceId = jsonObject.getString("traceId");                 //源跟踪号
                        iDevelopmentSerialView.setLocation(jsonObject.getString("locCode"));//推荐库位
                        iDevelopmentSerialView.showMsg(R.string.SubmissionSuccessful);
                        iDevelopmentSerialView.setViewEnabled(false);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDevelopmentSerialView.playErrorSoundPool();
                    }
                });

    }

    //上架确认
    public void getRfExecPaTaskByTraceID() {

        if (TextUtils.isEmpty(iDevelopmentSerialView.getGrounding())) {
            iDevelopmentSerialView.showMsg(R.string.ShelfLocationCannotBeEmpty);
            return;
        }
        if (TextUtils.isEmpty(traceId)) {
            iDevelopmentSerialView.showMsg(R.string.SourceTrackingNumberCannotBeEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", iDevelopmentSerialView.getGrounding());     //上架库位
        jsonObject.put("traceId", traceId);                                      //源跟踪号
        HttpRequest.postString(ApiServer.RfExecPaTaskByTraceID, jsonObject)
                .subscribe(new BaseObserver<String>(iDevelopmentSerialView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iDevelopmentSerialView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iDevelopmentSerialView.cleanData();
                    }

                });
    }

}
