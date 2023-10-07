package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IMixedBlindGoodsView;

/**
 * Created by Jimmy on 2019/1/21.
 */

public class MixedBlindGoodsPresenter extends BasePresenter {
    
    private IMixedBlindGoodsView iMixedBlindGoodsView;

    public MixedBlindGoodsPresenter(IMixedBlindGoodsView iMixedBlindGoodsAddView) {
        this.iMixedBlindGoodsView = iMixedBlindGoodsAddView;
    }

    public void getDeleteAsnDetail() {

        if(TextUtils.isEmpty(iMixedBlindGoodsView.getSkuCode())){
            iMixedBlindGoodsView.showMsg(R.string.ScanOrEnterProductCode);
            return;
        }

        if(TextUtils.isEmpty(iMixedBlindGoodsView.getQtyAsnEa())){
            iMixedBlindGoodsView.showMsg(R.string.EnterQuantity);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iMixedBlindGoodsView.getAsnNo());//单号
        jsonObject.put("ownerCode", iMixedBlindGoodsView.getOwnerCode());// 货主编码
        jsonObject.put("skuCode", iMixedBlindGoodsView.getSkuCode());// 商品编码
        jsonObject.put("qtyAsnEa", iMixedBlindGoodsView.getQtyAsnEa());// 收货数量
        jsonObject.put("TraceId", iMixedBlindGoodsView.getTraceId());// 跟踪号

        HttpRequest.postString(ApiServer.deleteAsnDetail, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindGoodsView.cleanViewSelectTraceId(JSON.parseObject(body).getString("traceId"));
                        iMixedBlindGoodsView.showMsg(R.string.DeleteSuccess);
                    }
                });
    }

    public void getSaveAsnDetail() {

        if(TextUtils.isEmpty(iMixedBlindGoodsView.getSkuCode())){
            iMixedBlindGoodsView.showMsg(R.string.ScanOrEnterProductCode);
            return;
        }

        if(TextUtils.isEmpty(iMixedBlindGoodsView.getTraceId()) && "serial".equals(iMixedBlindGoodsView.getStatus())){
            iMixedBlindGoodsView.showMsg(R.string.ScanOrEnterPalletNumber);
            return;
        }

        if(TextUtils.isEmpty(iMixedBlindGoodsView.getQtyAsnEa())){
            iMixedBlindGoodsView.showMsg(R.string.EnterQuantity);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iMixedBlindGoodsView.getAsnNo());//单号
        jsonObject.put("ownerCode", iMixedBlindGoodsView.getOwnerCode());// 货主编码
        jsonObject.put("skuCode", iMixedBlindGoodsView.getSkuCode());// 商品编码
        jsonObject.put("qtyAsnEa", iMixedBlindGoodsView.getQtyAsnEa());// 收货数量
        jsonObject.put("supplierCode", iMixedBlindGoodsView.getSupplierCode());// 供应商
        jsonObject.put("carrierCode", iMixedBlindGoodsView.getCarrierCode());// 承运商
        jsonObject.put("TraceId", iMixedBlindGoodsView.getTraceId());// 跟踪号
        jsonObject.put("modelNo", iMixedBlindGoodsView.getModelNo());// 番号

        HttpRequest.postString(ApiServer.SaveAsnDetail, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindGoodsView.cleanViewSelectTraceId(JSON.parseObject(body).getString("traceId"));
                        iMixedBlindGoodsView.showMsg(R.string.AddSuccess);
                        iMixedBlindGoodsView.setModelNo(null);
                    }
                });
    }

    public void getRfReceiveByAsnNo() {

        if(TextUtils.isEmpty(iMixedBlindGoodsView.getLocCode())){
            iMixedBlindGoodsView.showMsg(R.string.ScanOrEnterShelfLocation);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iMixedBlindGoodsView.getAsnNo());//单号
        jsonObject.put("locCode", iMixedBlindGoodsView.getLocCode());//上架库位

        HttpRequest.postString(ApiServer.rfReceiveByAsnNo, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindGoodsView.setModelNo(null);
                        iMixedBlindGoodsView.startMixedBlindHome();
                    }
                });
    }

}
