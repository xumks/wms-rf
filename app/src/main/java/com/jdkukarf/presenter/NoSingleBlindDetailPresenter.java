package com.jdkukarf.presenter;

import android.text.TextUtils;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AsnDetailRequestEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.entity.SkuResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.INoSingleBlindDetailView;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Jimmy on 2019/1/10.
 */

public class NoSingleBlindDetailPresenter extends BasePresenter {

    private INoSingleBlindDetailView iNoSingleBlindDetailView;

    public NoSingleBlindDetailPresenter(INoSingleBlindDetailView iNoSingleBlindDetailView) {
        this.iNoSingleBlindDetailView = iNoSingleBlindDetailView;
    }

    public void getWMSRF_RC_QuerySkuByOwner() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("ownerCode", iNoSingleBlindDetailView.getOwnerCode());// 货主编码
        jsonObject.put("skuCode", Utils.getProductCode(iNoSingleBlindDetailView.getSkuCode()));//商品编码
        jsonObject.put("workNo", Utils.getWorkCode(iNoSingleBlindDetailView.getSkuCode()));//工单号
        jsonObject.put("pageindex", "1");// 页数，从1开始

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySkuByOwner, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<SkuResponseEntity> skuResponse = JSON.parseArray(
                                JSON.parseObject(body).getString("skuResponse"), SkuResponseEntity.class);
                        if(skuResponse.size() != 0){
                            iNoSingleBlindDetailView.setSkuResponse(skuResponse.get(0));
                        }
                    }

                });

    }

    public void getWMSRF_RC_QuerySerialByAsnNoAndSerialNo(){

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iNoSingleBlindDetailView.getAsnNo());
        jsonObject.put("skuCode", Utils.getProductCode(iNoSingleBlindDetailView.getSerialNo()));
        jsonObject.put("serialNo", Utils.getSerialNum(iNoSingleBlindDetailView.getSerialNo()));
        jsonObject.put("flage", "N");
        jsonObject.put("isMix", "CheckQty");

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iNoSingleBlindDetailView.addAdapterData(
                                JSON.parseObject(JSON.parseObject(body).getString("serialDetail"),
                                        SerialDetailEntity.class));
                    }
                });
    }

    public void setWMSRF_RC_SaveAsnDetail(){

        if(TextUtils.isEmpty(iNoSingleBlindDetailView.getQtyAsnEa()) &&
                !"Y".equals(iNoSingleBlindDetailView.getSkuResponse().getIsSerial())){
            iNoSingleBlindDetailView.showMsg(R.string.PleaseEnterReceivedQuantity);
            return;
        }

        if(TextUtils.isEmpty(iNoSingleBlindDetailView.getSkuWeight()) && //非标品-平均重
                "NON_STANDARD_AVGWEIGHT".equals(iNoSingleBlindDetailView.getSkuResponse().getFormatCode())){
            iNoSingleBlindDetailView.showMsg(R.string.PleaseEnterProductWeight);
            return;
        }


        if(TextUtils.isEmpty(iNoSingleBlindDetailView.getLocCode())){
            iNoSingleBlindDetailView.showMsg(R.string.PleaseEnterReceivingLocation);
            return;
        }

        ArrayList<SerialDetailEntity> serialDetail = new ArrayList<>();
        for (Object item : iNoSingleBlindDetailView.getAdapterData()) {
            if(item instanceof SerialDetailEntity){
                if(TextUtils.isEmpty(((SerialDetailEntity) item).getOwnerCode())){
                    ((SerialDetailEntity) item).setOwnerCode(iNoSingleBlindDetailView.getOwnerCode());
                }
                ((SerialDetailEntity) item).setWeight(iNoSingleBlindDetailView.getSkuResponse().getSkuWeight());
                serialDetail.add((SerialDetailEntity) item);
            }
        }

        AsnDetailRequestEntity asnDetailRequest = new AsnDetailRequestEntity();
        asnDetailRequest.setWorkNo(iNoSingleBlindDetailView.getWorkNo());
        asnDetailRequest.setAsnNo(iNoSingleBlindDetailView.getAsnNo());//入库单号
        asnDetailRequest.setTraceId(iNoSingleBlindDetailView.getTraceId());//跟踪号
        asnDetailRequest.setLocCode(iNoSingleBlindDetailView.getLocCode());//库位
        asnDetailRequest.setUom(iNoSingleBlindDetailView.getUomCode());//包装单位编码
        if ("Y".equals(iNoSingleBlindDetailView.getSkuResponse().isSerial)) {
            asnDetailRequest.setQtyAsnEa(iNoSingleBlindDetailView.getAdapterData().size());//预收货数EA
            asnDetailRequest.setQtyRcvEa(iNoSingleBlindDetailView.getAdapterData().size());//收货数量EA
        }else {
            asnDetailRequest.setQtyAsnEa(Double.parseDouble(iNoSingleBlindDetailView.getQtyAsnEa()));//预收货数EA
            asnDetailRequest.setQtyRcvEa(Double.parseDouble(iNoSingleBlindDetailView.getQtyRcvEa()));//收货数量EA
        }
        try {
            asnDetailRequest.setRcvWeight(Double.parseDouble(iNoSingleBlindDetailView.getRcvWeight()));//预收重量
        }catch (Exception e){
            iNoSingleBlindDetailView.showMsg(R.string.InvalidReceivedWeight);
            return;
        }
        if(TextUtils.isEmpty(iNoSingleBlindDetailView.getSkuWeight())){
            asnDetailRequest.setSkuWeight(iNoSingleBlindDetailView.getSkuResponse().getSkuWeight());//商品重量
        }else {
            try {
                asnDetailRequest.setSkuWeight(Double.parseDouble(iNoSingleBlindDetailView.getSkuWeight()));//商品重量
            }catch (Exception e){
                iNoSingleBlindDetailView.showMsg(R.string.InvalidProductWeight);
                return;
            }
        }
        asnDetailRequest.setSkuResponse(iNoSingleBlindDetailView.getSkuResponse());
        asnDetailRequest.setSerialDetail(serialDetail);
        asnDetailRequest.setLotAtt05(iNoSingleBlindDetailView.getLotAtt05());//番号
        asnDetailRequest.setLotAtt06(iNoSingleBlindDetailView.getLotAtt06());//批号

        HttpRequest.postString(ApiServer.WMSRF_RC_SaveAsnDetail,
                JSONObject.parseObject(JSONObject.toJSON(asnDetailRequest).toString().trim()))
                .subscribe(new BaseObserver<String>(iNoSingleBlindDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iNoSingleBlindDetailView.showMsg(R.string.ReceiveSuccess);
                        iNoSingleBlindDetailView.cleanViewData();
                    }
                });
    }

    public void getWMSRF_RC_UpDateAsnHeard(){

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iNoSingleBlindDetailView.getAsnNo());

        HttpRequest.postString(ApiServer.WMSRF_RC_UpDateAsnHeard, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iNoSingleBlindDetailView.noSingleBlindSuccessfully();
                    }
                });
    }
}
