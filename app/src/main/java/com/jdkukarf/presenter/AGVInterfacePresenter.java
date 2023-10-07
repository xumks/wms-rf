package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.ui.activity.workbench.stock.AGVInterfaceActivity;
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

    public void updateLocStock(IAGVInterfaceView iagvInterfaceView) {
        if (TextUtils.isEmpty(iAgvInterfaceView.getPalletCode())) {
            iAgvInterfaceView.showMsg(R.string.NotFoundPaletteCode);
            return;
        }

        if (TextUtils.isEmpty(iAgvInterfaceView.getInterCode())) {
            iAgvInterfaceView.showMsg(R.string.NullTransferCode);
            return;
        }

//        if (TextUtils.isEmpty(iAgvInterfaceView.getSerialNo())) {
//            iAgvInterfaceView.showMsg("目标楼层为空！");
//            return;
//        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("areaCode", iAgvInterfaceView.getAreaCode());
        jsonObject.put("trayCode", iAgvInterfaceView.getPalletCode());
        jsonObject.put("logisticNo", iAgvInterfaceView.getLogisticNo());
        jsonObject.put("toLocCode", iAgvInterfaceView.getToLocCode());
        jsonObject.put("toZoneCode", iAgvInterfaceView.getToZoneCode());
        jsonObject.put("toZoneFloor", iAgvInterfaceView.getToZoneFloor());
        jsonObject.put("locCode", iAgvInterfaceView.getLocCode());
        jsonObject.put("zoneCode", iAgvInterfaceView.getZoneCode());
        jsonObject.put("zoneFloor", iAgvInterfaceView.getZoneFloor());
        jsonObject.put("serailNo", iAgvInterfaceView.getSerialNo());

        HttpRequest.postString(ApiServer.WMSRF_AGV_CommandConfirmation, jsonObject)
                .subscribe(new BaseObserver<String>(iAgvInterfaceView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iAgvInterfaceView.cleanData();
                        iAgvInterfaceView.requestFocus();

                        cleanUpdateLocStockRequest();

                        iAgvInterfaceView.showMsg(R.string.SuccessfulTransfer);
                    }

                });

    }

    public void queryTraying(String palletCode, boolean isSerialNo, boolean isJump) {
        String serialNo = iAgvInterfaceView.getSerialNo();
        if (TextUtils.isEmpty(serialNo) && isSerialNo) {
            iAgvInterfaceView.showMsg(R.string.ScanError);
            return;
        }

        if (TextUtils.isEmpty(palletCode) && !isSerialNo) {
            iAgvInterfaceView.showMsg(R.string.FaultyTrayCodeIdentification);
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
                            iAgvInterfaceView.showMsg(R.string.Traycodecannotbeempty);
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
//                        iAgvInterfaceView.setPalletCode("");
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
            iAgvInterfaceView.showMsg(R.string.FaultyTrayCodeIdentification);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", interCode);

        HttpRequest.postString(ApiServer.WMSRF_AGV_QueryLocCode, jsonObject)
                .subscribe(new BaseObserver<String>(iAgvInterfaceView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        if (App.isDebug) {
//                            body = "{\"areaCode\":\"AREA\",\"locCode\":\"0-0\",\"returnCode\":0,\"returnMessage\":\"操作成功\",\"taskLoadSequence\":0,\"toLocCode\":\"L2\",\"toZoneCode\":\"H2\",\"toZoneFloor\":\"2\",\"zoneCode\":\"ZONE\",\"zoneFloor\":\"3\"}";
                        }
                        tracyCodeByRequest = JSON.parseObject(body).getString("toZoneFloor");
                        iAgvInterfaceView.setCurrnetFoor(tracyCodeByRequest);

                        tracyCodeByRequest = JSON.parseObject(body).getString("toLocCode");
                        iAgvInterfaceView.setRecommendLocation(tracyCodeByRequest);


                        String codeByRequest = JSON.parseObject(body).getString("areaCode");
                        iAgvInterfaceView.setAreaCode(codeByRequest);

                        codeByRequest = JSON.parseObject(body).getString("locCode");
                        iAgvInterfaceView.setLocCode(codeByRequest);

                        codeByRequest = JSON.parseObject(body).getString("taskLoadSequence");
                        iAgvInterfaceView.setTaskLoadSequence(Integer.parseInt(codeByRequest));

                        codeByRequest = JSON.parseObject(body).getString("toLocCode");
                        iAgvInterfaceView.setToLocCode(codeByRequest);

                        codeByRequest = JSON.parseObject(body).getString("toZoneCode");
                        iAgvInterfaceView.setToZoneCode(codeByRequest);

                        codeByRequest = JSON.parseObject(body).getString("toZoneFloor");
                        iAgvInterfaceView.setToZoneFloor(codeByRequest);

                        codeByRequest = JSON.parseObject(body).getString("zoneCode");
                        iAgvInterfaceView.setZoneCode(codeByRequest);

                        codeByRequest = JSON.parseObject(body).getString("zoneFloor");
                        iAgvInterfaceView.setZoneFloor(codeByRequest);

                        if (TextUtils.isEmpty(tracyCodeByRequest)) {
                            iAgvInterfaceView.showMsg(R.string.RecommendedLocationIsEmpty);
                            return;
                        }

//                        iAgvInterfaceView.showList(JSON.parseObject(body, QueryTrayingResponseEntity.class));

                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });
    }

    public void queryTrayCode(AGVInterfaceActivity agvInterfaceActivity, boolean b, boolean b1) {
        String serialNo = iAgvInterfaceView.getSerialNo();
        String trayCode = iAgvInterfaceView.getPalletCode();

        if (TextUtils.isEmpty(serialNo) && TextUtils.isEmpty(trayCode)) {
            iAgvInterfaceView.showMsg(R.string.InvalidTrayIdentification);
            return;
        }


        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serailNo", serialNo);
        jsonObject.put("trayCode", trayCode);
        HttpRequest.postString(ApiServer.WMSRF_AGV_QueryTraying, jsonObject)
                .subscribe(new BaseObserver<String>(iAgvInterfaceView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        if (App.isDebug) {
//                            body = "{\"logisticNo\":\"921010400500\",\"returnCode\":0,\"returnMessage\":\"操作成功\",\"trayCode\":\"test001\"}";
                        }
                        tracyCodeByRequest = JSON.parseObject(body).getString("trayCode");

                        if (TextUtils.isEmpty(tracyCodeByRequest)) {
                            iAgvInterfaceView.showMsg(R.string.TrayCodeIsEmpty);
                            return;
                        }

                        iAgvInterfaceView.setPalletCode(tracyCodeByRequest);

                        String codeByRequest = JSON.parseObject(body).getString("logisticNo");
                        iAgvInterfaceView.setLogisticNo(codeByRequest);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
//                        iAgvInterfaceView.setPalletCode("");
                    }
                });
    }

    public void cleanUpdateLocStockRequest(){
        iAgvInterfaceView.setAreaCode("");
        iAgvInterfaceView.setPalletCode("");
        iAgvInterfaceView.setLogisticNo("");
        iAgvInterfaceView.setToLocCode("");
        iAgvInterfaceView.setToZoneCode("");
        iAgvInterfaceView.setToZoneFloor("");
        iAgvInterfaceView.setLocCode("");
        iAgvInterfaceView.setZoneCode("");
        iAgvInterfaceView.setZoneFloor("");
        iAgvInterfaceView.setSerialNo("");
    }
}
