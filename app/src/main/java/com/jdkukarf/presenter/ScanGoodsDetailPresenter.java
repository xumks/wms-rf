package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AsnResponseEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IScanGoodsDetailView;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by Jimmy on 2019/1/9.
 */

public class ScanGoodsDetailPresenter extends BasePresenter {

    private IScanGoodsDetailView iScanGoodsDetailView;

    public ScanGoodsDetailPresenter(IScanGoodsDetailView iScanGoodsDetailView) {
        this.iScanGoodsDetailView = iScanGoodsDetailView;
    }

    public void getWMSRF_RC_QuerySerialByAsnNoAndSerialNo() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iScanGoodsDetailView.getAsnResponse().getAsnNo());
        jsonObject.put("skuCode", Utils.getProductCode(iScanGoodsDetailView.getSerialNo()));
        jsonObject.put("serialNo", Utils.getSerialNum(iScanGoodsDetailView.getSerialNo()));
        jsonObject.put("flage", "N");
        jsonObject.put("isMix", "CheckQty");

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iScanGoodsDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iScanGoodsDetailView.addAdapterData(
                                JSON.parseObject(JSON.parseObject(body).getString("serialDetail"),
                                        SerialDetailEntity.class));
                    }
                });
    }

    public void setWMSRF_RC_SaveAsnDetailByTraceID() {

        if (TextUtils.isEmpty(iScanGoodsDetailView.getToLoc())) {
            iScanGoodsDetailView.showMsg(R.string.PleaseEnterReceivingLocation);
            return;
        }

        ArrayList<SerialDetailEntity> serialDetail = new ArrayList<>();
        for (Object item : iScanGoodsDetailView.getAdapterData()) {
            if (item instanceof SerialDetailEntity) {
                if (TextUtils.isEmpty(((SerialDetailEntity) item).getOwnerCode())) {
                    ((SerialDetailEntity) item).setOwnerCode(iScanGoodsDetailView.getAsnResponse().getOwnerCode());
                }
                ((SerialDetailEntity) item).setRcvLineNo(iScanGoodsDetailView.getAsnResponse().getLineNo());
                ((SerialDetailEntity) item).setWeight(iScanGoodsDetailView.getAsnResponse().getPlanWeight());
                serialDetail.add((SerialDetailEntity) item);
            }
        }

        iScanGoodsDetailView.getAsnResponse().setSerialDetail(serialDetail);//序列号列表
        iScanGoodsDetailView.getAsnResponse().setPlanWeight(iScanGoodsDetailView.getPlanWeight());//预收重量
        if ("Y".equals(iScanGoodsDetailView.getAsnResponse().isSerial)) {
            iScanGoodsDetailView.getAsnResponse().setCurrentQtyRcvEa(iScanGoodsDetailView.getAdapterData().size());//现收数
        } else {
            iScanGoodsDetailView.getAsnResponse().setCurrentQtyRcvEa(iScanGoodsDetailView.getQtyRcvEa());//现收数
        }
        iScanGoodsDetailView.getAsnResponse().setToLoc(iScanGoodsDetailView.getToLoc());//收货库位
        iScanGoodsDetailView.getAsnResponse().setToId(iScanGoodsDetailView.getToId());//收货跟踪号
        iScanGoodsDetailView.getAsnResponse().setLotAtt05(iScanGoodsDetailView.getLotAtt05());//番号
        iScanGoodsDetailView.getAsnResponse().setLotAtt06(iScanGoodsDetailView.getLotAtt06());//批号

        HttpRequest.postString(ApiServer.WMSRF_RC_SaveAsnDetailByTraceID,
                JSONObject.parseObject(JSONObject.toJSON(iScanGoodsDetailView.getAsnResponse()).toString().trim()))
                .subscribe(new BaseObserver<String>(iScanGoodsDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        if ("Y".equals(iScanGoodsDetailView.getAsnResponse().getIsSerial())) {
                            iScanGoodsDetailView.scanGoodsSuccessfully();
                        } else {
                            if (iScanGoodsDetailView.getQtyRcvEa() != iScanGoodsDetailView.getAsnResponse().getQtyPlanEa()) {
                                iScanGoodsDetailView.updateView();
                            } else {
                                iScanGoodsDetailView.scanGoodsSuccessfully();
                            }
                        }
                    }
                });
    }


    public void getWMSRF_RC_QueryAsnDetailByTraceIDOrSku() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iScanGoodsDetailView.getAsnResponse().getAsnNo());
        jsonObject.put("skuCode", Utils.getProductCode(iScanGoodsDetailView.getAsnResponse().getSkuCode()));
        jsonObject.put("asnLineNo", Utils.getProductCode(iScanGoodsDetailView.getAsnResponse().getAsnLineNo()));
        jsonObject.put("funType", "2");

        HttpRequest.postString(ApiServer.WMSRF_RC_QueryAsnDetailByTraceIDOrSku, jsonObject)
                .subscribe(new BaseObserver<String>(iScanGoodsDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<AsnResponseEntity> asnResponse = JSON.parseArray(
                                JSON.parseObject(body).getString("asnResponse"), AsnResponseEntity.class);
                        if (null == asnResponse || asnResponse.size() == 0) {
                            iScanGoodsDetailView.scanGoodsSuccessfully();
                        } else {
                            iScanGoodsDetailView.initDataView(asnResponse.get(0));
                        }
                    }
                });

    }
}
