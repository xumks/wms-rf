package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.ReceiveGoodEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IPalletChangeView;

/**
 *
 */

public class PalletChangePresenter extends BasePresenter {

    private IPalletChangeView iPalletChangeView;
    private String logisticNo;

    public PalletChangePresenter(IPalletChangeView iPalletChangeView) {
        this.iPalletChangeView = iPalletChangeView;
    }

    /**
     * 通过识别托盘或托盘码得数据
     */
    public void queryTraying(boolean isSerialNo) {
        // 非空检查
        if (TextUtils.isEmpty(iPalletChangeView.getSerialNo()) && isSerialNo) {
            iPalletChangeView.showMsg(R.string.ScanError);
            return;
        }

        if (TextUtils.isEmpty(iPalletChangeView.getPalletCode()) && !isSerialNo) {
            iPalletChangeView.showMsg(R.string.FaultyTrayCodeIdentification);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serailNo", isSerialNo ? iPalletChangeView.getSerialNo() : "");//识别托盘
        jsonObject.put("trayCode", isSerialNo ? "" : iPalletChangeView.getPalletCode());//托盘码

        HttpRequest.postString(ApiServer.WMSRF_DC_QueryTraying, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletChangeView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        logisticNo = JSON.parseObject(body).getString("logisticNo");
                        if (!isSerialNo) {
                            iPalletChangeView.setSerialNo("");
                        }

                        String tracyCodeByRequest = JSON.parseObject(body).getString("trayCode");

                        iPalletChangeView.setPalletCode(tracyCodeByRequest);

                        if (TextUtils.isEmpty(tracyCodeByRequest)) {
                            iPalletChangeView.showMsg(R.string.Traycodecannotbeempty);
                            iPalletChangeView.setButtons(false);
                            return;
                        }

                        iPalletChangeView.setButtons(true);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iPalletChangeView.setPalletCode("");

                        if (!isSerialNo) {
                            iPalletChangeView.setSerialNo("");
                        }
                        iPalletChangeView.requestFocus(isSerialNo);
                        iPalletChangeView.setButtons(false);
                    }
                });
    }

    public String getLogisticNo() {
        return logisticNo;
    }
}
