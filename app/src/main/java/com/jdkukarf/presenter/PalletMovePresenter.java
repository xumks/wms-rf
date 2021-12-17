package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IPalletMoveView;

public class PalletMovePresenter extends BasePresenter {

    private IPalletMoveView iPalletMoveView;
    private String tracyCodeByRequest = "";

    public PalletMovePresenter(IPalletMoveView iPalletMoveView) {
        this.iPalletMoveView = iPalletMoveView;
        this.tracyCodeByRequest = "";
    }

    public void updateLocStock() {
        if (TextUtils.isEmpty(iPalletMoveView.getPalletCode())) {
            iPalletMoveView.showMsg("未查询到对应的托盘码！");
            return;
        }

        if (!TextUtils.equals(tracyCodeByRequest, iPalletMoveView.getPalletCode())) {
            iPalletMoveView.showMsg("请输入或扫描识别托盘与托盘码有误！");
            return;
        }

        if (TextUtils.isEmpty(iPalletMoveView.getTargetLocation())) {
            iPalletMoveView.showMsg("请输入或扫描目标库位！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serailNo", iPalletMoveView.getSerialNo());
        jsonObject.put("trayCode", iPalletMoveView.getPalletCode());
        jsonObject.put("locCode", iPalletMoveView.getTargetLocation());
        HttpRequest.postString(ApiServer.WMSRF_MOVE_updateLocStock, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletMoveView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPalletMoveView.cleanData();
                        iPalletMoveView.requestFocus();
                        iPalletMoveView.showMsg("移动成功！");
                    }

                });

    }

    public void queryTraying(String palletCode, boolean isSerialNo, boolean isJump) {
        String serialNo = iPalletMoveView.getSerialNo();
        if (TextUtils.isEmpty(serialNo) && isSerialNo) {
            iPalletMoveView.showMsg("您扫描的识别托盘有误！");
            return;
        }

        if (TextUtils.isEmpty(palletCode) && !isSerialNo) {
            iPalletMoveView.showMsg("您扫描的托盘码有误！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serailNo", isSerialNo ? serialNo : "");
        jsonObject.put("trayCode", isSerialNo ? "" : palletCode);
        HttpRequest.postString(ApiServer.WMSRF_MOVE_QueryTraying, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletMoveView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        tracyCodeByRequest = JSON.parseObject(body).getString("trayCode");
                        iPalletMoveView.setPalletCode(tracyCodeByRequest);

                        if (TextUtils.isEmpty(tracyCodeByRequest)) {
                            iPalletMoveView.showMsg("托盘码不能为空！");
                            return;
                        }

                        iPalletMoveView.showList(JSON.parseObject(body, QueryTrayingResponseEntity.class));

                        if (!isSerialNo) {
                            iPalletMoveView.setSerialNo("");

                            if (isJump) {
                                JSONArray jsonArray = JSON.parseObject(body).getJSONArray("invLotLocStockDetail");
                                judgeSuccess(JSON.parseObject(body), jsonArray);
                            }
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iPalletMoveView.setPalletCode("");
                    }
                });

    }

    private void judgeSuccess(JSONObject jsonObject, JSONArray jsonArray) {
        if (null == jsonArray || jsonArray.size() == 0) {
            iPalletMoveView.showMsg(jsonObject.getString("returnMessage"));
            return;
        }
        iPalletMoveView.goToDetailPallet(jsonObject);

    }

}
