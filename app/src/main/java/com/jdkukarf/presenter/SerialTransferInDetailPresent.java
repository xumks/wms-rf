package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ISerialBlindReceiptDetailView;
import com.jdkukarf.view.ISerialTransferInDetailView;

/**
 * Created by 89005386 on 2019/1/7.
 */

public class SerialTransferInDetailPresent extends BasePresenter {

    private ISerialTransferInDetailView iSerialTransferInDetailView;
    private String traceId;                 //源跟踪号

    public SerialTransferInDetailPresent(ISerialTransferInDetailView iSerialTransferInDetailView) {
        this.iSerialTransferInDetailView = iSerialTransferInDetailView;
    }

    //扫描序列号带出货主信息并且将数据添加至适配器
    public void getWMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(iSerialTransferInDetailView.getSerialNumber()));                                                     //序列号
        jsonObject.put("workNo", Utils.getWorkCode(iSerialTransferInDetailView.getSerialNumber()));                                                        //工单号
        HttpRequest.postString(ApiServer.WMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNoOfSerialIn, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialTransferInDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iSerialTransferInDetailView.addAdapterData(JSON.parseObject(body, SerialDetailEntity.class));
                    }

                });
    }

    //确认接口
    public void comfire() {
        if (iSerialTransferInDetailView.getAdapterData().size() == 0) {
            iSerialTransferInDetailView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("floor", iSerialTransferInDetailView.getFloor());//上架区域
        jsonObject.put("serialsDetails", iSerialTransferInDetailView.getAdapterData());//序列号集合
        HttpRequest.postString(ApiServer.WMSRF_RC_RecevingBySerialsOfSerialIn, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialTransferInDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        traceId = jsonObject.getString("traceId");                 //源跟踪号
                        iSerialTransferInDetailView.setLocation(jsonObject.getString("locCode"));//推荐库位
                        iSerialTransferInDetailView.showMsg(R.string.SubmissionSuccessful);
                        iSerialTransferInDetailView.setViewEnabled(false);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iSerialTransferInDetailView.playErrorSoundPool();
                    }
                });

    }

    //上架确认
    public void putawayConfirm() {
        if (TextUtils.isEmpty(iSerialTransferInDetailView.getGrounding())) {
            iSerialTransferInDetailView.showMsg(R.string.ShelfLocationCannotBeEmpty);
            return;
        }
        if (TextUtils.isEmpty(traceId)) {
            iSerialTransferInDetailView.showMsg(R.string.SourceTrackingNumberCannotBeEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", iSerialTransferInDetailView.getGrounding());     //上架库位
        jsonObject.put("traceId", traceId);                                         //源跟踪号
        HttpRequest.postString(ApiServer.RfExecPaTaskByTraceID, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialTransferInDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iSerialTransferInDetailView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iSerialTransferInDetailView.cleanData();
                    }

                });
    }

}
