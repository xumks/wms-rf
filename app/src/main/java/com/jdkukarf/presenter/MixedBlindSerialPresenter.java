package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IMixedBlindSerialView;


/**
 * Created by Jimmy on 2019/1/21.
 */

public class MixedBlindSerialPresenter extends BasePresenter {

    private IMixedBlindSerialView iMixedBlindSerialAddView;

    public MixedBlindSerialPresenter(IMixedBlindSerialView iMixedBlindSerialAddView) {
        this.iMixedBlindSerialAddView = iMixedBlindSerialAddView;
    }

    public void getWMSRF_RC_QuerySerialByAsnNoAndSerialNo() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iMixedBlindSerialAddView.getAsnNo());
        jsonObject.put("skuCode", Utils.getProductCode(iMixedBlindSerialAddView.getSerialNo()));
        jsonObject.put("serialNo", Utils.getSerialNum(iMixedBlindSerialAddView.getSerialNo()));
        if("serialDelete".equals(iMixedBlindSerialAddView.getSerialStatus())){
            jsonObject.put("flage", "Y");
        }else {
            jsonObject.put("flage", "N");
            jsonObject.put("isMix", "Y");
        }

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindSerialAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        SerialDetailEntity entity = JSON.parseObject(JSON.parseObject(body).getString("serialDetail"),
                                SerialDetailEntity.class);
                        if (TextUtils.equals("sap",iMixedBlindSerialAddView.getType()) && TextUtils.equals("U9",entity.getSourceSystem())){
                            iMixedBlindSerialAddView.showMsg(R.string.PleaseScanTheMESSerialNumber);
                            return;
                        }
                        if (TextUtils.equals("noSap",iMixedBlindSerialAddView.getType())
                                && TextUtils.equals("MES",entity.getSourceSystem())
                                && (TextUtils.equals("1010",entity.getOwnerCode()) ||TextUtils.equals("1011",entity.getOwnerCode()) ||TextUtils.equals("1000",entity.getOwnerCode()))){
                            iMixedBlindSerialAddView.showMsg(R.string.PleaseScanU9SerialNumber);
                            return;
                        }
                        iMixedBlindSerialAddView.addAdapterData(entity);
                    }
                });
    }

    public void getRfCreateSerialByAsnNoAndSerialNo() {

        if (iMixedBlindSerialAddView.getAdapterData().size() == 0) {
            iMixedBlindSerialAddView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            return;
        }

        JSONArray jsonArray = new JSONArray();
        for (Object item : iMixedBlindSerialAddView.getAdapterData()) {
            jsonArray.add(item);
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iMixedBlindSerialAddView.getAsnNo());//单号
        jsonObject.put("traceId", iMixedBlindSerialAddView.getTraceId());//跟踪号
        jsonObject.put("serialNos", jsonArray);//序列号
        jsonObject.put("flage", "Y");//固定"Y"

        HttpRequest.postString(ApiServer.RfCreateSerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindSerialAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindSerialAddView.cleanViewSelectTraceId(JSON.parseObject(body).getString("traceId"));
                        iMixedBlindSerialAddView.showMsg(R.string.AddSuccess);
                    }
                });
    }

    public void getRfAddSerialByAsnNoAndSerialNo() {

        if (iMixedBlindSerialAddView.getAdapterData().size() == 0) {
            iMixedBlindSerialAddView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            return;
        }

        JSONArray jsonArray = new JSONArray();
        for (Object item : iMixedBlindSerialAddView.getAdapterData()) {
            jsonArray.add(item);
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iMixedBlindSerialAddView.getAsnNo());//单号
        jsonObject.put("traceId", iMixedBlindSerialAddView.getTraceId());//跟踪号
        jsonObject.put("serialNos", jsonArray);//序列号

        HttpRequest.postString(ApiServer.RfAddSerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindSerialAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindSerialAddView.showMsg(R.string.AddSerialNumberSuccess);
                        iMixedBlindSerialAddView.cleanViewSelectTraceId(null);
                    }
                });
    }

    public void getRfRemoveSerialByAsnNoAndSerialNo() {

        if (iMixedBlindSerialAddView.getAdapterData().size() == 0) {
            iMixedBlindSerialAddView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            return;
        }

        JSONArray jsonArray = new JSONArray();
        for (Object item : iMixedBlindSerialAddView.getAdapterData()) {
            if(item instanceof SerialDetailEntity){
                jsonArray.add(((SerialDetailEntity) item).getSerialNo());
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iMixedBlindSerialAddView.getAsnNo());//单号
        jsonObject.put("serialNos", jsonArray);//序列号

        HttpRequest.postString(ApiServer.RfRemoveSerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindSerialAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindSerialAddView.showMsg(R.string.DeleteSerialNumberProductSuccess);
                        iMixedBlindSerialAddView.cleanViewSelectTraceId(null);
                    }
                });
    }

    public void getRfReceiveByAsnNo() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iMixedBlindSerialAddView.getAsnNo());//单号
        jsonObject.put("locCode", "");//上架库位

        HttpRequest.postString(ApiServer.rfReceiveByAsnNo, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindSerialAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindSerialAddView.startMixedBlindHome();
                    }
                });
    }

    public void getWMSRF_RC_QuerytraceIdByAsnNoAndSerialNo() {

        if(TextUtils.isEmpty(iMixedBlindSerialAddView.getPallet())){
            iMixedBlindSerialAddView.showMsg(R.string.TrayRecognitionEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iMixedBlindSerialAddView.getAsnNo());//入库单号
        jsonObject.put("serialNo",Utils.getSerialNum(iMixedBlindSerialAddView.getPallet()));//识别托盘
        HttpRequest.postString(ApiServer.WMSRF_RC_QuerytraceIdByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindSerialAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        SerialDetailEntity serialDetail = JSON.parseObject(JSON.parseObject(body).getString("serialDetail"),
                                SerialDetailEntity.class);
                        if(serialDetail != null){
                            iMixedBlindSerialAddView.setTraceId(serialDetail.getTraceId());
                        }
                    }
                });

    }
}
