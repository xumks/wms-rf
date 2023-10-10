package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IAGVInterfaceView;
import com.jdkukarf.view.ITaskCancelView;
import com.lzy.okgo.model.HttpParams;

public class TaskCancelPresenter extends BasePresenter {

    private ITaskCancelView iTaskCancelView;
    private String tracyCodeByRequest = "";

    public TaskCancelPresenter(ITaskCancelView iTaskCancelView) {
        this.iTaskCancelView = iTaskCancelView;
        this.tracyCodeByRequest = "";
    }


    public void cancelTask(String palletCode, boolean isSerialNo, boolean isJump) {

        if (TextUtils.isEmpty(palletCode) ) {
            iTaskCancelView.showMsg(R.string.InvalidBookingNumber);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("appointNo",  palletCode);

        HttpRequest.postString(ApiServer.WMSRF_GD_Cancel, jsonObject)
                .subscribe(new BaseObserver<String>(iTaskCancelView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String returnCode = JSON.parseObject(body).getString("returnCode");
                        String returnMessage = JSON.parseObject(body).getString("returnMessage");

                        iTaskCancelView.showMsg(returnMessage);

                        if(returnCode.equals("0")) {
                            iTaskCancelView.setPalletCode("");
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTaskCancelView.setPalletCode("");
                    }
                });

    }


}
