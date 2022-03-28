package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IPutGoodsTaskView;
import com.lzy.okgo.model.HttpParams;

public class PutGoodsTaskPresenter extends BasePresenter {

    private IPutGoodsTaskView iPutGoodsTaskView;
    private String tracyCodeByRequest = "";

    public PutGoodsTaskPresenter(IPutGoodsTaskView iPutGoodsTaskView) {
        this.iPutGoodsTaskView = iPutGoodsTaskView;
        this.tracyCodeByRequest = "";
    }

    public void queryTask(IPutGoodsTaskView iPutGoodsTaskView, boolean isSerialNo, boolean isJump) {
        String palletCode = iPutGoodsTaskView.getPalletCode();

        if (TextUtils.isEmpty(palletCode) && !isSerialNo) {
            iPutGoodsTaskView.showMsg("您扫描的预约单号有误！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("appointNo", isSerialNo ? "" : palletCode);

        HttpParams httpParams = new HttpParams();
        httpParams.put("appointNo", palletCode);
        ;

        HttpRequest.putString(ApiServer.WMSRF_GD_Cancel, httpParams)
                .subscribe(new BaseObserver<String>(iPutGoodsTaskView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String returnCode = JSON.parseObject(body).getString("returnCode");
                        String returnMessage = JSON.parseObject(body).getString("returnMessage");

                        iPutGoodsTaskView.showMsg(returnMessage);

                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });

    }


    public void cancelTask(String palletCode, boolean isSerialNo, boolean isJump) {

        if (TextUtils.isEmpty(palletCode) && !isSerialNo) {
            iPutGoodsTaskView.showMsg("您扫描的预约单号有误！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("appointNo", isSerialNo ? "" : palletCode);

        HttpParams httpParams = new HttpParams();
        httpParams.put("appointNo", palletCode);
        ;

        HttpRequest.putString(ApiServer.WMSRF_GD_Cancel, httpParams)
                .subscribe(new BaseObserver<String>(iPutGoodsTaskView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String returnCode = JSON.parseObject(body).getString("returnCode");
                        String returnMessage = JSON.parseObject(body).getString("returnMessage");

                        iPutGoodsTaskView.showMsg(returnMessage);

                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });

    }


}
