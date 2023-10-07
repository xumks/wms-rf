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
import com.jdkukarf.view.ISerialSapCompleteinReceiptDetailView;

/**
 * Created by yuxueqing on 2022-05-24
 */

public class SerialSapCompleteinReceiptDetailPresent extends BasePresenter {

    private ISerialSapCompleteinReceiptDetailView iSerialSapCompleteinReceiptDetailView;

    public SerialSapCompleteinReceiptDetailPresent(ISerialSapCompleteinReceiptDetailView iSerialSapCompleteinReceiptDetailView) {
        this.iSerialSapCompleteinReceiptDetailView = iSerialSapCompleteinReceiptDetailView;
    }

    //扫描序列号带出货主信息并且将数据添加至适配器
    public void getWMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(iSerialSapCompleteinReceiptDetailView.getSerialNumber())); //序列号
        jsonObject.put("workNo", Utils.getWorkCode(iSerialSapCompleteinReceiptDetailView.getSerialNumber()));    //工单号
        HttpRequest.postString(ApiServer.WMSRF_RC_InWhRecevingQueryOwnerCodeByWorkNoOrSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialSapCompleteinReceiptDetailView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject resultJsonObject = JSON.parseObject(body);
//                        iSerialSapCompleteinReceiptDetailView.addAdapterData(resultJsonObject.getString("ownerCode"), resultJsonObject.getString("ownerName"));
                        iSerialSapCompleteinReceiptDetailView.addAdapterData(resultJsonObject);
                    }
                });
    }

    //确认接口
    public void comfire() {
        if (iSerialSapCompleteinReceiptDetailView.getAdapterData().size() == 0) {
            iSerialSapCompleteinReceiptDetailView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialsDetails", iSerialSapCompleteinReceiptDetailView.getAdapterData());//序列号集合
        HttpRequest.postString(ApiServer.WMSRF_RC_InWhRecevingBySerials, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialSapCompleteinReceiptDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        iSerialSapCompleteinReceiptDetailView.showMsg(R.string.ReceiveSuccess);
//                        iSerialSapCompleteinReceiptDetailView.setViewEnabled(false);
                        iSerialSapCompleteinReceiptDetailView.cleanData();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iSerialSapCompleteinReceiptDetailView.playErrorSoundPool();
                    }
                });

    }
}
