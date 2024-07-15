package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.ui.activity.workbench.stock.StockSearchDetailPalletActivity;
import com.jdkukarf.view.IStockSearchView;

public class StockSearchPresenter extends BasePresenter {
    private IStockSearchView iStockSearchView;

    public StockSearchPresenter(IStockSearchView iStockSearchView) {
        this.iStockSearchView = iStockSearchView;
    }

    public void query(boolean isSerialNo) {

        switch (iStockSearchView.getSelectTab()) {
            case 0:
                queryStockByTrayNo(isSerialNo);
                break;
            case 1:
                queryStockByLogisticNo();
                break;
            case 2:
                queryStockByLocCode();
                break;
            default:
                break;
        }
    }

    private void queryStockByLogisticNo() {
        if (TextUtils.isEmpty(iStockSearchView.getContent()) && TextUtils.isEmpty(iStockSearchView.getAppointNo())) {
            iStockSearchView.showMsg(R.string.ScanLoadNumberOrBookingNumber);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iStockSearchView.getContent());
        jsonObject.put("appointNo", iStockSearchView.getAppointNo());
        HttpRequest.postString(ApiServer.WMSRF_SU_queryStockByLogisticNo, jsonObject)
                .subscribe(new BaseObserver<String>(iStockSearchView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONArray jsonArray = JSON.parseObject(body).getJSONArray("sUinvLotLocStockDetail");
                        judgeSuccess(JSON.parseObject(body), jsonArray);
                    }

                });

    }

    private void queryStockByLocCode() {
        if (TextUtils.isEmpty(iStockSearchView.getContent())) {
            iStockSearchView.showMsg(R.string.ScannedLocationError);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", iStockSearchView.getContent());
        HttpRequest.postString(ApiServer.WMSRF_SU_queryStockByLocCode, jsonObject)
                .subscribe(new BaseObserver<String>(iStockSearchView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONArray jsonArray = JSON.parseObject(body).getJSONArray("wmsrf_su2_invLotLocStockDetail_responses");
                        judgeSuccess(JSON.parseObject(body), jsonArray);
                    }

                });

    }

    private void queryStockByTrayNo(boolean isSerialNo) {
        // 非空检查
        if (TextUtils.isEmpty(iStockSearchView.getSerialNo()) && isSerialNo) {
            iStockSearchView.showMsg(R.string.ScanError);
            return;
        }

        if (TextUtils.isEmpty(iStockSearchView.getContent()) && !isSerialNo) {
            iStockSearchView.showMsg(R.string.FaultyTrayCodeIdentification);
            return;
        }

        if (isSerialNo) {
            // 序列号
            queryTrayBySerialNo(iStockSearchView.getSerialNo());
        } else {
            // 托盘号
            queryDetailStock(iStockSearchView.getContent());
        }
    }

    public void queryTrayBySerialNo(String serialNo){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serailNo", serialNo);//识别托盘
        HttpRequest.postString(ApiServer.WMSRF_DC_QueryTraying, jsonObject)
                .subscribe(new BaseObserver<String>(iStockSearchView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String tracyCodeByRequest = JSON.parseObject(body).getString("trayCode");

                        iStockSearchView.setContent(tracyCodeByRequest);

                        if (TextUtils.isEmpty(tracyCodeByRequest)) {
                            iStockSearchView.showMsg(R.string.Traycodecannotbeempty);
                            return;
                        }

                        queryDetailStock(tracyCodeByRequest);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iStockSearchView.playErrorSoundPool();
                    }
                });
    }

    public void queryDetailStock(String palletCode) {
        if (null == palletCode || palletCode.isEmpty()) {
            iStockSearchView.showMsg(R.string.Traycodecannotbeempty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("trayCode", palletCode);
        jsonObject.put("trayStatusFlag", "Y");
        HttpRequest.postString(ApiServer.WMSRF_SU_queryDetailStock, jsonObject)
                .subscribe(new BaseObserver<String>(iStockSearchView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject parseObject = JSON.parseObject(body);
//                        JSONArray jsonArray = JSON.parseObject(body).getJSONArray("invLotLocStockDetail");
//                        if (null == jsonArray || jsonArray.size() == 0) {
//                            iStockSearchView.showMsg(parseObject.getString("returnMessage"));
//                            return;
//                        }
                        iStockSearchView.goToDetailPallet(parseObject);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iStockSearchView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iStockSearchView.playErrorSoundPool();
                    }

                });

    }

    private void judgeSuccess(JSONObject jsonObject, JSONArray jsonArray) {
        if (null == jsonArray || jsonArray.size() == 0) {
            iStockSearchView.showMsg(jsonObject.getString("returnMessage"));
            return;
        }
        iStockSearchView.goToDetail(jsonObject);
    }
}
