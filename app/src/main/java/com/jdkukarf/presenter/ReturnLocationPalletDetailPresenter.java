
package com.jdkukarf.presenter;

import android.text.TextUtils;
import android.util.Log;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.GetInvBySerialNoResponseEntity;
import com.jdkukarf.model.entity.SerialDetailRequest;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IReturnLocationPalletDetailView;

import static com.jdkukarf.ui.activity.workbench.picking.NumberPickingComfireActivity.TAG;

/**
 *
 */

public class ReturnLocationPalletDetailPresenter extends BasePresenter {

    private IReturnLocationPalletDetailView iReturnLocationPalletDetailView;

    public ReturnLocationPalletDetailPresenter(IReturnLocationPalletDetailView iReturnLocationPalletDetailView) {
        this.iReturnLocationPalletDetailView = iReturnLocationPalletDetailView;
    }

    //校验托盘码是不是存在方法
    public void checkTrayCode() {
        String trayCode = iReturnLocationPalletDetailView.getTrayCode();
        if (TextUtils.isEmpty(trayCode)) {
            iReturnLocationPalletDetailView.showMsg(R.string.ScanOrEnterTrayCode);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iReturnLocationPalletDetailView.getLogisticNo());//装载号
        jsonObject.put("trayCode", iReturnLocationPalletDetailView.getTrayCode());//托盘码
        HttpRequest.postString(ApiServer.WMSRF_TL_CheckTrayCode, jsonObject)
                .subscribe(new BaseObserver<String>(iReturnLocationPalletDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iReturnLocationPalletDetailView.focus(false);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iReturnLocationPalletDetailView.focus(true);
                        iReturnLocationPalletDetailView.initView();
                        iReturnLocationPalletDetailView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iReturnLocationPalletDetailView.focus(true);
                        iReturnLocationPalletDetailView.initView();
                        iReturnLocationPalletDetailView.playErrorSoundPool();
                    }
                });
    }

    //校验序列号是不是存在方法
    public void getInvBySerialNo() {
        String currentSerialNumber = iReturnLocationPalletDetailView.getSerialNumber();
        if (TextUtils.isEmpty(currentSerialNumber)) {
            iReturnLocationPalletDetailView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iReturnLocationPalletDetailView.getLogisticNo());//装载号
        jsonObject.put("trayCode", iReturnLocationPalletDetailView.getTrayCode());//托盘码
        jsonObject.put("serialNo", currentSerialNumber);
        jsonObject.put("isTraying", "Y");
        HttpRequest.postString(ApiServer.WMSRF_TL_GetInvBySerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReturnLocationPalletDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        GetInvBySerialNoResponseEntity getInvBySerialNoResponseEntity = JSON.parseObject(body, GetInvBySerialNoResponseEntity.class);
                        if (null == getInvBySerialNoResponseEntity) {
                            iReturnLocationPalletDetailView.initView();
                            iReturnLocationPalletDetailView.playErrorSoundPool();
                        }
                        iReturnLocationPalletDetailView.scanSerialDetail(getInvBySerialNoResponseEntity);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iReturnLocationPalletDetailView.initView();
                        iReturnLocationPalletDetailView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iReturnLocationPalletDetailView.initView();
                        iReturnLocationPalletDetailView.playErrorSoundPool();
                    }
                });
    }


    //确认方法
    public void saveWmInvStockBySerialNo() {
        if (iReturnLocationPalletDetailView.getSerialDetail() == null) {
            iReturnLocationPalletDetailView.showMsg(R.string.SelectItemsToPick);
            return;
        }

        if (TextUtils.isEmpty(iReturnLocationPalletDetailView.getNumberShort()) &&
                TextUtils.isEmpty(iReturnLocationPalletDetailView.getSerialDetail().getSerialNo())) {
            iReturnLocationPalletDetailView.showMsg(R.string.PleaseEnterQuantity);
            return;
        }

        try {
            Double.parseDouble(iReturnLocationPalletDetailView.getNumberShort());
        } catch (Exception e) {
            iReturnLocationPalletDetailView.showMsg(R.string.QuantityInputException);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        String currentSerialNumber = iReturnLocationPalletDetailView.getSerialNumber();
        jsonObject.put("logisticNo", iReturnLocationPalletDetailView.getLogisticNo());
        jsonObject.put("trayCode", iReturnLocationPalletDetailView.getTrayCode());//托盘码
        jsonObject.put("serialNo", currentSerialNumber);
        jsonObject.put("isTraying", "Y");
        jsonObject.put("qty", iReturnLocationPalletDetailView.getNumberShort());

        HttpRequest.postString(ApiServer.WMSRF_TL_SaveWmInvStockBySerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReturnLocationPalletDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iReturnLocationPalletDetailView.initView();
                        JSONObject jsonObject = JSON.parseObject(body);
                        iReturnLocationPalletDetailView.setNumbers(jsonObject.getString("scanQty"), jsonObject.getString("qtypkPl"));
                        iReturnLocationPalletDetailView.showMsg(R.string.OperationSuccessful);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iReturnLocationPalletDetailView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iReturnLocationPalletDetailView.playErrorSoundPool();
                    }
                });
    }

}
