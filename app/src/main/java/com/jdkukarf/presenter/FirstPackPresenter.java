package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IFirstPackView;

/**
 * Created by Jimmy on 2019/7/26.
 */

public class FirstPackPresenter extends BasePresenter {

    private IFirstPackView iFirstPackView;
    private String soNo;

    public FirstPackPresenter(IFirstPackView iFirstPackView) {
        this.iFirstPackView = iFirstPackView;
    }

    public void getRfPackQuerySoByLogisticNo() {

        if (TextUtils.isEmpty(iFirstPackView.getLogisticNo())) {
            iFirstPackView.showMsg(R.string.ScanOrEnterLoadNumber);
            return ;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iFirstPackView.getLogisticNo());//装载号

        HttpRequest.postString(ApiServer.RfPackQuerySoByLogisticNo, jsonObject)
                .subscribe(new BaseObserver<String>(iFirstPackView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        //0 正常 置灰拣货完成按钮，1 错误，4 置灰打包，取消打包按钮
                        if(JSON.parseObject(body).getIntValue("returnCode") == 4){
                            iFirstPackView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                            soNo = JSON.parseObject(body).getString("soNo");
                            iFirstPackView.setButtomEnable(false);
                            iFirstPackView.setEditTextEnable(false);
                        }else {
                            iFirstPackView.setBody(body);
                            iFirstPackView.setButtomEnable(true);
                            iFirstPackView.setEditTextEnable(true);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iFirstPackView.setButtomEnable(false);
                        iFirstPackView.setEditTextEnable(true);
                    }
                });

    }

    public void getRfPackToPicking() {

        if (TextUtils.isEmpty(iFirstPackView.getLogisticNo())) {
            iFirstPackView.showMsg(R.string.ScanOrEnterLoadNumber);
            return;
        }

        if (TextUtils.isEmpty(iFirstPackView.getTvLoadingPort())) {
            iFirstPackView.showMsg(R.string.SelectLoadingDock);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iFirstPackView.getLogisticNo());//装载号

        HttpRequest.postString(ApiServer.RfPackToPicking, jsonObject)
                .subscribe(new BaseObserver<String>(iFirstPackView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iFirstPackView.showMsg(R.string.PickingCompleted);
                        getRfPackQuerySoByLogisticNo();
                    }

                });

    }

    public void getWMSRF_RC_CreateTraceIdByAsnNo() {

        if (TextUtils.isEmpty(iFirstPackView.getLogisticNo())) {
            iFirstPackView.showMsg(R.string.ScanOrEnterLoadNumber);
            return;
        }
        if (TextUtils.isEmpty(iFirstPackView.getBody())) {
            iFirstPackView.showMsg(R.string.PressEnterToRetrieveData);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iFirstPackView.getLogisticNo());

        HttpRequest.postString(ApiServer.RfGetTraceId, jsonObject)
                .subscribe(new BaseObserver<String>(iFirstPackView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        //跟踪单号
                        iFirstPackView.startPackaging(JSON.parseObject(body).getString("traceId"));
                    }

                });

    }
}
