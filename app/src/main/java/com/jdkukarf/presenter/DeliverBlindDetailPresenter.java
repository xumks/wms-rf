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
import com.jdkukarf.view.IDeliverBlindDetailView;

/**
 * Created by Jimmy on 2019/4/2.
 */

public class DeliverBlindDetailPresenter extends BasePresenter {

    private IDeliverBlindDetailView iDeliverBlindDetailView;

    public DeliverBlindDetailPresenter(IDeliverBlindDetailView iDeliverBlindDetailView) {
        this.iDeliverBlindDetailView = iDeliverBlindDetailView;
    }

    public void getRfScanBlindShips() {

        JSONObject jsonObject = JSONObject.parseObject(iDeliverBlindDetailView.getHearderRequest());
        jsonObject.put("serialNo", Utils.getSerialNum(iDeliverBlindDetailView.getSerialNunber())); //序列号
        boolean isEqual = TextUtils.equals(iDeliverBlindDetailView.getSerialNunber(), Utils.getProductCode(iDeliverBlindDetailView.getSerialNunber()));
        jsonObject.put("skuCode", isEqual ? "" : Utils.getProductCode(iDeliverBlindDetailView.getSerialNunber())); //商品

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
        jsonObject.put("LogisticNo", iDeliverBlindDetailView.getLogisticNo()); //物流单号
        HttpRequest.postString(ApiServer.RfScanBlindShips, jsonObject)
                .subscribe(new BaseObserver<String>(iDeliverBlindDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        RfScanBlindShipsEntity entity = JSON.parseObject(body, RfScanBlindShipsEntity.class);
                        if (TextUtils.equals("MES", entity.getSourceSystem())
                                && (TextUtils.equals("1010", entity.getOwnerCode()) || TextUtils.equals("1011", entity.getOwnerCode()) || TextUtils.equals("1000", entity.getOwnerCode()))) {
                            iDeliverBlindDetailView.showMsg(R.string.PleaseScanU9SerialNumber);
                            iDeliverBlindDetailView.playErrorSoundPool();
                            return;
                        }
                        iDeliverBlindDetailView.addAdapterData(entity);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDeliverBlindDetailView.playErrorSoundPool();
                    }
                });
    }


    public void RfScanCancelBlindShips(String serialNunber, String ownerCode) {

        JSONObject jsonObject = JSONObject.parseObject(iDeliverBlindDetailView.getHearderRequest());
        jsonObject.put("serialNo", serialNunber); //序列号
        boolean isEqual = TextUtils.equals(iDeliverBlindDetailView.getSerialNunber(), Utils.getProductCode(iDeliverBlindDetailView.getSerialNunber()));
        jsonObject.put("skuCode", isEqual ? "" : Utils.getProductCode(iDeliverBlindDetailView.getSerialNunber())); //商品
        jsonObject.put("LogisticNo", iDeliverBlindDetailView.getLogisticNo()); //物流单号
        jsonObject.put("ownerCode", ownerCode); //货主

        HttpRequest.postString(ApiServer.RfScanCancelBlindShips, jsonObject)
                .subscribe(new BaseObserver<String>(iDeliverBlindDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iDeliverBlindDetailView.removeAdapterData(serialNunber);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDeliverBlindDetailView.playErrorSoundPool();
                    }
                });
    }

    public void getRfBlindShips() {

        if (iDeliverBlindDetailView.getAdapterData().size() == 0) {
            iDeliverBlindDetailView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            iDeliverBlindDetailView.playErrorSoundPool();
            return;
        }

        JSONArray jsonArray = new JSONArray();
        for (Object item : iDeliverBlindDetailView.getAdapterData()) {
            jsonArray.add(item);
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("hearderRequest", JSONObject.parseObject(iDeliverBlindDetailView.getHearderRequest()));
        jsonObject.put("serialsDetails", jsonArray);//序列号

        HttpRequest.postString(ApiServer.RfBlindShips, jsonObject)
                .subscribe(new BaseObserver<String>(iDeliverBlindDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iDeliverBlindDetailView.showMsg(R.string.BlindDeliverySuccessful);
                        iDeliverBlindDetailView.finish();
                    }
                });
    }
}
