package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.entity.SkuDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ILoadingGoodsDetailView;

import java.util.ArrayList;

/**
 * Created by Jimmy on 2019/4/19.
 */

public class LoadingGoodsDetailPresenter extends BasePresenter {

    private ILoadingGoodsDetailView iLoadingGoodsDetailView;
    private boolean addFlag = true;

    public LoadingGoodsDetailPresenter(ILoadingGoodsDetailView iLoadingGoodsDetailView) {
        this.iLoadingGoodsDetailView = iLoadingGoodsDetailView;
    }

    public void getRfScanSerialByLoad() {
        if (TextUtils.isEmpty(Utils.getSerialNum(iLoadingGoodsDetailView.getSerialNo()))) {
            iLoadingGoodsDetailView.showMsg(R.string.ScanOrInputSerialNumberError);
            iLoadingGoodsDetailView.playErrorSoundPool();
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("ldNo", iLoadingGoodsDetailView.getLdNo()); //装车号
        jsonObject.put("qty", iLoadingGoodsDetailView.getQty()); //装车数
        jsonObject.put("qrCode", iLoadingGoodsDetailView.getSerialNo()); //二维码
        jsonObject.put("logisticNo", iLoadingGoodsDetailView.getLogisticNo()); //装载号
        boolean isEqual = TextUtils.equals(iLoadingGoodsDetailView.getSerialNo(), Utils.getProductCode(iLoadingGoodsDetailView.getSerialNo())); //是否一维码
        jsonObject.put("skuCode", isEqual ? "" : Utils.getProductCode(iLoadingGoodsDetailView.getSerialNo())); //商品
        jsonObject.put("serialNo", Utils.getSerialNum(iLoadingGoodsDetailView.getSerialNo())); //序列号。
        jsonObject.put("modelNo", isEqual ? "" : Utils.getModelNo(iLoadingGoodsDetailView.getSerialNo())); //番号

        // 仅记录扫描错误日志用,写死得原因在于,扫描得时候除了输入出库单号得情况下能拿到出库单类型,其它情况下取不到,此处设置个默认值
        jsonObject.put("orderType", "AI");
        HttpRequest.postString(ApiServer.rfScanSerialByLoad, jsonObject)
                .subscribe(new BaseObserver<String>(iLoadingGoodsDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        SerialDetailEntity serialDetailEntity = JSON.parseObject(JSON.parseObject(body).getString("serialDetail"), SerialDetailEntity.class);
                        if (serialDetailEntity == null) {
                            addFlag = !addFlag;
                            // 非序列号管理
                            iLoadingGoodsDetailView.enableQty();
                            iLoadingGoodsDetailView.setQty(Utils.getGoodsQuantity(iLoadingGoodsDetailView.getSerialNo()).intValue());
                            if (Integer.valueOf(iLoadingGoodsDetailView.getQty()) <= 0) {
                                iLoadingGoodsDetailView.setQty(1);
                            }
                            boolean qtyIsEnable = iLoadingGoodsDetailView.getQtyIsEnable();
                            if (addFlag && qtyIsEnable) {
                                SkuDetailEntity skuDetailEntity = JSON.parseObject(JSON.parseObject(body).getString("skuDetails"), SkuDetailEntity.class);
                                skuDetailEntity.setSerial(false);
                                iLoadingGoodsDetailView.addAdapterData(skuDetailEntity);

                                iLoadingGoodsDetailView.disableQty();
                            }
                            return;
                        }

                        serialDetailEntity.setSerial(true);
                        iLoadingGoodsDetailView.addAdapterData(serialDetailEntity);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iLoadingGoodsDetailView.playErrorSoundPool();
                    }

                });
    }

    public void getRfReceiveByLoad() {
        if (iLoadingGoodsDetailView.getAdapterData().size() == 0) {
            iLoadingGoodsDetailView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            iLoadingGoodsDetailView.playErrorSoundPool();
            return;
        }

        if (TextUtils.isEmpty(iLoadingGoodsDetailView.getLocCode())) {
            iLoadingGoodsDetailView.showMsg(R.string.ScanOrEnterTemporaryStorageLocation);
            iLoadingGoodsDetailView.playErrorSoundPool();
            return;
        }

        JSONArray serialDetails = new JSONArray();
        JSONArray skuDetails = new JSONArray();

        JSONArray jsonArray = new JSONArray();
        for (Object item : iLoadingGoodsDetailView.getAdapterData()) {
            jsonArray.add(item);
            JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(item));

            if (jsonObject.getBoolean("isSerial")) {
                serialDetails.add(item);
            } else {
                skuDetails.add(item);
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iLoadingGoodsDetailView.getLogisticNo()); //装载号
        jsonObject.put("locCode", iLoadingGoodsDetailView.getLocCode()); //暂存库位
        jsonObject.put("serialDetails", serialDetails);//序列号
        jsonObject.put("skuDetails", skuDetails);//非序列号
        jsonObject.put("ldNo", iLoadingGoodsDetailView.getLdNo());//装车号

        HttpRequest.postString(ApiServer.rfReceiveByLoad, jsonObject)
                .subscribe(new BaseObserver<String>(iLoadingGoodsDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iLoadingGoodsDetailView.showMsg(R.string.LoadReceiptSuccess);
                        iLoadingGoodsDetailView.finish();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iLoadingGoodsDetailView.playErrorSoundPool();
                    }
                });
    }
}
