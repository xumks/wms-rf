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

/**
 * Created by 89005386 on 2019/1/7.
 */

public class SerialBlindReceiptDetailPresent extends BasePresenter {

    private ISerialBlindReceiptDetailView iSerialBlindReceiptDetailView;
    private String traceId;                 //源跟踪号

    public SerialBlindReceiptDetailPresent(ISerialBlindReceiptDetailView iSerialBlindReceiptDetailView) {
        this.iSerialBlindReceiptDetailView = iSerialBlindReceiptDetailView;
    }

    //扫描序列号带出货主信息并且将数据添加至适配器
    public void getWMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(iSerialBlindReceiptDetailView.getSerialNumber()));                                                     //序列号
        jsonObject.put("workNo", Utils.getWorkCode(iSerialBlindReceiptDetailView.getSerialNumber()));                                                        //工单号
        HttpRequest.postString(ApiServer.WMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialBlindReceiptDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {

                        SerialDetailEntity  serialDetailEntity = JSON.parseObject(body,SerialDetailEntity.class);

                        if(!"MES".equals(serialDetailEntity.getSourceSystem())){
                            iSerialBlindReceiptDetailView.addAdapterData(serialDetailEntity);
                        }else{
                            if(TextUtils.isEmpty(serialDetailEntity.getPurchaseOrder())){
                                iSerialBlindReceiptDetailView.showMsg(R.string.SerialNumberUsageMessage);
                            }else{
                                iSerialBlindReceiptDetailView.showMsg(R.string.SerialNumberUsageMessage2);
                            }
                            iSerialBlindReceiptDetailView.playErrorSoundPool();
                            return;
                        }


                    }

                });
    }

    //确认接口
    public void comfire() {
        if (iSerialBlindReceiptDetailView.getAdapterData().size() == 0) {
            iSerialBlindReceiptDetailView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("floor", iSerialBlindReceiptDetailView.getFloor());//上架区域
        jsonObject.put("serialsDetails", iSerialBlindReceiptDetailView.getAdapterData());//序列号集合
        HttpRequest.postString(ApiServer.WMSRF_RC_RecevingBySerials, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialBlindReceiptDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        traceId = jsonObject.getString("traceId");                 //源跟踪号
                        iSerialBlindReceiptDetailView.setLocation(jsonObject.getString("locCode"));//推荐库位
                        iSerialBlindReceiptDetailView.showMsg(R.string.SubmissionSuccessful);
                        iSerialBlindReceiptDetailView.setViewEnabled(false);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iSerialBlindReceiptDetailView.playErrorSoundPool();
                    }
                });

    }

    //上架确认
    public void putawayConfirm() {
        if (TextUtils.isEmpty(iSerialBlindReceiptDetailView.getGrounding())) {
            iSerialBlindReceiptDetailView.showMsg(R.string.ShelfLocationCannotBeEmpty);
            return;
        }
        if (TextUtils.isEmpty(traceId)) {
            iSerialBlindReceiptDetailView.showMsg(R.string.SourceTrackingNumberCannotBeEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", iSerialBlindReceiptDetailView.getGrounding());     //上架库位
        jsonObject.put("traceId", traceId);                                         //源跟踪号
        HttpRequest.postString(ApiServer.RfExecPaTaskByTraceID, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialBlindReceiptDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iSerialBlindReceiptDetailView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iSerialBlindReceiptDetailView.cleanData();
                    }

                });
    }

}
