package com.jdkukarf.presenter;

import android.text.Editable;
import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IExceptionTaskView;
import com.jdkukarf.view.ITaskCancelView;
import com.jdkukarf.widget.CleanEditText;
import com.lzy.okgo.model.HttpParams;

public class ExceptionTaskPresenter extends BasePresenter {

    private IExceptionTaskView iExceptionTaskView;
    private String tracyCodeByRequest = "";

    public ExceptionTaskPresenter(IExceptionTaskView iExceptionTaskView) {
        this.iExceptionTaskView = iExceptionTaskView;
        this.tracyCodeByRequest = "";
    }

    public void getMoveTask(String serialNo, String trayCode) {

        if (TextUtils.isEmpty(serialNo) || TextUtils.isEmpty(trayCode)) {
            iExceptionTaskView.showMsg("您扫描的托盘号有误！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo",  serialNo);
        jsonObject.put("serialNo",  serialNo);

        HttpParams httpParams = new HttpParams();
        httpParams.put("serialNo",serialNo);;
        httpParams.put("trayCode",trayCode);;

        HttpRequest.putString(ApiServer.WMSRF_EXCEPTION_TASK_SCAN, httpParams)
                .subscribe(new BaseObserver<String>(iExceptionTaskView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String returnCode = JSON.parseObject(body).getString("returnCode");
                        String returnMessage = JSON.parseObject(body).getString("returnMessage");

                        iExceptionTaskView.showMsg(returnMessage);
                        iExceptionTaskView.showMsg(returnMessage);

                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iExceptionTaskView.setPalletCode("");
                    }
                });

    }

    public void cancelTask(String palletCode, boolean isSerialNo, boolean isJump) {

        if (TextUtils.isEmpty(palletCode) && !isSerialNo) {
            iExceptionTaskView.showMsg("您扫描的预约单号有误！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("appointNo", isSerialNo ? "" : palletCode);

        HttpParams httpParams = new HttpParams();
        httpParams.put("appointNo",palletCode);;

        HttpRequest.putString(ApiServer.WMSRF_GD_Cancel, httpParams)
                .subscribe(new BaseObserver<String>(iExceptionTaskView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String returnCode = JSON.parseObject(body).getString("returnCode");
                        String returnMessage = JSON.parseObject(body).getString("returnMessage");

                        iExceptionTaskView.showMsg(returnMessage);

                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iExceptionTaskView.setPalletCode("");
                    }
                });

    }


}
