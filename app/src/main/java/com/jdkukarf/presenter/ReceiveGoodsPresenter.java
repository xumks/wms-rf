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

public class ReceiveGoodsPresenter extends BasePresenter {

    private IReceiveGoodsView iReceiveGoodsView;
    private ReceiveGoodEntity entity;

    public ReceiveGoodsPresenter(IReceiveGoodsView iReceiveGoodsView) {
        this.iReceiveGoodsView = iReceiveGoodsView;
        entity = new ReceiveGoodEntity();
    }

    public ReceiveGoodEntity getEntity() {
        return entity;
    }

    /**
     * 通过送货单查询出库单号
     */
    public void queryWarehouseBill(final int code, boolean isReceive, boolean isWarehouse ) {
        // 非空检查
        if (TextUtils.isEmpty(iReceiveGoodsView.getReceiveBill()) && isReceive) {
            iReceiveGoodsView.showMsg(R.string.DeliveryNoteNotEmpty);
            return;
        }
        if (TextUtils.isEmpty(iReceiveGoodsView.getWarehouseBill()) && isWarehouse) {
            iReceiveGoodsView.showMsg(R.string.WarehouseReceiptNotEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        if (isReceive) {
            jsonObject.put("logisticNo", iReceiveGoodsView.getReceiveBill());//送货单号
            jsonObject.put("asnNo", "");//入库单
        } else {
            jsonObject.put("logisticNo", "");//送货单号
            jsonObject.put("asnNo", iReceiveGoodsView.getWarehouseBill());//入库单
        }
        jsonObject.put("status ", "00");               //过滤状态，固定00
        HttpRequest.postString(ApiServer.WMSRF_RC_QueryAsnHeaderByLogisticNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iReceiveGoodsView.setWarehouseBill(
                                JSON.parseObject(body).getJSONObject("asnHeardResponse").getString("asnNo"));
                        if (code != 400) {
                            startActivity(code);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iReceiveGoodsView.setWarehouseBill("");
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
                        entity.setAsnNo(wareHouseBill);
                        entity.setTraceId(traceId);
                        entity.setIsScanPallet(isScanPallet);
                        iReceiveGoodsView.startActivity(code);
                    }

                });

    }

}
