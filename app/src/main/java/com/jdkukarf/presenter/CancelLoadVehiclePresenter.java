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
import com.jdkukarf.view.ICancelLoadVehicleView;

import static com.jdkukarf.ui.activity.workbench.loadvehicle.CancelLoadVehicleActivity.CANCEL_LOAD_VEHICLE;
import static com.jdkukarf.ui.activity.workbench.loadvehicle.CancelLoadVehicleActivity.CANCEL_PALLET;

public class CancelLoadVehiclePresenter extends BasePresenter {

    private ICancelLoadVehicleView iCancelLoadVehicleView;

    public CancelLoadVehiclePresenter(ICancelLoadVehicleView iCancelLoadVehicleView) {
        this.iCancelLoadVehicleView = iCancelLoadVehicleView;
    }

    public void queryTraying(boolean isSerialNo, boolean isJump) {
        String title = iCancelLoadVehicleView.getName();
        String url = "";
        switch (title) {
            case CANCEL_LOAD_VEHICLE:
                url = ApiServer.WMSRF_TL_queryDetailStock;
                break;
            case CANCEL_PALLET:
                url = ApiServer.WMSRF_TL_queryDetailTrayingStock;
                break;
        }

        String serialNo = iCancelLoadVehicleView.getSerialNo();
        String palletCode = iCancelLoadVehicleView.getPalletCode();
        String loadingNo = iCancelLoadVehicleView.getLoadingNo();
        String appointNo = iCancelLoadVehicleView.getAppointNo();
        if (TextUtils.isEmpty(serialNo) && isSerialNo) {
            iCancelLoadVehicleView.showMsg(R.string.ScanError);
            iCancelLoadVehicleView.playErrorSoundPool();
            return;
        }

        if (TextUtils.isEmpty(palletCode) && !isSerialNo) {
            iCancelLoadVehicleView.showMsg(R.string.TheScannedTrayNumberIsIncorrect);
            iCancelLoadVehicleView.playErrorSoundPool();
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", isSerialNo ? serialNo : "");
        jsonObject.put("trayCode", isSerialNo ? "" : palletCode);
        jsonObject.put("logisticNo", loadingNo);
        jsonObject.put("appointNo", appointNo);
        HttpRequest.postString(url, jsonObject)
                .subscribe(new BaseObserver<String>(iCancelLoadVehicleView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        if (isSerialNo) {
                            iCancelLoadVehicleView.setPalletCode(JSON.parseObject(body).getString("trayCode"));
                        } else {
                            iCancelLoadVehicleView.setSerialNo("");
                        }

                        if (TextUtils.isEmpty(JSON.parseObject(body).getString("trayCode"))) {
                            iCancelLoadVehicleView.showMsg(R.string.TrayNumberEmpty);
                            iCancelLoadVehicleView.playErrorSoundPool();
                            return;
                        }

                        JSONArray jsonArray = JSON.parseObject(body).getJSONArray("invLotLocStockDetail");

                        judgeSuccess(JSON.parseObject(body), jsonArray, isJump);
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        if (isSerialNo) {
                            iCancelLoadVehicleView.setPalletCode("");
                        }else{
                            iCancelLoadVehicleView.setSerialNo("");
                        }
                        iCancelLoadVehicleView.playErrorSoundPool();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iCancelLoadVehicleView.playErrorSoundPool();
                    }
                });

    }

    private void judgeSuccess(JSONObject jsonObject, JSONArray jsonArray, boolean isJump) {
        if (null == jsonArray || jsonArray.size() == 0) {
            iCancelLoadVehicleView.showMsg(jsonObject.getString("returnMessage"));
            return;
        }
        if(isJump){
            iCancelLoadVehicleView.goToDetail(jsonObject);
        }

    }

}
