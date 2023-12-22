package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.RfScanBlindShipsEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IDeliverSapBlindDetailView;

/**
 * Created by Jimmy on 2019/4/2.
 */

public class DeliverSapBlindDetailPresenter extends BasePresenter {

    private IDeliverSapBlindDetailView iDeliverSapBlindDetailView;

    public DeliverSapBlindDetailPresenter(IDeliverSapBlindDetailView iDeliverBlindDetailView) {
        this.iDeliverSapBlindDetailView = iDeliverBlindDetailView;
    }

    public void getRfScanBlindShips() {

        JSONObject jsonObject = JSONObject.parseObject(iDeliverSapBlindDetailView.getHearderRequest());
        jsonObject.put("serialNo", Utils.getSerialNum(iDeliverSapBlindDetailView.getSerialNunber())); //序列号
        boolean isEqual = TextUtils.equals(iDeliverSapBlindDetailView.getSerialNunber(),Utils.getProductCode(iDeliverSapBlindDetailView.getSerialNunber()));
        jsonObject.put("skuCode", isEqual?"":Utils.getProductCode(iDeliverSapBlindDetailView.getSerialNunber())); //商品
        jsonObject.put("workNo",Utils.getWorkCode(iDeliverSapBlindDetailView.getSerialNunber()));


        /**
         * 12月26日新增需求需要增加的字段
         * soType; //订单类型
         * def1; //调入仓库
         * def3; //调入货主
         * vehicleNo; //车排号
         * defCombobox1; //单据类型
         * defCombobox2; //部门
         * defCombobox3; //项目
         * logisticNo; //物流单号
         * */
        jsonObject.put("LogisticNo", iDeliverSapBlindDetailView.getLogisticNo()); //物流单号
        HttpRequest.postString(ApiServer.RfScanSapBlindShips, jsonObject)
                .subscribe(new BaseObserver<String>(iDeliverSapBlindDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        RfScanBlindShipsEntity entity = JSON.parseObject(body, RfScanBlindShipsEntity.class);
                        if (TextUtils.equals("U9",entity.getSourceSystem())){
                            iDeliverSapBlindDetailView.showMsg(R.string.PleaseScanTheMESSerialNumber);
                            iDeliverSapBlindDetailView.playErrorSoundPool();
                            return;
                        }
                        iDeliverSapBlindDetailView.addAdapterData(entity);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDeliverSapBlindDetailView.playErrorSoundPool();
                    }
                });
    }

    public void getRfBlindShips() {

        if (iDeliverSapBlindDetailView.getAdapterData().size() == 0) {
            iDeliverSapBlindDetailView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            iDeliverSapBlindDetailView.playErrorSoundPool();
            return;
        }

        JSONArray jsonArray = new JSONArray();
        for (Object item : iDeliverSapBlindDetailView.getAdapterData()) {
            jsonArray.add(item);
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("hearderRequest", JSONObject.parseObject(iDeliverSapBlindDetailView.getHearderRequest()));
        jsonObject.put("serialsDetails", jsonArray);//序列号

        HttpRequest.postString(ApiServer.RfBlindShips, jsonObject)
                .subscribe(new BaseObserver<String>(iDeliverSapBlindDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iDeliverSapBlindDetailView.showMsg(R.string.BlindDeliverySuccessful);
                        iDeliverSapBlindDetailView.finish();
                    }
                });
    }

    public void RfScanCancelBlindShips(String serialNunber,String ownerCode) {

        JSONObject jsonObject = JSONObject.parseObject(iDeliverSapBlindDetailView.getHearderRequest());
        jsonObject.put("serialNo", serialNunber); //序列号
        boolean isEqual = TextUtils.equals(iDeliverSapBlindDetailView.getSerialNunber(),Utils.getProductCode(iDeliverSapBlindDetailView.getSerialNunber()));
        jsonObject.put("skuCode", isEqual?"":Utils.getProductCode(iDeliverSapBlindDetailView.getSerialNunber())); //商品
        jsonObject.put("LogisticNo", iDeliverSapBlindDetailView.getLogisticNo()); //物流单号
        jsonObject.put("ownerCode", ownerCode); //货主

        HttpRequest.postString(ApiServer.RfScanCancelBlindShips, jsonObject)
                .subscribe(new BaseObserver<String>(iDeliverSapBlindDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iDeliverSapBlindDetailView.removeAdapterData(serialNunber);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDeliverSapBlindDetailView.playErrorSoundPool();
                    }
                });
    }
}
