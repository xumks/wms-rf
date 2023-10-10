package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IExceptionTaskCancelView;

public class ExceptionTaskCancelPresenter extends BasePresenter {
    private IExceptionTaskCancelView iExceptionTaskCancelView;

    public ExceptionTaskCancelPresenter(IExceptionTaskCancelView iExceptionTaskCancelView) {
        this.iExceptionTaskCancelView = iExceptionTaskCancelView;
    }

    public void queryTraying() {
        String serialNo = iExceptionTaskCancelView.getSerialNo();
        if (TextUtils.isEmpty(serialNo)) {
            iExceptionTaskCancelView.showMsg(R.string.ScanError);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", serialNo);
        jsonObject.put("trayCode", "");
        HttpRequest.postString(ApiServer.WMSRF_TL_queryDetailStock, jsonObject)
                .subscribe(new BaseObserver<String>(iExceptionTaskCancelView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iExceptionTaskCancelView.setPalletCode(JSON.parseObject(body).getString("trayCode"));

                        if (TextUtils.isEmpty(JSON.parseObject(body).getString("trayCode"))) {
                            iExceptionTaskCancelView.showMsg(R.string.TrayNumberEmpty);
                            return;
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iExceptionTaskCancelView.setPalletCode("");
                    }
                });

    }

    public void getToBeCanceledTaskWork() {
        if (TextUtils.isEmpty(iExceptionTaskCancelView.getPalletCode()) && TextUtils.isEmpty(iExceptionTaskCancelView.getPrepareGoodsLocation())) {
            iExceptionTaskCancelView.showMsg(R.string.ScanOrInputTrayCode);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("taskTdrNo", iExceptionTaskCancelView.getPalletCode());
        jsonObject.put("taskFrom", iExceptionTaskCancelView.getPrepareGoodsLocation());
        HttpRequest.postString(ApiServer.getToBeCanceledTaskWork, jsonObject)
                .subscribe(new BaseObserver<String>(iExceptionTaskCancelView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iExceptionTaskCancelView.goToDetail();
                    }
                });

    }

}
