package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IAGVInterfaceView;
import com.jdkukarf.view.IPalletMoveView;
import com.lzy.okgo.model.HttpParams;

public class AGVInterfacePresenter extends BasePresenter {

    private IAGVInterfaceView iAgvInterfaceView;
    private String tracyCodeByRequest = "";

    public AGVInterfacePresenter(IAGVInterfaceView iAgvInterfaceView) {
        this.iAgvInterfaceView = iAgvInterfaceView;
        this.tracyCodeByRequest = "";
    }

    public void updateLocStock() {
        if (TextUtils.isEmpty(iAgvInterfaceView.getPalletCode())) {
            iAgvInterfaceView.showMsg("未查询到对应的托盘码！");
            return;
        }

        if (!TextUtils.equals(tracyCodeByRequest, iAgvInterfaceView.getPalletCode())) {
            iAgvInterfaceView.showMsg("请输入或扫描识别托盘与托盘码有误！");
            return;
        }

        if (TextUtils.isEmpty(iAgvInterfaceView.getTargetLocation())) {
            iAgvInterfaceView.showMsg("请输入或扫描目标库位！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serailNo", iAgvInterfaceView.getSerialNo());
        jsonObject.put("trayCode", iAgvInterfaceView.getPalletCode());
        jsonObject.put("locCode", iAgvInterfaceView.getTargetLocation());
        HttpRequest.postString(ApiServer.WMSRF_MOVE_updateLocStock, jsonObject)
                .subscribe(new BaseObserver<String>(iAgvInterfaceView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iAgvInterfaceView.cleanData();
                        iAgvInterfaceView.requestFocus();
                        iAgvInterfaceView.showMsg("移动成功！");
                    }

                });

    }

    public void queryTraying(String palletCode, boolean isSerialNo, boolean isJump) {
        String serialNo = iAgvInterfaceView.getSerialNo();
        if (TextUtils.isEmpty(serialNo) && isSerialNo) {
            iAgvInterfaceView.showMsg("您扫描的识别托盘有误！");
            return;
        }

        if (TextUtils.isEmpty(palletCode) && !isSerialNo) {
            iAgvInterfaceView.showMsg("您扫描的托盘码有误！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serailNo", isSerialNo ? serialNo : "");
        jsonObject.put("trayCode", isSerialNo ? "" : palletCode);
        HttpRequest.postString(ApiServer.WMSRF_MOVE_QueryTraying, jsonObject)
                .subscribe(new BaseObserver<String>(iAgvInterfaceView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        tracyCodeByRequest = JSON.parseObject(body).getString("trayCode");
                        iAgvInterfaceView.setPalletCode(tracyCodeByRequest);

                        if (TextUtils.isEmpty(tracyCodeByRequest)) {
                            iAgvInterfaceView.showMsg("托盘码不能为空！");
                            return;
                        }

                        iAgvInterfaceView.showList(JSON.parseObject(body, QueryTrayingResponseEntity.class));

                        if (!isSerialNo) {
                            iAgvInterfaceView.setSerialNo("");

                            if (isJump) {
                                JSONArray jsonArray = JSON.parseObject(body).getJSONArray("invLotLocStockDetail");
                                judgeSuccess(JSON.parseObject(body), jsonArray);
                            }
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iAgvInterfaceView.setPalletCode("");
                    }
                });

    }

    private void judgeSuccess(JSONObject jsonObject, JSONArray jsonArray) {
        if (null == jsonArray || jsonArray.size() == 0) {
            iAgvInterfaceView.showMsg(jsonObject.getString("returnMessage"));
            return;
        }
        iAgvInterfaceView.goToDetailPallet(jsonObject);

    }

    public void queryInterTraying(IAGVInterfaceView iAgvInterfaceView, boolean b, boolean b1) {
        String interCode = iAgvInterfaceView.getInterCode();
        if (TextUtils.isEmpty(interCode)) {
            iAgvInterfaceView.showMsg("您扫描的托盘码有误！");
            return;
        }

        HttpParams httpParams = new HttpParams();
        httpParams.put("locCode", interCode);
        HttpRequest.postString(ApiServer.WMSRF_AGV_QueryLocCode, httpParams)
                .subscribe(new BaseObserver<String>(iAgvInterfaceView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        tracyCodeByRequest = JSON.parseObject(body).getString("toZoneFloor");
                        iAgvInterfaceView.setCurrnetFoor(tracyCodeByRequest);

                        tracyCodeByRequest = JSON.parseObject(body).getString("toLocCode");
                        iAgvInterfaceView.setRecommendLocation(tracyCodeByRequest);


                        if (TextUtils.isEmpty(tracyCodeByRequest)) {
                            iAgvInterfaceView.showMsg("推荐库位为空！");
                            return;
                        }

                        iAgvInterfaceView.showList(JSON.parseObject(body, QueryTrayingResponseEntity.class));

                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iAgvInterfaceView.setPalletCode("");
                    }
                });
    }
}
