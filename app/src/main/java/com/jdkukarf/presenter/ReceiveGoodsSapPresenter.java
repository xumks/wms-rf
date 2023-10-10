package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.ReceiveGoodEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IReceiveGoodsView;

/**
 * Created by 89005386 on 2019/1/2.
 */

public class ReceiveGoodsSapPresenter extends BasePresenter {

    private IReceiveGoodsView iReceiveGoodsView;
    private ReceiveGoodEntity entity;

    public ReceiveGoodsSapPresenter(IReceiveGoodsView iReceiveGoodsView) {
        this.iReceiveGoodsView = iReceiveGoodsView;
        entity = new ReceiveGoodEntity();
    }

    public ReceiveGoodEntity getEntity() {
        return entity;
    }

    /**
     * 通过送货单查询出库单号
     */
    public void queryWarehouseBill(final int code, boolean isReceive, boolean isWarehouse) {
        // 非空检查
        if (TextUtils.isEmpty(iReceiveGoodsView.getReceiveBill()) && isReceive) {
            iReceiveGoodsView.showMsg(R.string.DeliveryNoteNotEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        if (isReceive) {
            jsonObject.put("logisticNo", iReceiveGoodsView.getReceiveBill());//送货单号
        } else {
            jsonObject.put("logisticNo", "");//送货单号
        }
        HttpRequest.postString(ApiServer.RfReceiveDeliveryQuery, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iReceiveGoodsView.setWarehouseBill(JSON.parseObject(body).getString("asnNo"));
                        if (code != 400) {
                            startActivity(code);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        if (!TextUtils.isEmpty(t.getIsPull()) && TextUtils.equals("Y",t.getIsPull())) {
                            iReceiveGoodsView.showMsg(R.string.PleaseGetOrder);
                            iReceiveGoodsView.setGetReceiveBill(true);
                        }
                        iReceiveGoodsView.setWarehouseBill("");
                        iReceiveGoodsView.requestFocus();
                    }
                });
    }

    /**
     * 获取订单
     */
    public void getRfReceiveDeliveryNoteGetLogisticNo(final int code) {

        if (TextUtils.isEmpty(iReceiveGoodsView.getReceiveBill())) {
            iReceiveGoodsView.showMsg(R.string.DeliveryNoteNotEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iReceiveGoodsView.getReceiveBill());

        HttpRequest.postString(ApiServer.RfReceiveDeliveryNoteGetLogisticNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iReceiveGoodsView.setWarehouseBill(
                                JSON.parseObject(body).getString("asnNo"));
                        startActivity(code);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });

    }

    /**
     * 跳转至序列号收集页面
     */
    public void startActivity(final int code) {
        JSONObject jsonObject = new JSONObject();
        HttpRequest.postString(ApiServer.WMSRF_RC_CreateTraceIdByAsnNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        String traceId = jsonObject.getString("traceId");//跟踪单号
                        String isScanPallet = jsonObject.getString("isScanPallet");//是否扫描托盘码
                        String wareHouseBill = iReceiveGoodsView.getWarehouseBill();//入库单号
                        String receiveBill = iReceiveGoodsView.getReceiveBill();//送货单号
                        entity.setAsnNo(wareHouseBill);
                        entity.setTraceId(traceId);
                        entity.setIsScanPallet(isScanPallet);
                        entity.setReceiptNo(receiveBill);
                        iReceiveGoodsView.startActivity(code);
                    }

                });

    }

}
