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
import com.jdkukarf.view.ISerialSapBlindReceiptDetailView;

/**
 * Created by 89005386 on 2019/1/7.
 */

public class SerialSapBlindReceiptDetailPresent extends BasePresenter {

    private ISerialSapBlindReceiptDetailView iSerialSapBlindReceiptDetailView;
    private String traceId;                 //源跟踪号

    public SerialSapBlindReceiptDetailPresent(ISerialSapBlindReceiptDetailView iSerialBlindReceiptDetailView) {
        this.iSerialSapBlindReceiptDetailView = iSerialBlindReceiptDetailView;
    }

    //扫描序列号带出货主信息并且将数据添加至适配器
    public void getWMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo(String serialNum) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(serialNum)); //序列号
        jsonObject.put("workNo", Utils.getWorkCode(serialNum));    //工单号
        jsonObject.put("qrCode", serialNum);    //扫描的条码
        jsonObject.put("orderType", iSerialSapBlindReceiptDetailView.getOrderType());

        if (!TextUtils.isEmpty(Utils.getWorkCode(serialNum)) && !TextUtils.isEmpty(Utils.getSerialNum(serialNum))) {
            if (!Utils.getSerialNum(serialNum).contains(Utils.getWorkCode(serialNum))) {
                iSerialSapBlindReceiptDetailView.showMsg("序列号和工单号不匹配，请重新扫描");
                return;
            }
        }

        HttpRequest.postString(ApiServer.WMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialSapBlindReceiptDetailView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject resultJsonObject = JSON.parseObject(body);
                        if ("MES".equals(resultJsonObject.getString("sourceSystem"))) {
                            // 使用SAP完工入库情况
                            if (TextUtils.isEmpty(resultJsonObject.getString("purchaseOrder"))) {
                                if (!"MISAP".equals(iSerialSapBlindReceiptDetailView.getOrderType())) {
                                    iSerialSapBlindReceiptDetailView.showMsg(R.string.SerialNumberUsageMessage);
                                    iSerialSapBlindReceiptDetailView.playErrorSoundPool();
                                    return;
                                }
                            } else {
                                if (resultJsonObject.getString("facCode").equals(resultJsonObject.getString("ownerCode"))) {
                                    if (!"MIPI_NM_RJ".equals(iSerialSapBlindReceiptDetailView.getOrderType())) {
                                        iSerialSapBlindReceiptDetailView.showMsg(R.string.SerialNumberUsageMessage3);
                                        iSerialSapBlindReceiptDetailView.playErrorSoundPool();
                                        return;
                                    }
                                } else {
                                    if (!"MIPI".equals(iSerialSapBlindReceiptDetailView.getOrderType())) {
                                        iSerialSapBlindReceiptDetailView.showMsg(R.string.SerialNumberUsageMessage4);
                                        iSerialSapBlindReceiptDetailView.playErrorSoundPool();
                                        return;
                                    }
                                }
                            }

                            iSerialSapBlindReceiptDetailView.addAdapterData(resultJsonObject.getString("ownerCode"), resultJsonObject.getString("ownerName"), serialNum);
                        } else {
                            iSerialSapBlindReceiptDetailView.showMsg(R.string.SerialNumberUsageMessage5);
                            iSerialSapBlindReceiptDetailView.playErrorSoundPool();
                            return;
                        }
                    }
                });
    }

    //确认接口
    public void comfire() {
        if (iSerialSapBlindReceiptDetailView.getAdapterData().size() == 0) {
            iSerialSapBlindReceiptDetailView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("floor", iSerialSapBlindReceiptDetailView.getFloor());//上架区域
        jsonObject.put("serialsDetails", iSerialSapBlindReceiptDetailView.getAdapterData());//序列号集合
        jsonObject.put("orderType", iSerialSapBlindReceiptDetailView.getOrderType());
        HttpRequest.postString(ApiServer.WMSRF_RC_SAP_RecevingBySerials, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialSapBlindReceiptDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        traceId = jsonObject.getString("traceId");                 //源跟踪号
                        iSerialSapBlindReceiptDetailView.setLocation(jsonObject.getString("locCode"));//推荐库位
                        iSerialSapBlindReceiptDetailView.showMsg(R.string.SubmissionSuccessful);
                        iSerialSapBlindReceiptDetailView.setViewEnabled(false);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iSerialSapBlindReceiptDetailView.playErrorSoundPool();
                    }
                });

    }

    //上架确认
    public void putawayConfirm() {
        if (TextUtils.isEmpty(iSerialSapBlindReceiptDetailView.getGrounding())) {
            iSerialSapBlindReceiptDetailView.showMsg(R.string.ShelfLocationCannotBeEmpty);
            return;
        }
        if (TextUtils.isEmpty(traceId)) {
            iSerialSapBlindReceiptDetailView.showMsg(R.string.SourceTrackingNumberCannotBeEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", iSerialSapBlindReceiptDetailView.getGrounding());     //上架库位
        jsonObject.put("traceId", traceId);                                         //源跟踪号
//        jsonObject.put("orderType", "MISAP");
        HttpRequest.postString(ApiServer.RfExecPaTaskByTraceID, jsonObject)
                .subscribe(new BaseObserver<String>(iSerialSapBlindReceiptDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iSerialSapBlindReceiptDetailView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iSerialSapBlindReceiptDetailView.cleanData();
                    }

                });
    }

}
