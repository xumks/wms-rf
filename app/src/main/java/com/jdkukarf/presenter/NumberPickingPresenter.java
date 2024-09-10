package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.INumberPickingView;

/**
 * Created by 89005386 on 2019/1/7.
 */

public class NumberPickingPresenter extends BasePresenter {

    private INumberPickingView iNumberPickingView;

    public NumberPickingPresenter(INumberPickingView iNumberPickingView) {
        this.iNumberPickingView = iNumberPickingView;
    }

    public void getWMSRF_RC_QuerySelectBox() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", "SYS_WM_LOAD_PORT");

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySelectBox, jsonObject)
                .subscribe(new BaseObserver<String>(iNumberPickingView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iNumberPickingView.setItemData(JSON.parseArray(
                                JSON.parseObject(body).getString("rfSeleteDetail_Response"), ItemEntity.class));
                    }
                });
    }

    public void getRfSaveLoadPort() {
        if (TextUtils.isEmpty(iNumberPickingView.getOutBill()) &&
                TextUtils.isEmpty(iNumberPickingView.getLogisticNo())) {
            iNumberPickingView.showMsg(R.string.ScanOrEnterOutboundNumber);
            return;
        }

        if (TextUtils.isEmpty(iNumberPickingView.getLoadPort())) {
            iNumberPickingView.showMsg(R.string.SelectLoadingDock);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soNo", iNumberPickingView.getOutBill());
        jsonObject.put("logisticNo", iNumberPickingView.getLogisticNo());
        jsonObject.put("loadPort", iNumberPickingView.getLoadPort());

        HttpRequest.postString(ApiServer.RfSaveLoadPort, jsonObject)
                .subscribe(new BaseObserver<String>(iNumberPickingView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iNumberPickingView.setBtnNextEnable(true);
                        iNumberPickingView.setBtnConfirmEnable(false);
                    }
                });
    }

    //点击下一步方法
    public void getWMSRF_PK_GetPick() {
        if (TextUtils.isEmpty(iNumberPickingView.getOutBill()) &&
                TextUtils.isEmpty(iNumberPickingView.getLogisticNo()) &&
                TextUtils.isEmpty(iNumberPickingView.getWaveNo())) {
            iNumberPickingView.showMsg(R.string.ScanOrEnterOutboundNumberOrWaveNumber);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soNo", iNumberPickingView.getOutBill());
        jsonObject.put("waveNo", iNumberPickingView.getWaveNo());
        jsonObject.put("logisticNo", iNumberPickingView.getLogisticNo());
        jsonObject.put("isTraying", "N");

        HttpRequest.postString(ApiServer.WMSRF_PK_GetPick, jsonObject)
                .subscribe(new BaseObserver<String>(iNumberPickingView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iNumberPickingView.setBody(body);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNumberPickingView.selectAll();
                    }
                });

    }
}
